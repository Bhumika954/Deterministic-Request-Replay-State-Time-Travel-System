package debug.runtime.snapshot;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import debug.platform.v1.SnapshotMetadata;
import debug.runtime.storage.SnapshotStore;
import debug.runtime.storage.PostgresSnapshotStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Manages registration of {@link Snapshotable} components and coordinates creation and restoration
 * of service-local snapshots. Snapshot blobs are stored durably via {@link PostgresSnapshotStore}
 * and metadata via {@link SnapshotStore}.
 *
 * Snapshot payload format is internal to this class: a JSON object mapping componentId to
 * base64-encoded snapshot bytes.
 */
@Component
public class SnapshotManager {

    private static final Logger log = LoggerFactory.getLogger(SnapshotManager.class);

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final Map<String, Snapshotable> components =
            Collections.synchronizedMap(new HashMap<>());

    private final SnapshotStore snapshotStore;
    private final PostgresSnapshotStore postgresSnapshotStore;
    private final String serviceName;

    public SnapshotManager(SnapshotStore snapshotStore,
                           PostgresSnapshotStore postgresSnapshotStore,
                           @Value("${spring.application.name:unknown-service}") String serviceName) {
        this.snapshotStore = snapshotStore;
        this.postgresSnapshotStore = postgresSnapshotStore;
        this.serviceName = serviceName;
    }

    /**
     * Register a snapshotable component. Safe to call during application startup.
     */
    public void register(Snapshotable snapshotable) {
        if (snapshotable == null) {
            throw new IllegalArgumentException("snapshotable must not be null");
        }
        String id = snapshotable.componentId();
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("componentId must not be null or blank");
        }
        components.put(id, snapshotable);
        log.info("Registered snapshotable component: {}", id);
    }

    /**
     * Create a snapshot of all registered components for the given trace and logical position.
     *
     * @return generated snapshotId
     */
    public String createSnapshot(String traceId, String lastEventId, long logicalTimestamp) {
        if (traceId == null || traceId.isBlank()) {
            throw new IllegalArgumentException("traceId must not be null or blank");
        }
        String snapshotId = UUID.randomUUID().toString();

        Map<String, String> encodedSnapshots = new HashMap<>();
        synchronized (components) {
            for (Map.Entry<String, Snapshotable> entry : components.entrySet()) {
                String componentId = entry.getKey();
                Snapshotable component = entry.getValue();
                try {
                    byte[] bytes = component.snapshot();
                    if (bytes != null && bytes.length > 0) {
                        encodedSnapshots.put(componentId,
                                Base64.getEncoder().encodeToString(bytes));
                    }
                } catch (Exception e) {
                    log.warn("Failed to snapshot componentId={} for traceId={}, continuing",
                            componentId, traceId, e);
                }
            }
        }

        try {
            byte[] blob = OBJECT_MAPPER.writeValueAsBytes(encodedSnapshots);
            postgresSnapshotStore.saveSnapshotBlob(snapshotId, traceId, serviceName,
                    lastEventId, logicalTimestamp, blob);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize snapshot payload for snapshotId={}, traceId={}",
                    snapshotId, traceId, e);
            throw new IllegalStateException("Failed to serialize snapshot payload", e);
        }

        SnapshotMetadata metadata = SnapshotMetadata.newBuilder()
                .setSnapshotId(snapshotId)
                .setTraceId(traceId)
                .setServiceName(serviceName)
                .setLogicalTimestamp(logicalTimestamp)
                .setLastEventId(lastEventId == null ? "" : lastEventId)
                .setIncremental(false)
                .build();

        snapshotStore.saveMetadata(metadata);
        log.info("Created snapshot snapshotId={} traceId={} serviceName={} logicalTimestamp={}",
                snapshotId, traceId, serviceName, logicalTimestamp);
        return snapshotId;
    }

    /**
     * Restore the given snapshotId into all currently registered components.
     */
    public void restoreSnapshot(String snapshotId) {
        if (snapshotId == null || snapshotId.isBlank()) {
            throw new IllegalArgumentException("snapshotId must not be null or blank");
        }
        byte[] blob = postgresSnapshotStore.loadSnapshotBlob(snapshotId);
        if (blob == null || blob.length == 0) {
            log.warn("No snapshot blob found for snapshotId={}", snapshotId);
            return;
        }

        Map<String, String> encodedSnapshots;
        try {
            @SuppressWarnings("unchecked")
            Map<String, String> map = OBJECT_MAPPER.readValue(blob, Map.class);
            encodedSnapshots = map;
        } catch (Exception e) {
            log.error("Failed to deserialize snapshot blob for snapshotId={}", snapshotId, e);
            throw new IllegalStateException("Failed to deserialize snapshot blob", e);
        }

        synchronized (components) {
            for (Map.Entry<String, String> entry : encodedSnapshots.entrySet()) {
                String componentId = entry.getKey();
                Snapshotable component = components.get(componentId);
                if (component == null) {
                    log.debug("Skipping snapshot for unknown componentId={} (snapshotId={})",
                            componentId, snapshotId);
                    continue;
                }
                try {
                    byte[] data = Base64.getDecoder().decode(entry.getValue());
                    component.restore(data);
                    log.info("Restored componentId={} from snapshotId={}", componentId, snapshotId);
                } catch (Exception e) {
                    log.error("Failed to restore componentId={} from snapshotId={}",
                            componentId, snapshotId, e);
                }
            }
        }
    }
}

