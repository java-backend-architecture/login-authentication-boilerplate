-- Standard Spring Security schema (PostgreSQL). username here is the account UUID
-- stored as a string. The key never changes, so ON UPDATE CASCADE is not needed.
--
-- Plain VARCHAR is case-sensitive in PostgreSQL. Case-insensitivity for logins is
-- provided by the application: logins are normalized (stripped, lower case) before
-- every insert and lookup, see Logins.normalize.
CREATE TABLE users (
    username VARCHAR(50)  NOT NULL,
    password VARCHAR(500) NOT NULL,
    enabled  BOOLEAN      NOT NULL,

    CONSTRAINT pk_users PRIMARY KEY (username)
);

CREATE TABLE authorities (
    username  VARCHAR(50) NOT NULL,
    authority VARCHAR(50) NOT NULL,

    CONSTRAINT fk_authorities_users
        FOREIGN KEY (username) REFERENCES users (username) ON DELETE CASCADE
);

CREATE UNIQUE INDEX ix_auth_username ON authorities (username, authority);

-- Logins (email, phone, etc.) -> account key.
-- An account may have several logins. Adding, removing or changing a login
-- touches only this table; the account key stays the same.
--
-- Logins are stored normalized. The application normalizes before every write;
-- the CHECK below is a safety net for writes that bypass the code (manual SQL, imports).
-- Together with the primary key it makes logins unique over the normalized value.
--
-- Notes:
--   * trim() in PostgreSQL strips spaces only, Java strip() strips all Unicode
--     whitespace, so the code stays the source of truth.
--   * lower() for non-ASCII characters depends on the database collation,
--     the code uses Locale.ROOT.
CREATE TABLE logins (
    login   VARCHAR(50) NOT NULL,
    user_id VARCHAR(50) NOT NULL,

    CONSTRAINT pk_logins PRIMARY KEY (login),
    CONSTRAINT ck_logins_normalized CHECK (login = lower(trim(login))),
    CONSTRAINT fk_logins_users
        FOREIGN KEY (user_id) REFERENCES users (username) ON DELETE CASCADE
);

CREATE INDEX ix_logins_user_id ON logins (user_id);