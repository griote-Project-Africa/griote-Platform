-- The texts, links and pictures of the public site that the team changes without a release. A key
-- with no row shows the original value written in the web app.
CREATE TABLE site_entries (
    entry_key  VARCHAR(80)   PRIMARY KEY,
    value      VARCHAR(4000) NOT NULL,
    updated_by BIGINT        REFERENCES accounts (id) ON DELETE SET NULL,
    updated_at TIMESTAMPTZ   NOT NULL
);

CREATE INDEX site_entries_updated_by_idx ON site_entries (updated_by);

-- The pictures the team keeps to use again.
CREATE TABLE media_images (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    url          VARCHAR(1000) NOT NULL UNIQUE,
    name         VARCHAR(255)  NOT NULL,
    content_type VARCHAR(100)  NOT NULL,
    size_bytes   BIGINT        NOT NULL,
    uploaded_by  BIGINT        REFERENCES accounts (id) ON DELETE SET NULL,
    created_at   TIMESTAMPTZ   NOT NULL
);

CREATE INDEX media_images_created_idx ON media_images (created_at DESC, id DESC);
CREATE INDEX media_images_uploaded_by_idx ON media_images (uploaded_by);
