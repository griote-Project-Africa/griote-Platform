-- The papers that prove who a depositor is and that the thesis is theirs. They are as sensitive as
-- it gets: the files live in a private bucket, only admins read them, and they are deleted once
-- the review is over. Only the row of the verification stays, on the depot.
CREATE TABLE depot_proofs (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    depot_id    BIGINT       NOT NULL REFERENCES depots (id) ON DELETE CASCADE,
    kind        VARCHAR(20)  NOT NULL CHECK (kind IN ('IDENTITY', 'ENROLMENT', 'WORK')),
    storage_key VARCHAR(255) NOT NULL,
    filename    VARCHAR(255) NOT NULL,
    file_type   VARCHAR(100),
    file_size   BIGINT,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX depot_proofs_depot_idx ON depot_proofs (depot_id, created_at);
