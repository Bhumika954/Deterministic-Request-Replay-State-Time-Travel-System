-- Tracing schema initialization

CREATE TABLE IF NOT EXISTS traces (
    trace_id    VARCHAR(128) PRIMARY KEY,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS events (
    trace_id          VARCHAR(128) NOT NULL,
    event_id          VARCHAR(128) PRIMARY KEY,
    parent_event_id   VARCHAR(128),
    span_id           VARCHAR(128) NOT NULL,
    service_name      VARCHAR(128) NOT NULL,
    event_type        VARCHAR(128) NOT NULL,
    logical_timestamp BIGINT       NOT NULL,
    scheduler_slot    BIGINT       NOT NULL,
    thread_id         VARCHAR(128) NOT NULL,
    payload_checksum  BYTEA        NOT NULL,
    tags              JSONB,
    tags_json         TEXT,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_events_trace_ts
    ON events (trace_id, logical_timestamp);

CREATE INDEX IF NOT EXISTS idx_events_event_id
    ON events (event_id);

CREATE TABLE IF NOT EXISTS rpc_payloads (
    trace_id         VARCHAR(128) NOT NULL,
    call_id          VARCHAR(128) PRIMARY KEY,
    method           VARCHAR(256) NOT NULL,
    request_payload  BYTEA,
    response_payload BYTEA,
    is_error         BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

