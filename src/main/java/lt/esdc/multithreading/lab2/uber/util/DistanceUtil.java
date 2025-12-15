package lt.esdc.multithreading.lab2.uber.util;

import lt.esdc.multithreading.lab2.uber.domain.Location;

public final class DistanceUtil {
    private static final double EARTH_RADIUS_KM = 6371.0;
    // Коэффициент ускорения времени: 1 секунда симуляции = 1 минута реального времени (60x ускорение)
    private static final double TIME_SCALE = 60.0;

    private DistanceUtil() {}

    public static double distanceKm(Location a, Location b) {
        double lat1 = Math.toRadians(a.getLat());
        double lon1 = Math.toRadians(a.getLon());
        double lat2 = Math.toRadians(b.getLat());
        double lon2 = Math.toRadians(b.getLon());
        double dlat = lat2 - lat1;
        double dlon = lon2 - lon1;
        double h = Math.sin(dlat/2) * Math.sin(dlat/2) +
                Math.cos(lat1) * Math.cos(lat2) * Math.sin(dlon/2) * Math.sin(dlon/2);
        double c = 2 * Math.atan2(Math.sqrt(h), Math.sqrt(1-h));
        return EARTH_RADIUS_KM * c;
    }

    public static long travelMillis(double km, double speedKmh) {
        if (km <= 0) return 50;
        double hours = km / Math.max(speedKmh, 1.0);
        // Ускоряем симуляцию: делим реальное время на коэффициент ускорения
        long millis = (long)(hours * 3600_000 / TIME_SCALE);
        return Math.max(millis, 50); // минимальное время, чтобы видеть движение
    }
}
