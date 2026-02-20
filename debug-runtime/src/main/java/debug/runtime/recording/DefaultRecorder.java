package debug.runtime.recording;

import com.google.protobuf.ByteString;
import debug.platform.v1.EventRecord;
import debug.runtime.scheduler.LogicalScheduler;
import debug.runtime.storage.EventStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Default implementation of {@link Recorder} that persists {@link EventRecord}s
 * to the configured {@link EventStore}.
 */
@Component
public class DefaultRecorder implements Recorder {

    private static final Logger log = LoggerFactory.getLogger(DefaultRecorder.class);

    private final EventStore eventStore;
    private final LogicalScheduler logicalScheduler;

    public DefaultRecorder(EventStore eventStore, LogicalScheduler logicalScheduler) {
        this.eventStore = eventStore;
        this.logicalScheduler = logicalScheduler;
    }

    @Override
    public void recordEvent(EventType eventType, byte[] payload, Map<String, String> tags) {
        RecordingContext ctx = RecordingContext.get();
        if (ctx == null) {
            log.debug("No RecordingContext available, skipping event recording for type={}", eventType);
            return;
        }
        long slot = logicalScheduler.acquireSlot(ctx.getTraceId());
        EventRecord.Builder builder = baseBuilder(ctx, eventType.name(), slot);
        if (payload != null) {
            builder.setPayloadChecksum(ByteString.copyFrom(ChecksumUtil.sha256(payload)));
        }
        if (tags != null && !tags.isEmpty()) {
            builder.putAllTags(tags);
        }
        eventStore.append(builder.build());
    }

    @Override
    public void recordRpcSend(String targetService, String method, byte[] requestPayload, Map<String, String> tags) {
        Map<String, String> merged = ensureTags(tags);
        merged.put("direction", "send");
        merged.put("targetService", targetService);
        merged.put("method", method);
        recordEvent(EventType.RPC_SEND, requestPayload, merged);
    }

    @Override
    public void recordRpcReceive(String sourceService, String method, byte[] responsePayload, Map<String, String> tags) {
        Map<String, String> merged = ensureTags(tags);
        merged.put("direction", "receive");
        merged.put("sourceService", sourceService);
        merged.put("method", method);
        recordEvent(EventType.RPC_RECEIVE, responsePayload, merged);
    }

    @Override
    public void recordDbWrite(String entityName, String operation, byte[] payload, Map<String, String> tags) {
        Map<String, String> merged = ensureTags(tags);
        merged.put("entity", entityName);
        merged.put("operation", operation);
        recordEvent(EventType.DB_WRITE, payload, merged);
    }

    @Override
    public void recordAsyncBoundary(String boundaryDescription, Map<String, String> tags) {
        Map<String, String> merged = ensureTags(tags);
        merged.put("boundary", boundaryDescription);
        recordEvent(EventType.ASYNC_BOUNDARY, boundaryDescription.getBytes(StandardCharsets.UTF_8), merged);
    }

    @Override
    public void recordSnapshotPoint(String snapshotDescription, Map<String, String> tags) {
        Map<String, String> merged = ensureTags(tags);
        merged.put("snapshot", snapshotDescription);
        recordEvent(EventType.SNAPSHOT_POINT, snapshotDescription.getBytes(StandardCharsets.UTF_8), merged);
    }

    private EventRecord.Builder baseBuilder(RecordingContext ctx, String eventType, long slot) {
        String eventId = UUID.randomUUID().toString();
        return EventRecord.newBuilder()
                .setTraceId(ctx.getTraceId())
                .setEventId(eventId)
                .setParentEventId("") // Parent linkage can be enriched later.
                .setSpanId(ctx.getCurrentSpanId())
                .setServiceName("unknown") // Overridden via tags; services can refine via custom tags.
                .setEventType(eventType)
                .setLogicalTimestamp(slot)
                .setSchedulerSlot(slot)
                .setThreadId(Thread.currentThread().getName());
    }

    private Map<String, String> ensureTags(Map<String, String> tags) {
        return tags == null ? new HashMap<>() : new HashMap<>(tags);
    }
}

