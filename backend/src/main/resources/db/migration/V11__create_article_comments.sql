-- Readers comment on the blog. A comment is plain text; an admin or its author deletes it, and
-- readers report the ones that need a look.
CREATE TABLE article_comments (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    article_id BIGINT       NOT NULL REFERENCES articles (id) ON DELETE CASCADE,
    author_id  BIGINT       NOT NULL REFERENCES accounts (id) ON DELETE CASCADE,
    body       VARCHAR(2000) NOT NULL,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- The comments of one article, oldest first, and the recent ones of one author for the rate limit.
CREATE INDEX article_comments_article_idx ON article_comments (article_id, created_at, id);
CREATE INDEX article_comments_author_idx ON article_comments (author_id, created_at DESC);

-- One report per reader and comment: reporting twice changes nothing.
CREATE TABLE article_comment_reports (
    comment_id  BIGINT      NOT NULL REFERENCES article_comments (id) ON DELETE CASCADE,
    reporter_id BIGINT      NOT NULL REFERENCES accounts (id) ON DELETE CASCADE,
    reason      VARCHAR(500),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    PRIMARY KEY (comment_id, reporter_id)
);

CREATE INDEX article_comment_reports_reporter_idx ON article_comment_reports (reporter_id);
