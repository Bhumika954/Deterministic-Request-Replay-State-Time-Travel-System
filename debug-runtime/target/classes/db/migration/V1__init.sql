CREATE TABLE IF NOT EXISTS events (
    trace_id UUID NOT NULL,
    event_id UUID PRIMARY KEY,
    parent_event_id UUID,
    span_id VARCHAR(255),
    service_name VARCHAR(255) NOT NULL,
    event_type VARCHAR(255) NOT NULL,
    logical_timestamp BIGINT NOT NULL,
    scheduler_slot BIGINT NOT NULL,
    thread_id VARCHAR(255),
    payload_checksum BYTEA,
    tags_json TEXT
);

CREATE INDEX IF NOT EXISTS idx_events_trace_id
ON events(trace_id);
