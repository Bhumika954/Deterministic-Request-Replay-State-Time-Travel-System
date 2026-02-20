package debug.runtime.determinism;

import debug.runtime.recording.RecordingContext;
import debug.runtime.scheduler.LogicalScheduler;
import debug.runtime.scheduler.SchedulerMode;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

/**
 * Clock that derives time solely from the logical scheduler slot, ensuring
 * deterministic behavior between live execution and replay.
 */
public class DeterministicClock {

    private static final Instant EPOCH = Instant.parse("2000-01-01T00:00:00Z");
    private static final long MILLIS_PER_SLOT = 1L;

    public Instant now() {
        RecordingContext ctx = RecordingContext.get();
        long slot = LogicalScheduler.currentSlot() != null ? LogicalScheduler.currentSlot() : 0L;

        // In LIVE and REPLAY we intentionally avoid touching the system clock.
        // Time is derived from logical progression only.
        return EPOCH.plusMillis(slot * MILLIS_PER_SLOT);
    }

    public ZonedDateTime nowUtc() {
        return now().atZone(ZoneOffset.UTC);
    }
}

