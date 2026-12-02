-- The blog sorts its posts by what they are for, so a reader can look for a training or a piece of news.
ALTER TABLE articles ADD COLUMN kind VARCHAR(20) NOT NULL DEFAULT 'OTHER'
    CHECK (kind IN ('EDUCATION', 'INFORMATION', 'TRAINING', 'OTHER'));

CREATE INDEX articles_kind_idx ON articles (kind, created_at DESC);
