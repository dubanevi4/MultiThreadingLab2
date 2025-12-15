package lt.esdc.multithreading.lab2.uber.domain;
import java.util.Objects;

public final class Location {
    private final double lat;
    private final double lon;

    public Location(double lat, double lon) {
        this.lat = lat;
        this.lon = lon;
    }

    public double getLat() {
        return this.lat;
    }

    public double getLon() {
        return this.lon;
    }

    @Override
    public String toString() {
        return this.lat + ";" + this.lon;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Location)) return false;
        Location that = (Location) o;
        return Double.compare(lat, that.lat) == 0 && Double.compare(lon, that.lon) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.lat, this.lon);
    }
}
