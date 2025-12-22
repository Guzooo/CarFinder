package pl.guzooo.carfinder.async;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Controller {
    private final ExecutorService executorService = Executors.newCachedThreadPool();
}
