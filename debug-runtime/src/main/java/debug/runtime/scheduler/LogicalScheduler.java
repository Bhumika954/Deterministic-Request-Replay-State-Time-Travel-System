package debug.runtime.scheduler;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Assigns strictly increasing logical scheduler slots per trace and coordinates
 * with {@link ReplayBarrier} in REPLAY mode.
 */
@Component
public class LogicalScheduler {

    private final Map<String, AtomicLong> perTraceCounters = new ConcurrentHashMap<>();
    private final ReplayBarrier replayBarrier;

    private volatile SchedulerMode mode = SchedulerMode.LIVE;

    private static final ThreadLocal<Long> CURRENT_SLOT = new ThreadLocal<>();

    public LogicalScheduler(ReplayBarrier replayBarrier) {
        this.replayBarrier = replayBarrier;
    }

    public SchedulerMode getMode() {
        return mode;
    }

    public void setMode(SchedulerMode mode) {
        if (mode == null) {
            throw new IllegalArgumentException("mode must not be null");
        }
        this.mode = mode;
    }

    /**
     * Acquire the next logical scheduler slot for the given trace.
     * In REPLAY mode this will block until the slot is permitted by {@link ReplayBarrier}.
     */
    public long acquireSlot(String traceId) {
        if (traceId == null || traceId.isBlank()) {
            throw new IllegalArgumentException("traceId must not be null or blank");
        }
        long slot = perTraceCounters
                .computeIfAbsent(traceId, id -> new AtomicLong(0L))
                .incrementAndGet();

        if (mode == SchedulerMode.REPLAY) {
            try {
                replayBarrier.await(traceId, slot);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Interrupted while waiting for replay slot " + slot
                        + " for trace " + traceId, e);
            }
        }

        CURRENT_SLOT.set(slot);
        return slot;
    }

    public static Long currentSlot() {
        return CURRENT_SLOT.get();
    }

    public static void clearCurrentSlot() {
        CURRENT_SLOT.remove();
    }
}

