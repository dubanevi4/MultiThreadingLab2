package lt.esdc.multithreading.lab2.uber.domain;

public final class RideRequest {
    private final String passengerId;
    private final Location pickup;
    private final Location dropoff;
    private final double notifyRadiusKm;

    public RideRequest(String passengerId, Location pickup, Location dropoff, double notifyRadiusKm) {
        this.passengerId = passengerId;
        this.pickup = pickup;
        this.dropoff = dropoff;
        this.notifyRadiusKm = notifyRadiusKm;
    }

    public String getPassengerId() {
        return passengerId;
    }

    public Location getPickup() {
        return pickup;
    }

    public Location getDropoff() {
        return dropoff;
    }

    public double getNotifyRadiusKm() {
        return notifyRadiusKm;
    }
}
