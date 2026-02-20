package debug.runtime.scheduler;

import debug.runtime.recording.Recorder;
import debug.runtime.recording.RecordingContext;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.function.Supplier;

@Component
public class LogicalExecutor {

    private static final Logger log = LoggerFactory.getLogger(LogicalExecutor.class);

    private ExecutorService delegate;

    private final LogicalScheduler logicalScheduler;
    private final Recorder recorder;

    public LogicalExecutor(LogicalScheduler logicalScheduler, Recorder recorder) {
        this.logicalScheduler = Objects.requireNonNull(logicalScheduler);
        this.recorder = Objects.requireNonNull(recorder);
    }

    @PostConstruct
    public void init() {
        this.delegate = Executors.newFixedThreadPool(
                Math.max(4, Runtime.getRuntime().availableProcessors())
        );
    }

    public void execute(Runnable runnable) {
        submit(() -> {
            runnable.run();
            return null;
        });
    }

    public <T> CompletableFuture<T> submit(Supplier<T> supplier) {
        RecordingContext parentCtx = RecordingContext.get();

        return CompletableFuture.supplyAsync(() -> {

            if (parentCtx != null) {
                RecordingContext.set(parentCtx);
            }

            RecordingContext ctx = RecordingContext.get();
            String traceId = ctx != null ? ctx.getTraceId() : "no-trace";

            long slot = logicalScheduler.acquireSlot(traceId);

            try {
                recorder.recordAsyncBoundary(
                        "async-task-" + UUID.randomUUID(),
                        Map.of("slot", Long.toString(slot))
                );
            } catch (Exception e) {
                log.debug("Async boundary record failed", e);
            }

            try {
                return supplier.get();
            } finally {
                LogicalScheduler.clearCurrentSlot();
            }

        }, delegate);
    }
}
