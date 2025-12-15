package lt.esdc.multithreading.lab2.uber.concurrent;

import lt.esdc.multithreading.lab2.uber.dispatch.DispatchCenter;
import lt.esdc.multithreading.lab2.uber.domain.RideRequest;

import java.util.concurrent.Callable;

public final class PassengerTask implements Callable<String> {
    private final RideRequest request;
    private final DispatchCenter center;

    public PassengerTask(RideRequest request, DispatchCenter center) {
        this.request = request;
        this.center = center;
    }

    @Override
    public String call() throws Exception {
        // Пассажир оповещает диспетчер о запросе
        center.offerToTaxi(request);
        return "Passenger " + request.getPassengerId() + " request submitted";
    }
}
