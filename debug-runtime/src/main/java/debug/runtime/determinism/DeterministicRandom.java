package debug.runtime.determinism;

import debug.runtime.recording.RecordingContext;
import debug.runtime.scheduler.LogicalScheduler;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Deterministic pseudo-random generator tied to the current trace and scheduler slot.
 * This avoids reliance on {@link java.util.concurrent.ThreadLocalRandom} or the system clock.
 */
public class DeterministicRandom {

    private static final long MULTIPLIER = 6364136223846793005L;
    private static final long INCREMENT = 1442695040888963407L;

    private final Map<String, AtomicLong> stateByTrace = new ConcurrentHashMap<>();

    public int nextInt(int bound) {
        if (bound <= 0) {
            throw new IllegalArgumentException("bound must be positive");
        }
        long value = nextLong();
        long mod = Math.floorMod(value, bound);
        return (int) mod;
    }

    public long nextLong() {
        RecordingContext ctx = RecordingContext.get();
        String traceId = ctx != null ? ctx.getTraceId() : "global";

        long slot = LogicalScheduler.currentSlot() != null ? LogicalScheduler.currentSlot() : 0L;
        AtomicLong state = stateByTrace.computeIfAbsent(traceId,
                id -> new AtomicLong(hashSeed(id) ^ slot));

        return state.updateAndGet(prev -> prev * MULTIPLIER + INCREMENT);
    }

    private long hashSeed(String traceId) {
        long h = 1125899906842597L; // prime
        for (int i = 0; i < traceId.length(); i++) {
            h = 31 * h + traceId.charAt(i);
        }
        return h;
    }
}

