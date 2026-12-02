-- A reviewer can ask the author to complete a thesis instead of refusing it, and every decision keeps
-- its trace: who decided, when, and which checks they confirmed. The proof files are deleted after
-- the decision; this trace is what remains of the verification.
ALTER TABLE depots DROP CONSTRAINT depots_status_check;
ALTER TABLE depots ADD CONSTRAINT depots_status_check
    CHECK (status IN ('DRAFT', 'PENDING', 'CHANGES_REQUESTED', 'PUBLISHED', 'REJECTED', 'ARCHIVED'));

ALTER TABLE depots
    ADD COLUMN reviewed_by         BIGINT      REFERENCES accounts (id) ON DELETE SET NULL,
    ADD COLUMN reviewed_at         TIMESTAMPTZ,
    ADD COLUMN identity_checked    BOOLEAN     NOT NULL DEFAULT FALSE,
    ADD COLUMN proofs_checked      BOOLEAN     NOT NULL DEFAULT FALSE,
    ADD COLUMN originality_checked BOOLEAN     NOT NULL DEFAULT FALSE;

CREATE INDEX depots_reviewed_by_idx ON depots (reviewed_by);
