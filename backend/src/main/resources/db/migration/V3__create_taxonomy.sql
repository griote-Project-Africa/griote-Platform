-- Categories (one theme per depot or article) and tags (free words on either), both
-- managed by admins. Deleting one never deletes content: see V4 for the foreign keys.
CREATE TABLE categories (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    slug        VARCHAR(255) NOT NULL,
    description TEXT,
    color       VARCHAR(7),
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX categories_name_lower_idx ON categories (lower(name));
CREATE UNIQUE INDEX categories_slug_idx ON categories (slug);

CREATE TABLE tags (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name       VARCHAR(50)  NOT NULL,
    slug       VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX tags_name_lower_idx ON tags (lower(name));
CREATE UNIQUE INDEX tags_slug_idx ON tags (slug);
