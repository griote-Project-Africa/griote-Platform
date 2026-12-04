-- The public profile of an account. One row at most per account, created at sign-up and
-- removed with the account; a missing row simply means an empty profile.
CREATE TABLE member_profiles (
    account_id    BIGINT PRIMARY KEY REFERENCES accounts (id) ON DELETE CASCADE,
    bio           TEXT,
    date_of_birth DATE,
    linkedin_url  VARCHAR(1000),
    github_url    VARCHAR(1000),
    website_url   VARCHAR(1000),
    country       VARCHAR(100),
    picture_key   VARCHAR(255),
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
