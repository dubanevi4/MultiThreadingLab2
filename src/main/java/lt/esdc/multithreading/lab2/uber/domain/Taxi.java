package lt.esdc.multithreading.lab2.uber.domain;

import lt.esdc.multithreading.lab2.uber.dispatch.DispatchContext;
import lt.esdc.multithreading.lab2.uber.state.AvailableState;
import lt.esdc.multithreading.lab2.uber.state.EnRouteToPickupState;
import lt.esdc.multithreading.lab2.uber.state.TaxiState;
import lt.esdc.multithreading.lab2.uber.util.DistanceUtil;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class Taxi {
    private static final Logger log = LogManager.getLogger(Taxi.class);
    private final String id;
    private final double speedKmh;
    private Location location;
    private final ReentrantLock lock = new ReentrantLock();
    private TaxiState state = new AvailableState();
    private RideRequest currentRequest;

    public Taxi(String id, Location location, double speedKmh) {
        this.id = id;
        this.location = location;
        this.speedKmh = speedKmh;
    }

    public String getId() { return id; }

    public TaxiState getState() {
        lock.lock();
        try { return state; } finally { lock.unlock(); }
    }

    public void setState(TaxiState newState) {
        lock.lock();
        try { this.state = newState; } finally { lock.unlock(); }
    }

    public Location getLocation() {
        lock.lock();
        try { return location; } finally { lock.unlock(); }
    }

    public double getSpeedKmh() { return speedKmh; }

    // Упрощенная версия: движение с реальной симуляцией времени
    public void moveToPickup(RideRequest request, DispatchContext ctx) throws InterruptedException {
        lock.lock();
        try {
            currentRequest = request;
            double km = DistanceUtil.distanceKm(this.location, request.getPickup());
            long travelMillis = DistanceUtil.travelMillis(km, speedKmh);
            double travelSeconds = travelMillis / 1000.0;
            log.info("Taxi {} moving to pickup, distance: {} km, ETA: {} s", id, String.format("%.2f", km), String.format("%.2f", travelSeconds));
            
            lock.unlock(); // Освобождаем блокировку во время ожидания
            try {
                TimeUnit.MILLISECONDS.sleep(travelMillis);
            } finally {
                lock.lock(); // Возвращаем блокировку
            }
            
            this.location = request.getPickup();
            log.info("Taxi {} arrived at pickup for passenger {}", id, request.getPassengerId());
            state.onArrivePickup(ctx, request);
        } finally {
            lock.unlock();
        }
    }

    public void moveToDropoff(RideRequest request, DispatchContext ctx) throws InterruptedException {
        lock.lock();
        try {
            double km = DistanceUtil.distanceKm(this.location, request.getDropoff());
            long travelMillis = DistanceUtil.travelMillis(km, speedKmh);
            double travelSeconds = travelMillis / 1000.0;
            log.info("Taxi {} moving to dropoff, distance: {} km, ETA: {} s", id, String.format("%.2f", km), String.format("%.2f", travelSeconds));
            
            lock.unlock(); // Освобождаем блокировку во время ожидания
            try {
                TimeUnit.MILLISECONDS.sleep(travelMillis);
            } finally {
                lock.lock(); // Возвращаем блокировку
            }
            
            this.location = request.getDropoff();
            log.info("Taxi {} arrived at dropoff for passenger {}", id, request.getPassengerId());
            state.onArriveDropoff(ctx, request);
            currentRequest = null;
        } finally {
            lock.unlock();
        }
    }

    public RideRequest getCurrentRequest() {
        lock.lock();
        try { return currentRequest; } finally { lock.unlock(); }
    }

    // Атомарная проверка и резервирование такси
    public boolean tryReserve(RideRequest request) {
        lock.lock();
        try {
            if (state instanceof AvailableState) {
                state = new EnRouteToPickupState(request);
                currentRequest = request;
                return true;
            }
            return false;
        } finally {
            lock.unlock();
        }
    }
}