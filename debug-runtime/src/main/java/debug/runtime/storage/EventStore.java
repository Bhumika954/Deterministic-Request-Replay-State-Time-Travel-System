package debug.runtime.storage;

import debug.platform.v1.EventRecord;

import java.util.List;

/**
 * Durable append-only store for {@link EventRecord} instances.
 */
public interface EventStore {

    /**
     * Append a new event to the store. Implementations must be transactional and append-only.
     */
    void append(EventRecord eventRecord);

    /**
     * Find all events for a trace ordered by logical timestamp (and event id as tiebreaker).
     */
    List<EventRecord> findByTraceIdOrdered(String traceId);
}

