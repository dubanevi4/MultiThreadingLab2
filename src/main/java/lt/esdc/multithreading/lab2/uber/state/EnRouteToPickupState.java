package lt.esdc.multithreading.lab2.uber.state;

import lt.esdc.multithreading.lab2.uber.dispatch.DispatchContext;
import lt.esdc.multithreading.lab2.uber.domain.RideRequest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class EnRouteToPickupState implements TaxiState {
    private static final Logger log = LogManager.getLogger(EnRouteToPickupState.class);
    private final RideRequest request;

    public EnRouteToPickupState(RideRequest request) {
        this.request = request;
    }

    @Override public String name() { return "EN_ROUTE_TO_PICKUP"; }

    @Override
    public void onOffer(DispatchContext ctx, RideRequest newRequest) {
        // В пути к пикапу новые офферы игнорируются или переоценка зависит от политики
        log.debug("Taxi {} ignoring new offer while en route to pickup", ctx.getTaxi().getId());
    }

    @Override
    public void onArrivePickup(DispatchContext ctx, RideRequest req) {
        log.info("Taxi {} picked up passenger {}", ctx.getTaxi().getId(), request.getPassengerId());
        ctx.getTaxi().setState(new EnRouteToDropoffState(request));
        // Запускаем движение к точке назначения
        ctx.getCenter().startDropoffMovement(ctx.getTaxi(), request);
    }

    @Override
    public void onArriveDropoff(DispatchContext ctx, RideRequest req) { /* noop */ }
}