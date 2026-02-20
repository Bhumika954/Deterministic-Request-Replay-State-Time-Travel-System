package debug.runtime.storage;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import debug.platform.v1.EventRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@Repository
public class PostgresEventStore implements EventStore {

    private static final Logger log = LoggerFactory.getLogger(PostgresEventStore.class);
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final JdbcTemplate jdbcTemplate;

    public PostgresEventStore(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    @Transactional
    public void append(EventRecord eventRecord) {

        String tagsJson = null;

        try {
            if (!eventRecord.getTagsMap().isEmpty()) {
                tagsJson = OBJECT_MAPPER.writeValueAsString(eventRecord.getTagsMap());
            }
        } catch (JsonProcessingException e) {
            log.warn("Failed to serialize tags", e);
        }

        jdbcTemplate.update(
                "INSERT INTO events (" +
                        "trace_id, event_id, parent_event_id, span_id, service_name, event_type, " +
                        "logical_timestamp, scheduler_slot, thread_id, payload_checksum, tags_json" +
                        ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",

                eventRecord.getTraceId(),
                eventRecord.getEventId(),
                eventRecord.getParentEventId(),
                eventRecord.getSpanId(),
                eventRecord.getServiceName(),
                eventRecord.getEventType(),
                eventRecord.getLogicalTimestamp(),
                eventRecord.getSchedulerSlot(),

                // STORE AS STRING. NO PARSING.
                eventRecord.getThreadId(),

                eventRecord.getPayloadChecksum().toByteArray(),
                tagsJson
        );
    }

    @Override
    public List<EventRecord> findByTraceIdOrdered(String traceId) {
        return jdbcTemplate.query(
                "SELECT trace_id, event_id, parent_event_id, span_id, service_name, event_type, " +
                        "logical_timestamp, scheduler_slot, thread_id, payload_checksum, tags_json " +
                        "FROM events WHERE trace_id = ? ORDER BY logical_timestamp ASC, event_id ASC",
                new Object[]{traceId},
                new EventRecordRowMapper()
        );
    }

    private static class EventRecordRowMapper implements RowMapper<EventRecord> {
        @Override
        public EventRecord mapRow(ResultSet rs, int rowNum) throws SQLException {

            EventRecord.Builder builder = EventRecord.newBuilder()
                    .setTraceId(rs.getString("trace_id"))
                    .setEventId(rs.getString("event_id"))
                    .setParentEventId(rs.getString("parent_event_id") == null ? "" : rs.getString("parent_event_id"))
                    .setSpanId(rs.getString("span_id"))
                    .setServiceName(rs.getString("service_name"))
                    .setEventType(rs.getString("event_type"))
                    .setLogicalTimestamp(rs.getLong("logical_timestamp"))
                    .setSchedulerSlot(rs.getLong("scheduler_slot"))

                    // READ AS STRING
                    .setThreadId(rs.getString("thread_id"))

                    .setPayloadChecksum(
                            com.google.protobuf.ByteString.copyFrom(
                                    rs.getBytes("payload_checksum") == null ?
                                            new byte[0] :
                                            rs.getBytes("payload_checksum")
                            )
                    );

            String tagsJson = rs.getString("tags_json");

            if (tagsJson != null && !tagsJson.isBlank()) {
                try {
                    Map<String, String> tags =
                            OBJECT_MAPPER.readValue(tagsJson, Map.class);
                    builder.putAllTags(tags);
                } catch (Exception ignored) {
                }
            }

            return builder.build();
        }
    }
}
