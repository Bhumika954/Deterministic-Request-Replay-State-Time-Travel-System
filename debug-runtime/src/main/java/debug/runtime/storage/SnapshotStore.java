package debug.runtime.storage;

import debug.platform.v1.SnapshotMetadata;

import java.util.List;

/**
 * Abstraction for snapshot storage. Implementations are intentionally omitted in this phase.
 */
public interface SnapshotStore {

    void saveMetadata(SnapshotMetadata metadata);

    List<SnapshotMetadata> listByTraceId(String traceId);
}

