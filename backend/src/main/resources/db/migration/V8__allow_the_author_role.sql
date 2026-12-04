-- A member whose thesis was accepted becomes a verified author. USER and ADMIN keep their meaning.
ALTER TABLE accounts DROP CONSTRAINT accounts_role_check;
ALTER TABLE accounts ADD CONSTRAINT accounts_role_check CHECK (role IN ('USER', 'AUTHOR', 'ADMIN'));
