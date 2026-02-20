package debug.runtime.determinism;

import debug.runtime.scheduler.LogicalExecutor;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

/**
 * Facade over {@link LogicalExecutor} to discourage direct use of raw executors
 * and to ensure all async work participates in the logical schedule.
 */
@Component
public class DeterministicExecutor {

    private final LogicalExecutor logicalExecutor;

    public DeterministicExecutor(LogicalExecutor logicalExecutor) {
        this.logicalExecutor = Objects.requireNonNull(logicalExecutor, "logicalExecutor must not be null");
    }

    public void execute(Runnable runnable) {
        logicalExecutor.execute(runnable);
    }

    public <T> CompletableFuture<T> supplyAsync(Supplier<T> supplier) {
        return logicalExecutor.submit(supplier);
    }
}

