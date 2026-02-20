package debug.runtime.recording;

import debug.runtime.scheduler.LogicalScheduler;
import debug.runtime.scheduler.SchedulerMode;
import org.springframework.lang.Nullable;

/**
 * Request/trace-scoped recording context bound to the current thread.
 * This is the central place where trace metadata and scheduler mode are stored.
 */
public final class RecordingContext {

    private static final ThreadLocal<RecordingContext> CURRENT = new ThreadLocal<>();

    private final String traceId;
    private final String currentSpanId;
    private final SchedulerMode replayMode;
    private final LogicalScheduler scheduler;

    public RecordingContext(String traceId,
                            String currentSpanId,
                            SchedulerMode replayMode,
                            LogicalScheduler scheduler) {
        if (traceId == null || traceId.isBlank()) {
            throw new IllegalArgumentException("traceId must not be null or blank");
        }
        if (currentSpanId == null || currentSpanId.isBlank()) {
            throw new IllegalArgumentException("currentSpanId must not be null or blank");
        }
        if (replayMode == null) {
            throw new IllegalArgumentException("replayMode must not be null");
        }
        if (scheduler == null) {
            throw new IllegalArgumentException("scheduler must not be null");
        }
        this.traceId = traceId;
        this.currentSpanId = currentSpanId;
        this.replayMode = replayMode;
        this.scheduler = scheduler;
    }

    public String getTraceId() {
        return traceId;
    }

    public String getCurrentSpanId() {
        return currentSpanId;
    }

    public SchedulerMode getReplayMode() {
        return replayMode;
    }

    public LogicalScheduler getScheduler() {
        return scheduler;
    }

    /**
     * Bind the given context to the current thread.
     */
    public static void set(RecordingContext context) {
        if (context == null) {
            throw new IllegalArgumentException("context must not be null");
        }
        CURRENT.set(context);
    }

    /**
     * @return Currently bound context or null if not initialized.
     */
    @Nullable
    public static RecordingContext get() {
        return CURRENT.get();
    }

    /**
     * Clear context from current thread.
     */
    public static void clear() {
        CURRENT.remove();
    }
}

