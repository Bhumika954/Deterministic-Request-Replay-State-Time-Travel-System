package debug.runtime.replay;

import debug.platform.v1.EventRecord;
import debug.platform.v1.RPCPayload;
import debug.runtime.scheduler.LogicalScheduler;
import debug.runtime.scheduler.ReplayBarrier;
import debug.runtime.scheduler.SchedulerMode;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Holds all state required to replay a single trace deterministically.
 *
 * This class is intentionally simple; concurrency control is delegated to higher layers.
 */
public class ReplaySession {

    private final String sessionId;
    private final String traceId;
    private final List<EventRecord> orderedEvents;
    private final Map<String, RPCPayload> recordedRpcs;
    private final LogicalScheduler scheduler;
    private final ReplayBarrier barrier;

    // Index into orderedEvents list - 0-based.
    private final AtomicInteger currentIndex = new AtomicInteger(0);

    public ReplaySession(String sessionId,
                         String traceId,
                         List<EventRecord> orderedEvents,
                         Map<String, RPCPayload> recordedRpcs,
                         LogicalScheduler scheduler,
                         ReplayBarrier barrier) {
        this.sessionId = Objects.requireNonNull(sessionId, "sessionId must not be null");
        this.traceId = Objects.requireNonNull(traceId, "traceId must not be null");
        this.orderedEvents = Objects.requireNonNull(orderedEvents, "orderedEvents must not be null");
        this.recordedRpcs = Objects.requireNonNull(recordedRpcs, "recordedRpcs must not be null");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler must not be null");
        this.barrier = Objects.requireNonNull(barrier, "barrier must not be null");
        this.scheduler.setMode(SchedulerMode.REPLAY);
    }

    public String getSessionId() {
        return sessionId;
    }

    public String getTraceId() {
        return traceId;
    }

    public List<EventRecord> getOrderedEvents() {
        return orderedEvents;
    }

    public Map<String, RPCPayload> getRecordedRpcs() {
        return recordedRpcs;
    }

    public LogicalScheduler getScheduler() {
        return scheduler;
    }

    public ReplayBarrier getBarrier() {
        return barrier;
    }

    public int getCurrentIndex() {
        return currentIndex.get();
    }

    public EventRecord getCurrentEvent() {
        int idx = currentIndex.get();
        if (idx < 0 || idx >= orderedEvents.size()) {
            return null;
        }
        return orderedEvents.get(idx);
    }

    public boolean hasMoreEvents() {
        return currentIndex.get() < orderedEvents.size();
    }

    /**
     * Advance the internal pointer to the next event.
     */
    public void advance() {
        currentIndex.incrementAndGet();
    }

    /**
     * Reset the index to the position of the event with the given id (or 0 if not found).
     */
    public void resetToEventId(String eventId) {
        int idx = 0;
        for (int i = 0; i < orderedEvents.size(); i++) {
            if (orderedEvents.get(i).getEventId().equals(eventId)) {
                idx = i;
                break;
            }
        }
        currentIndex.set(idx);
    }
}

