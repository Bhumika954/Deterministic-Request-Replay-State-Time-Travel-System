package debug.runtime.recording;

import java.util.Map;

/**
 * High-level recording API used by services to capture events for deterministic replay.
 */
public interface Recorder {

    enum EventType {
        REQUEST_RECEIVED,
        REQUEST_COMPLETED,
        RPC_SEND,
        RPC_RECEIVE,
        DB_WRITE,
        ASYNC_BOUNDARY,
        SNAPSHOT_POINT
    }

    void recordEvent(EventType eventType, byte[] payload, Map<String, String> tags);

    void recordRpcSend(String targetService,
                       String method,
                       byte[] requestPayload,
                       Map<String, String> tags);

    void recordRpcReceive(String sourceService,
                          String method,
                          byte[] responsePayload,
                          Map<String, String> tags);

    void recordDbWrite(String entityName,
                       String operation,
                       byte[] payload,
                       Map<String, String> tags);

    void recordAsyncBoundary(String boundaryDescription,
                             Map<String, String> tags);

    void recordSnapshotPoint(String snapshotDescription,
                             Map<String, String> tags);
}

