package debug.runtime.replay;

import com.google.protobuf.ByteString;
import debug.platform.v1.EventRecord;
import debug.platform.v1.RPCPayload;
import debug.platform.v1.SnapshotMetadata;
import debug.runtime.scheduler.LogicalScheduler;
import debug.runtime.scheduler.ReplayBarrier;
import debug.runtime.scheduler.SchedulerMode;
import debug.runtime.snapshot.SnapshotManager;
import debug.runtime.storage.EventStore;
import debug.runtime.storage.RpcPayloadStore;
import debug.runtime.storage.SnapshotStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Coordinates deterministic replay of a single trace by driving the LogicalScheduler and ReplayBarrier.
 *
 * This engine is intentionally stateless across sessions except for the session registry, which
 * will be used by the control-plane.
 */
@Component
public class ReplayEngine {

    private static final Logger log = LoggerFactory.getLogger(ReplayEngine.class);

    private final EventStore eventStore;
    private final RpcPayloadStore rpcPayloadStore;
    private final SnapshotStore snapshotStore;
    private final SnapshotManager snapshotManager;
    private final LogicalScheduler scheduler;
    private final ReplayBarrier barrier;
    private final ReplaySessionRegistry sessionRegistry;

    public ReplayEngine(EventStore eventStore,
                        RpcPayloadStore rpcPayloadStore,
                        SnapshotStore snapshotStore,
                        SnapshotManager snapshotManager,
                        LogicalScheduler scheduler,
                        ReplayBarrier barrier,
                        ReplaySessionRegistry sessionRegistry) {
        this.eventStore = eventStore;
        this.rpcPayloadStore = rpcPayloadStore;
        this.snapshotStore = snapshotStore;
        this.snapshotManager = snapshotManager;
        this.scheduler = scheduler;
        this.barrier = barrier;
        this.sessionRegistry = sessionRegistry;
    }

    public ReplaySession getSession(String sessionId) {
        return sessionRegistry.get(sessionId);
    }

    /**
     * Start a new replay session for the given trace.
     *
     * @return created ReplaySession
     */
    public ReplaySession startReplay(String traceId) {
        List<EventRecord> events = eventStore.findByTraceIdOrdered(traceId);
        if (events.isEmpty()) {
            throw new IllegalArgumentException("No events found for traceId=" + traceId);
        }

        List<RPCPayload> rpcPayloads = rpcPayloadStore.findByTraceId(traceId);
        Map<String, RPCPayload> rpcMap = indexRpcPayloads(rpcPayloads);

        // Find nearest snapshot <= first event's logical timestamp.
        long firstTs = events.get(0).getLogicalTimestamp();
        Optional<SnapshotMetadata> nearest = findNearestSnapshot(traceId, firstTs);
        nearest.ifPresent(sm -> {
            log.info("Restoring snapshot snapshotId={} for traceId={} at logicalTimestamp={}",
                    sm.getSnapshotId(), sm.getTraceId(), sm.getLogicalTimestamp());
            snapshotManager.restoreSnapshot(sm.getSnapshotId());
        });

        scheduler.setMode(SchedulerMode.REPLAY);

        String sessionId = UUID.randomUUID().toString();
        ReplaySession session = new ReplaySession(sessionId, traceId, events, rpcMap, scheduler, barrier);
        sessionRegistry.register(session);

        log.info("Started replay sessionId={} traceId={} events={}", sessionId, traceId, events.size());
        return session;
    }

    /**
     * Restore the replay session to the given eventId, using the nearest snapshot <= that event.
     */
    public void restoreToEvent(String sessionId, String eventId) {
        ReplaySession session = requireSession(sessionId);
        String traceId = session.getTraceId();

        EventRecord target = session.getOrderedEvents().stream()
                .filter(e -> e.getEventId().equals(eventId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Event not found: " + eventId));

        long ts = target.getLogicalTimestamp();
        Optional<SnapshotMetadata> nearest = findNearestSnapshot(traceId, ts);
        nearest.ifPresent(sm -> {
            log.info("Restoring snapshot snapshotId={} for traceId={} at logicalTimestamp={}",
                    sm.getSnapshotId(), sm.getTraceId(), sm.getLogicalTimestamp());
            snapshotManager.restoreSnapshot(sm.getSnapshotId());
        });

        // Reset scheduler to REPLAY mode.
        scheduler.setMode(SchedulerMode.REPLAY);

        session.resetToEventId(eventId);
        log.info("Replay sessionId={} restored to eventId={} at index={}",
                sessionId, eventId, session.getCurrentIndex());
    }

    /**
     * Release exactly one logical slot and advance to the next event.
     */
    public void step(String sessionId) {
        ReplaySession session = requireSession(sessionId);
        if (!session.hasMoreEvents()) {
            log.info("Replay sessionId={} has no more events to step", sessionId);
            return;
        }

        EventRecord event = session.getCurrentEvent();
        long slot = event.getSchedulerSlot();
        barrier.advance(session.getTraceId(), slot);
        session.advance();
    }

    /**
     * Continue replay until all remaining events have been released.
     */
    public void continueReplay(String sessionId) {
        ReplaySession session = requireSession(sessionId);
        while (session.hasMoreEvents()) {
            step(sessionId);
        }
    }

    private ReplaySession requireSession(String sessionId) {
        ReplaySession session = sessionRegistry.get(sessionId);
        if (session == null) {
            throw new IllegalArgumentException("Unknown replay sessionId: " + sessionId);
        }
        return session;
    }

    /**
     * Find the nearest snapshot for this traceId where logical_timestamp <= targetTs.
     */
    private Optional<SnapshotMetadata> findNearestSnapshot(String traceId, long targetTs) {
        List<SnapshotMetadata> snapshots = snapshotStore.listByTraceId(traceId);
        SnapshotMetadata best = null;
        for (SnapshotMetadata sm : snapshots) {
            if (sm.getLogicalTimestamp() <= targetTs) {
                if (best == null || sm.getLogicalTimestamp() > best.getLogicalTimestamp()) {
                    best = sm;
                }
            }
        }
        return Optional.ofNullable(best);
    }

    /**
     * Index RPC payloads by a synthetic key "method#callId".
     */
    private Map<String, RPCPayload> indexRpcPayloads(List<RPCPayload> payloads) {
        Map<String, RPCPayload> map = new HashMap<>();
        for (RPCPayload p : payloads) {
            String key = key(p.getMethod(), p.getCallId());
            map.put(key, p);
        }
        return map;
    }

    public static String key(String method, String callId) {
        return method + "#" + (callId == null ? "" : callId);
    }

    /**
     * For future use by transport / control-plane: verify an event's checksum matches the recorded one.
     */
    public void assertNoDivergence(EventRecord expected, ByteString actualChecksum,
                                   String actualEventId) {
        String expectedHex = bytesToHex(expected.getPayloadChecksum().toByteArray());
        String actualHex = bytesToHex(actualChecksum.toByteArray());
        if (!Objects.equals(expectedHex, actualHex)) {
            throw new ReplayDivergenceException(
                    "Replay divergence detected at eventId=" + expected.getEventId(),
                    expected.getEventId(),
                    actualEventId,
                    expectedHex,
                    actualHex
            );
        }
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}

