package lt.esdc.multithreading.lab2.uber.state;

import lt.esdc.multithreading.lab2.uber.dispatch.DispatchContext;
import lt.esdc.multithreading.lab2.uber.domain.RideRequest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class EnRouteToDropoffState implements TaxiState {
    private static final Logger log = LogManager.getLogger(EnRouteToDropoffState.class);
    private final RideRequest request;

    public EnRouteToDropoffState(RideRequest request) { this.request = request; }

    @Override public String name() { return "EN_ROUTE_TO_DROPOFF"; }

    @Override
    public void onOffer(DispatchContext ctx, RideRequest newRequest) {
        // Везем пассажира — новые офферы не принимаем
        log.debug("Taxi {} busy: ignoring offer for passenger {}", ctx.getTaxi().getId(), newRequest.getPassengerId());
    }

    @Override
    public void onArrivePickup(DispatchContext ctx, RideRequest req) { /* noop */ }

    @Override
    public void onArriveDropoff(DispatchContext ctx, RideRequest req) {
        ctx.getTaxi().setState(new AvailableState());
        log.info("Taxi {} dropped off passenger {} and is now available", ctx.getTaxi().getId(), request.getPassengerId());
    }
}
