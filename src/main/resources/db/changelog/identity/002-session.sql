-- liquibase formatted sql

-- changeset identity:006-session author:subq
-- comment: Spring Session JDBC storage, renamed to identity_session
CREATE TABLE identity_session (
    PRIMARY_ID CHAR(36) NOT NULL,
    SESSION_ID CHAR(36) NOT NULL,
    CREATION_TIME BIGINT NOT NULL,
    LAST_ACCESS_TIME BIGINT NOT NULL,
    MAX_INACTIVE_INTERVAL INT NOT NULL,
    EXPIRY_TIME BIGINT NOT NULL,
    PRINCIPAL_NAME VARCHAR(100),
    CONSTRAINT identity_session_pk PRIMARY KEY (PRIMARY_ID)
);
CREATE UNIQUE INDEX identity_session_ix1 ON identity_session (SESSION_ID);
CREATE INDEX identity_session_ix2 ON identity_session (EXPIRY_TIME);
CREATE INDEX identity_session_ix3 ON identity_session (PRINCIPAL_NAME);

CREATE TABLE identity_session_attributes (
    SESSION_PRIMARY_ID CHAR(36) NOT NULL,
    ATTRIBUTE_NAME VARCHAR(200) NOT NULL,
    ATTRIBUTE_BYTES BYTEA NOT NULL,
    CONSTRAINT identity_session_attributes_pk PRIMARY KEY (SESSION_PRIMARY_ID, ATTRIBUTE_NAME),
    CONSTRAINT identity_session_attributes_fk FOREIGN KEY (SESSION_PRIMARY_ID)
        REFERENCES identity_session (PRIMARY_ID) ON DELETE CASCADE
);
