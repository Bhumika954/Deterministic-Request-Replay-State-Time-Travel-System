package debug.runtime.storage;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import debug.platform.v1.SnapshotMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.lob.DefaultLobHandler;
import org.springframework.jdbc.support.lob.LobHandler;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Postgres-backed implementation of {@link SnapshotStore}, including accessors for
 * reading and writing snapshot blobs.
 *
 * Expected table layout:
 *
 * snapshots(
 *   snapshot_id       VARCHAR PRIMARY KEY,
 *   trace_id          VARCHAR NOT NULL,
 *   service_name      VARCHAR NOT NULL,
 *   logical_timestamp BIGINT  NOT NULL,
 *   last_event_id     VARCHAR,
 *   incremental       BOOLEAN NOT NULL,
 *   snapshot_blob     BYTEA   NOT NULL,
 *   created_at        TIMESTAMPTZ NOT NULL DEFAULT NOW()
 * );
 */
@Repository
public class PostgresSnapshotStore implements SnapshotStore {

    private static final Logger log = LoggerFactory.getLogger(PostgresSnapshotStore.class);

    private static final LobHandler LOB_HANDLER = new DefaultLobHandler();

    private final JdbcTemplate jdbcTemplate;

    public PostgresSnapshotStore(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void saveMetadata(SnapshotMetadata metadata) {
        if (metadata == null) {
            throw new IllegalArgumentException("metadata must not be null");
        }
        try {
            jdbcTemplate.update(con -> {
                var ps = con.prepareStatement(
                        "INSERT INTO snapshots (" +
                                "snapshot_id, trace_id, service_name, logical_timestamp, " +
                                "last_event_id, incremental, snapshot_blob" +
                                ") VALUES (?, ?, ?, ?, ?, ?, COALESCE(snapshot_blob, '\\x'::bytea)) " +
                                "ON CONFLICT (snapshot_id) DO UPDATE SET " +
                                "trace_id = EXCLUDED.trace_id, " +
                                "service_name = EXCLUDED.service_name, " +
                                "logical_timestamp = EXCLUDED.logical_timestamp, " +
                                "last_event_id = EXCLUDED.last_event_id, " +
                                "incremental = EXCLUDED.incremental");
                ps.setString(1, metadata.getSnapshotId());
                ps.setString(2, metadata.getTraceId());
                ps.setString(3, metadata.getServiceName());
                ps.setLong(4, metadata.getLogicalTimestamp());
                ps.setString(5, metadata.getLastEventId());
                ps.setBoolean(6, metadata.getIncremental());
                return ps;
            });
        } catch (DataAccessException e) {
            log.error("Failed to save snapshot metadata snapshotId={}", metadata.getSnapshotId(), e);
            throw e;
        }
    }

    @Override
    public List<SnapshotMetadata> listByTraceId(String traceId) {
        if (traceId == null || traceId.isBlank()) {
            throw new IllegalArgumentException("traceId must not be null or blank");
        }
        try {
            return jdbcTemplate.query(
                    "SELECT snapshot_id, trace_id, service_name, logical_timestamp, " +
                            "last_event_id, incremental " +
                            "FROM snapshots WHERE trace_id = ? ORDER BY logical_timestamp ASC",
                    new Object[]{traceId},
                    new SnapshotMetadataRowMapper());
        } catch (DataAccessException e) {
            log.error("Failed to list snapshots for traceId={}", traceId, e);
            throw e;
        }
    }

    /**
     * Persist a snapshot blob together with basic metadata.
     */
    public void saveSnapshotBlob(String snapshotId,
                                 String traceId,
                                 String serviceName,
                                 String lastEventId,
                                 long logicalTimestamp,
                                 byte[] blob) {
        if (snapshotId == null || snapshotId.isBlank()) {
            throw new IllegalArgumentException("snapshotId must not be null or blank");
        }
        try {
            jdbcTemplate.update(con -> {
                var ps = con.prepareStatement(
                        "INSERT INTO snapshots (" +
                                "snapshot_id, trace_id, service_name, logical_timestamp, " +
                                "last_event_id, incremental, snapshot_blob" +
                                ") VALUES (?, ?, ?, ?, ?, FALSE, ?) " +
                                "ON CONFLICT (snapshot_id) DO UPDATE SET " +
                                "trace_id = EXCLUDED.trace_id, " +
                                "service_name = EXCLUDED.service_name, " +
                                "logical_timestamp = EXCLUDED.logical_timestamp, " +
                                "last_event_id = EXCLUDED.last_event_id, " +
                                "incremental = EXCLUDED.incremental, " +
                                "snapshot_blob = EXCLUDED.snapshot_blob");
                ps.setString(1, snapshotId);
                ps.setString(2, traceId);
                ps.setString(3, serviceName);
                ps.setLong(4, logicalTimestamp);
                ps.setString(5, lastEventId);
                LOB_HANDLER.getLobCreator().setBlobAsBytes(ps, 6, blob == null ? new byte[0] : blob);
                return ps;
            });
        } catch (DataAccessException e) {
            log.error("Failed to save snapshot blob snapshotId={} traceId={}", snapshotId, traceId, e);
            throw e;
        }
    }

    /**
     * Load only the raw snapshot blob for the given snapshotId.
     */
    public byte[] loadSnapshotBlob(String snapshotId) {
        if (snapshotId == null || snapshotId.isBlank()) {
            throw new IllegalArgumentException("snapshotId must not be null or blank");
        }
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT snapshot_blob FROM snapshots WHERE snapshot_id = ?",
                    new Object[]{snapshotId},
                    (rs, rowNum) -> LOB_HANDLER.getBlobAsBytes(rs, "snapshot_blob"));
        } catch (DataAccessException e) {
            log.error("Failed to load snapshot blob snapshotId={}", snapshotId, e);
            throw e;
        }
    }

    private static class SnapshotMetadataRowMapper implements RowMapper<SnapshotMetadata> {
        @Override
        public SnapshotMetadata mapRow(ResultSet rs, int rowNum) throws SQLException {
            return SnapshotMetadata.newBuilder()
                    .setSnapshotId(rs.getString("snapshot_id"))
                    .setTraceId(rs.getString("trace_id"))
                    .setServiceName(rs.getString("service_name"))
                    .setLogicalTimestamp(rs.getLong("logical_timestamp"))
                    .setLastEventId(rs.getString("last_event_id") == null ? "" : rs.getString("last_event_id"))
                    .setIncremental(rs.getBoolean("incremental"))
                    .build();
        }
    }
}

