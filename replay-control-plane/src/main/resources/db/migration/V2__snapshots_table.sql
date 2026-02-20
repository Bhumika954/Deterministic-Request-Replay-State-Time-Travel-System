-- Snapshot storage for deterministic time-travel

CREATE TABLE IF NOT EXISTS snapshots (
    snapshot_id       VARCHAR(128) PRIMARY KEY,
    trace_id          VARCHAR(128) NOT NULL,
    service_name      VARCHAR(128) NOT NULL,
    logical_timestamp BIGINT       NOT NULL,
    last_event_id     VARCHAR(128),
    incremental       BOOLEAN      NOT NULL DEFAULT FALSE,
    snapshot_blob     BYTEA        NOT NULL,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_snapshots_trace_ts
    ON snapshots (trace_id, logical_timestamp);

