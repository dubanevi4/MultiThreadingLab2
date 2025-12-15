package lt.esdc.multithreading.lab2.uber.concurrent;

import lt.esdc.multithreading.lab2.uber.dispatch.DispatchContext;
import lt.esdc.multithreading.lab2.uber.domain.RideRequest;
import lt.esdc.multithreading.lab2.uber.domain.Taxi;

import java.util.concurrent.Callable;

public final class TaxiMovementTask implements Callable<String> {
    private final Taxi taxi;
    private final DispatchContext ctx;
    private final RideRequest request;
    private final MovementType type;

    public enum MovementType {
        TO_PICKUP,
        TO_DROPOFF
    }

    public TaxiMovementTask(Taxi taxi, DispatchContext ctx, RideRequest request, MovementType type) {
        this.taxi = taxi;
        this.ctx = ctx;
        this.request = request;
        this.type = type;
    }

    @Override
    public String call() throws Exception {
        if (type == MovementType.TO_PICKUP) {
            taxi.moveToPickup(request, ctx);
            return String.format("Taxi %s completed pickup movement for passenger %s", 
                taxi.getId(), request.getPassengerId());
        } else {
            taxi.moveToDropoff(request, ctx);
            return String.format("Taxi %s completed dropoff movement for passenger %s", 
                taxi.getId(), request.getPassengerId());
        }
    }
}

