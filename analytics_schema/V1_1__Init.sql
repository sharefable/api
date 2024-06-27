-- INFO create database fable_analytics inside pg

-- al -> analytics log where data is stored as event
CREATE SCHEMA IF NOT EXISTS al;

CREATE TABLE al.activity
(
    id             SERIAL PRIMARY KEY,
    created_at     TIMESTAMP    NOT NULL,
    updated_at     TIMESTAMP    NOT NULL,
    event_time     TIMESTAMP    NOT NULL,
    ingestion_time TIMESTAMP    NOT NULL,
    enc_entity_id  BIGINT       NOT NULL,
    event          VARCHAR(255) NOT NULL,
    aid            VARCHAR(200),
    sid            VARCHAR(200),
    clock_offset   INT,
    tz             VARCHAR(100),
    payload        JSONB
);

CREATE INDEX ac_entity_event ON al.activity (enc_entity_id);
