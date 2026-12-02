-- Depots (deposits of documents by a member) with their documents and tags. A depot follows
-- the review lifecycle DRAFT -> PENDING -> PUBLISHED or REJECTED, then ARCHIVED.
CREATE TABLE depots (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    owner_id         BIGINT       NOT NULL REFERENCES accounts (id) ON DELETE CASCADE,
    -- A deleted category leaves the depot without one rather than deleting it.
    category_id      BIGINT       REFERENCES categories (id) ON DELETE SET NULL,
    title            VARCHAR(255) NOT NULL,
    slug             VARCHAR(255) NOT NULL,
    description      TEXT,
    cover_image      VARCHAR(1000),
    status           VARCHAR(20)  NOT NULL DEFAULT 'DRAFT'
                     CHECK (status IN ('DRAFT', 'PENDING', 'PUBLISHED', 'REJECTED', 'ARCHIVED')),
    rejection_reason TEXT,
    view_count       BIGINT       NOT NULL DEFAULT 0,
    download_count   BIGINT       NOT NULL DEFAULT 0,
    published_at     TIMESTAMPTZ,
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX depots_slug_idx ON depots (slug);
CREATE INDEX depots_owner_idx ON depots (owner_id, created_at DESC);
CREATE INDEX depots_category_idx ON depots (category_id);
CREATE INDEX depots_status_idx ON depots (status, created_at DESC);

CREATE TABLE documents (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    depot_id       BIGINT       NOT NULL REFERENCES depots (id) ON DELETE CASCADE,
    uploader_id    BIGINT       NOT NULL REFERENCES accounts (id) ON DELETE CASCADE,
    -- The key of the file in object storage; browsers get it through /api/files or the download route.
    storage_key    VARCHAR(255) NOT NULL,
    filename       VARCHAR(255) NOT NULL,
    file_type      VARCHAR(100),
    file_size      BIGINT,
    description    TEXT,
    download_count BIGINT       NOT NULL DEFAULT 0,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at     TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX documents_depot_idx ON documents (depot_id, created_at DESC);
CREATE INDEX documents_uploader_idx ON documents (uploader_id);

CREATE TABLE depot_tags (
    depot_id BIGINT NOT NULL REFERENCES depots (id) ON DELETE CASCADE,
    tag_id   BIGINT NOT NULL REFERENCES tags (id) ON DELETE CASCADE,
    PRIMARY KEY (depot_id, tag_id)
);

CREATE INDEX depot_tags_tag_idx ON depot_tags (tag_id);
