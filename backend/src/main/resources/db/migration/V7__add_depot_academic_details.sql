-- A depot is a thesis: the academic details every submission is judged on. They stay nullable
-- because a draft may be incomplete; completeness is checked when the depot is sent to review.
ALTER TABLE depots
    ADD COLUMN level            VARCHAR(20)  CHECK (level IN ('MASTER', 'DOCTORATE')),
    ADD COLUMN institution_type VARCHAR(20)  CHECK (institution_type IN ('PUBLIC', 'PRIVATE')),
    ADD COLUMN institution      VARCHAR(255),
    ADD COLUMN discipline       VARCHAR(255),
    ADD COLUMN defense_year     SMALLINT     CHECK (defense_year BETWEEN 1950 AND 2100),
    ADD COLUMN language         VARCHAR(50),
    ADD COLUMN supervisor       VARCHAR(255);

CREATE INDEX depots_level_idx ON depots (level, published_at DESC);
