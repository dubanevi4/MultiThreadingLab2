package lt.esdc.multithreading.lab2.uber.app;

import lt.esdc.multithreading.lab2.uber.dispatch.DispatchCenter;
import lt.esdc.multithreading.lab2.uber.io.FileLoader;
import lt.esdc.multithreading.lab2.uber.concurrent.PassengerTask;
import lt.esdc.multithreading.lab2.uber.domain.Taxi;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.net.URL;
import java.nio.file.Path;
import java.util.concurrent.*;

public final class Main {
    private static final Logger log = LogManager.getLogger(Main.class);

    public static void main(String[] args) throws Exception {
        URL resource = Main.class.getClassLoader().getResource("data/init.csv");
        if (resource == null) {
            throw new IllegalStateException("Файл data/init.csv не найден!");
        }
        Path initPath = Path.of(resource.toURI());

        var init = FileLoader.load(initPath);

        log.info("Loaded {} taxis and {} passenger requests", init.taxis.size(), init.requests.size());

        DispatchCenter center = DispatchCenter.getInstance();
        for (Taxi t : init.taxis) {
            center.registerTaxi(t);
        }

        ExecutorService pool = Executors.newFixedThreadPool(Math.max(4, init.requests.size()));
        CompletionService<String> cs = new ExecutorCompletionService<>(pool);

        // Несколько пассажиров вызывают одновременно
        for (var req : init.requests) {
            cs.submit(new PassengerTask(req, center));
        }

        // Сбор результатов от пассажиров
        for (int i = 0; i < init.requests.size(); i++) {
            Future<String> f = cs.take();
            log.info("Result: {}", f.get());
        }

        pool.shutdown();
        
        // Ожидаем завершения всех задач пассажиров
        if (!pool.awaitTermination(10, TimeUnit.SECONDS)) {
            pool.shutdownNow();
        }
        
        // Ждем завершения всех движений такси (включая движения к dropoff)
        // НЕ вызываем shutdown сразу, так как движения к dropoff запускаются позже
        ExecutorService movementExecutor = center.getMovementExecutor();
        log.info("Waiting for all taxi movements to complete (simulation runs 60x faster)...");
        
        // Ждем, пока все такси вернутся в состояние AVAILABLE
        // Это означает, что все поездки завершены
        boolean allAvailable = false;
        int maxWaitIterations = 120; // максимум 2 минуты (120 * 1 секунда)
        int iteration = 0;
        
        while (!allAvailable && iteration < maxWaitIterations) {
            allAvailable = true;
            for (Taxi taxi : center.getAllTaxis()) {
                if (!"AVAILABLE".equals(taxi.getState().name())) {
                    allAvailable = false;
                    break;
                }
            }
            
            if (!allAvailable) {
                TimeUnit.SECONDS.sleep(1);
                iteration++;
                if (iteration % 10 == 0) {
                    log.debug("Still waiting for taxis to complete rides... ({} seconds)", iteration);
                }
            }
        }
        
        // Теперь можно безопасно завершить executor
        movementExecutor.shutdown();
        if (!movementExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
            log.warn("Some taxi movements did not complete, forcing shutdown");
            movementExecutor.shutdownNow();
        }
        
        if (allAvailable) {
            log.info("Simulation complete - all taxis finished their rides and are available");
        } else {
            log.warn("Simulation complete - some taxis may still be busy");
        }
    }
}