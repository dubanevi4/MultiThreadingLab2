package lt.esdc.multithreading.lab2.uber.dispatch;

import lt.esdc.multithreading.lab2.uber.domain.Taxi;

public final class DispatchContext {
    private final Taxi taxi;
    private final DispatchCenter center;

    public DispatchContext(Taxi taxi, DispatchCenter center) {
        this.taxi = taxi;
        this.center = center;
    }

    public Taxi getTaxi() { return taxi; }
    public DispatchCenter getCenter() { return center; }
}
