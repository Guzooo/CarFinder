package pl.guzooo.carfinder.async;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicReference;

import pl.guzooo.carfinder.utils.Precondition;

public class Task {
    private final String title;
    private final Runnable task;
    private final AtomicReference<Instant> startTime = new AtomicReference<>();
    private Future<?> future;
    private Duration duration;

    public Task(@NotNull String title, @NotNull Runnable task) {
        this.title = Objects.requireNonNull(title, "title can't be null");
        this.task = Objects.requireNonNull(task, "task can't be null");
    }

    public String getTitle(){
        return title;
    }

    public void run() {
        Precondition.checkState(
                startTime.compareAndSet(null, Instant.now()),
                "Task was started earlier");
        task.run();
        var endTime = Instant.now();
        duration = Duration.between(startTime.get(), endTime);
    }

    @Nullable
    public Instant getStartTime(){
        return startTime.get();
    }

    @Nullable
    public Future<?> getFuture() {
        return future;
    }

    public void setFuture(Future<?> future) {
        this.future = future;
    }

    @Nullable
    public Double getDurationInSeconds() {
        return duration == null
                ? null
                : duration.toMillis() / 1000.0;
    }
}
