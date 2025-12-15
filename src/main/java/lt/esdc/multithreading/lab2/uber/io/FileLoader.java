package lt.esdc.multithreading.lab2.uber.io;

import lt.esdc.multithreading.lab2.uber.domain.Location;
import lt.esdc.multithreading.lab2.uber.domain.RideRequest;
import lt.esdc.multithreading.lab2.uber.domain.Taxi;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class FileLoader {
    public static final class InitData {
        public final List<Taxi> taxis;
        public final List<RideRequest> requests;
        public InitData(List<Taxi> taxis, List<RideRequest> requests) {
            this.taxis = taxis; this.requests = requests;
        }
    }

    public static InitData load(Path path) throws Exception {
        List<Taxi> taxis = new ArrayList<>();
        List<RideRequest> requests = new ArrayList<>();
        for (String line : Files.readAllLines(path)) {
            if (line.isBlank() || line.startsWith("#")) continue;
            String[] parts = line.split(",");
            if ("TAXI".equals(parts[0])) {
                String id = parts[1];
                double lat = Double.parseDouble(parts[2]);
                double lon = Double.parseDouble(parts[3]);
                double speed = Double.parseDouble(parts[4]);
                // area не используется в базовой логике, можно расширить фильтрацию по району
                taxis.add(new Taxi(id, new Location(lat, lon), speed));
            } else if ("PASSENGER".equals(parts[0])) {
                String pid = parts[1];
                double lat = Double.parseDouble(parts[2]);
                double lon = Double.parseDouble(parts[3]);
                double dlat = Double.parseDouble(parts[4]);
                double dlon = Double.parseDouble(parts[5]);
                double radius = Double.parseDouble(parts[6]);
                requests.add(new RideRequest(pid, new Location(lat, lon), new Location(dlat, dlon), radius));
            }
        }
        return new InitData(taxis, requests);
    }
}
