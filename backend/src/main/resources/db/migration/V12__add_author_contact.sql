-- A verified author may be written to through the platform, never at their own address, and may
-- turn that off. The messages themselves are not kept: only who wrote to whom and when, which is
-- what the limits against harassment need.
ALTER TABLE member_profiles ADD COLUMN contactable BOOLEAN NOT NULL DEFAULT TRUE;

CREATE TABLE author_contacts (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sender_id  BIGINT      NOT NULL REFERENCES accounts (id) ON DELETE CASCADE,
    author_id  BIGINT      NOT NULL REFERENCES accounts (id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX author_contacts_sender_idx ON author_contacts (sender_id, created_at DESC);
CREATE INDEX author_contacts_author_idx ON author_contacts (author_id);
