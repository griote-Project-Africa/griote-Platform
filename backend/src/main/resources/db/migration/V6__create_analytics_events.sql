-- Append-only events behind the admin dashboards: a row is written once and never changed.
-- entity_type + entity_id point at any kind of content without one table per kind.
CREATE TABLE analytics_events (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    event_type   VARCHAR(50)  NOT NULL,
    entity_type  VARCHAR(30),
    entity_id    BIGINT,
    -- Null for a visitor, and for an account deleted since: its events stay in the counts, unattributed.
    account_id   BIGINT       REFERENCES accounts (id) ON DELETE SET NULL,
    ip_address   VARCHAR(45),
    country_code CHAR(2),
    user_agent   VARCHAR(500),
    metadata     JSONB        NOT NULL DEFAULT '{}'::jsonb,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX analytics_events_type_idx ON analytics_events (event_type, created_at DESC);
CREATE INDEX analytics_events_entity_idx ON analytics_events (entity_type, entity_id, created_at DESC);
CREATE INDEX analytics_events_account_idx ON analytics_events (account_id, created_at DESC);
CREATE INDEX analytics_events_country_idx ON analytics_events (country_code, created_at DESC);
CREATE INDEX analytics_events_created_idx ON analytics_events (created_at DESC);
