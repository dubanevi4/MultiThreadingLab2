package lt.esdc.multithreading.lab2.uber.dispatch;

import lt.esdc.multithreading.lab2.uber.concurrent.TaxiMovementTask;
import lt.esdc.multithreading.lab2.uber.domain.Location;
import lt.esdc.multithreading.lab2.uber.domain.RideRequest;
import lt.esdc.multithreading.lab2.uber.domain.Taxi;
import lt.esdc.multithreading.lab2.uber.state.TaxiState;
import lt.esdc.multithreading.lab2.uber.util.DistanceUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public final class DispatchCenter {
    private static final Logger log = LogManager.getLogger(DispatchCenter.class);

    // Singleton без enum - используем LazyHolder pattern (потокобезопасен без volatile/synchronized)
    private DispatchCenter() {}

    private static class Holder {
        static final DispatchCenter INSTANCE = new DispatchCenter();
    }

    public static DispatchCenter getInstance() {
        return Holder.INSTANCE;
    }

    private final ReentrantReadWriteLock taxisLock = new ReentrantReadWriteLock();
    private final List<Taxi> taxis = new ArrayList<>();
    private final ExecutorService movementExecutor = Executors.newCachedThreadPool();

    public void registerTaxi(Taxi taxi) {
        taxisLock.writeLock().lock();
        try {
            taxis.add(taxi);
        } finally {
            taxisLock.writeLock().unlock();
        }
    }

    public ExecutorService getMovementExecutor() {
        return movementExecutor;
    }

    public List<Taxi> getAllTaxis() {
        taxisLock.readLock().lock();
        try {
            return new ArrayList<>(taxis); // Возвращаем копию для безопасности
        } finally {
            taxisLock.readLock().unlock();
        }
    }

    public DispatchContext contextFor(Taxi taxi) { return new DispatchContext(taxi, this); }

    // Выбор оптимального такси в радиусе: минимум ETA (подъезд + доставка)
    // Возвращает список кандидатов для атомарного резервирования
    private List<Taxi> findAvailableTaxis(RideRequest req) {
        taxisLock.readLock().lock();
        try {
            double radius = req.getNotifyRadiusKm();
            Location pickup = req.getPickup();
            return taxis.stream()
                    .filter(t -> "AVAILABLE".equals(t.getState().name()))
                    .filter(t -> DistanceUtil.distanceKm(t.getLocation(), pickup) <= radius)
                    .sorted(Comparator.comparingDouble(t -> etaTotalMinutes(t, req)))
                    .toList();
        } finally { taxisLock.readLock().unlock(); }
    }

    private double etaTotalMinutes(Taxi t, RideRequest req) {
        double toPickup = DistanceUtil.distanceKm(t.getLocation(), req.getPickup());
        double toDropoff = DistanceUtil.distanceKm(req.getPickup(), req.getDropoff());
        double totalHours = (toPickup + toDropoff) / Math.max(t.getSpeedKmh(), 1.0);
        return totalHours * 60.0;
    }

    public void offerToTaxi(RideRequest req) {
        // Получаем список доступных такси, отсортированных по оптимальности
        List<Taxi> candidates = findAvailableTaxis(req);
        
        // Пытаемся атомарно зарезервировать первое доступное такси
        Taxi reservedTaxi = null;
        for (Taxi taxi : candidates) {
            if (taxi.tryReserve(req)) {
                reservedTaxi = taxi;
                break;
            }
        }
        
        if (reservedTaxi == null) {
            log.warn("No available taxi within radius {} for passenger {}", req.getNotifyRadiusKm(), req.getPassengerId());
            return;
        }
        
        DispatchContext ctx = contextFor(reservedTaxi);
        log.info("Taxi {} accepted offer for passenger {}", reservedTaxi.getId(), req.getPassengerId());
        
        // Запускаем движение к пикапу в отдельном потоке
        movementExecutor.submit(new TaxiMovementTask(reservedTaxi, ctx, req, TaxiMovementTask.MovementType.TO_PICKUP));
    }

    public void startDropoffMovement(Taxi taxi, RideRequest req) {
        DispatchContext ctx = contextFor(taxi);
        movementExecutor.submit(new TaxiMovementTask(taxi, ctx, req, TaxiMovementTask.MovementType.TO_DROPOFF));
    }
}
