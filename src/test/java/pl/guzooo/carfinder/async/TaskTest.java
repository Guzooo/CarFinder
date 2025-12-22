package pl.guzooo.carfinder.async;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

class TaskTest {
    private static final String TASK_TITLE = "brushing teeth";
    private static final Duration SLEEP_TIME = Duration.ofMillis(20);
    private final ExecutorService executor = Executors.newCachedThreadPool();

    @Test
    void initialCondition() {
        var task = new Task(TASK_TITLE, () -> {});
        assertAll("Initial task state",
                () -> assertEquals(TASK_TITLE, task.getTitle()),
                () -> assertNull(task.getStartTime()),
                () -> assertNull(task.getFuture()),
                () -> assertNull(task.getDurationInSeconds()));
    }

    @Test
    void duringRun() {
        var task = sleepTask();
        executor.submit(task::run);
        assertAll("Task state during run",
                () -> assertEquals(TASK_TITLE, task.getTitle()),
                () -> assertNotNull(task.getStartTime()),
                () -> assertNull(task.getDurationInSeconds()));
    }

    @Test
    void afterRun() {
        var task = sleepTask();
        task.run();
        var second = SLEEP_TIME.toMillis() / 1000.0;
        var durationInSeconds = task.getDurationInSeconds();
        assertAll("Task state after run",
                () -> assertEquals(TASK_TITLE, task.getTitle()),
                () -> assertNotNull(task.getStartTime()),
                () -> assertNotNull(durationInSeconds));
        assertAll("Duration: " + second + " <= " + durationInSeconds + " < " + (second + 0.01),
                () -> assertTrue(durationInSeconds >= second),
                () -> assertTrue(durationInSeconds < second + 0.05));
    }

    @Test
    void doubleRun() {
        var task = new Task(TASK_TITLE, () -> {});
        assertDoesNotThrow(task::run);
        assertThrows(IllegalStateException.class, task::run);
    }

    @Test
    void doubleAsyncRun() {
        var task = new Task(TASK_TITLE, () -> {});
        var futures = List.of(
                executor.submit(task::run),
                executor.submit(task::run));
        long successfulRun = futures.stream()
                .filter(future -> !threwException(future, IllegalStateException.class))
                .count();
        assertEquals(1, successfulRun);
    }

    @Test
    void getFuture() {
        var task = new Task(TASK_TITLE, () -> {});
        var future = CompletableFuture.completedFuture(null);
        task.setFuture(future);
        assertSame(future, task.getFuture());
    }

    private Task sleepTask(){
        return new Task(TASK_TITLE, () -> {
            try {
                Thread.sleep(SLEEP_TIME);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
    }

    private boolean threwException(Future<?> future, Class<? extends Throwable> expected) {
        try {
            future.get();
            return false;
        } catch (ExecutionException | InterruptedException e) {
            if(expected.isInstance(e.getCause())) {
                return true;
            }
            throw new RuntimeException(e);
        }
    }
}