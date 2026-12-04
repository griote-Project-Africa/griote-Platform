-- Articles (member blog posts, same review lifecycle as depots) and announcements (messages
-- from the foundation, written by admins).
CREATE TABLE articles (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    author_id         BIGINT       NOT NULL REFERENCES accounts (id) ON DELETE CASCADE,
    -- A deleted category leaves the article without one rather than deleting it.
    category_id       BIGINT       REFERENCES categories (id) ON DELETE SET NULL,
    title             VARCHAR(255) NOT NULL,
    slug              VARCHAR(255) NOT NULL,
    subtitle          VARCHAR(500),
    content           TEXT         NOT NULL,
    cover_image       VARCHAR(1000),
    status            VARCHAR(20)  NOT NULL DEFAULT 'DRAFT'
                      CHECK (status IN ('DRAFT', 'PENDING', 'PUBLISHED', 'REJECTED', 'ARCHIVED')),
    rejection_reason  TEXT,
    read_time_minutes INTEGER      NOT NULL DEFAULT 1,
    view_count        BIGINT       NOT NULL DEFAULT 0,
    published_at      TIMESTAMPTZ,
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX articles_slug_idx ON articles (slug);
CREATE INDEX articles_author_idx ON articles (author_id, created_at DESC);
CREATE INDEX articles_category_idx ON articles (category_id);
CREATE INDEX articles_status_idx ON articles (status, created_at DESC);

CREATE TABLE article_tags (
    article_id BIGINT NOT NULL REFERENCES articles (id) ON DELETE CASCADE,
    tag_id     BIGINT NOT NULL REFERENCES tags (id) ON DELETE CASCADE,
    PRIMARY KEY (article_id, tag_id)
);

CREATE INDEX article_tags_tag_idx ON article_tags (tag_id);

CREATE TABLE announcements (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    -- The foundation's messages outlive the admin who wrote them.
    author_id    BIGINT       REFERENCES accounts (id) ON DELETE SET NULL,
    title        VARCHAR(255) NOT NULL,
    content      TEXT         NOT NULL,
    cover_image  VARCHAR(1000),
    status       VARCHAR(20)  NOT NULL DEFAULT 'DRAFT'
                 CHECK (status IN ('DRAFT', 'PUBLISHED', 'ARCHIVED')),
    is_featured  BOOLEAN      NOT NULL DEFAULT FALSE,
    priority     SMALLINT     NOT NULL DEFAULT 0,
    published_at TIMESTAMPTZ,
    archived_at  TIMESTAMPTZ,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX announcements_status_idx ON announcements (status, published_at DESC);
CREATE INDEX announcements_author_idx ON announcements (author_id);
