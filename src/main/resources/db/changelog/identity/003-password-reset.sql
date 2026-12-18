-- liquibase formatted sql

-- changeset identity:007-password-reset author:subq
-- comment: One-time admin-issued password reset links
CREATE TABLE identity_password_reset (
    id BIGSERIAL PRIMARY KEY,
    member_id BIGINT NOT NULL REFERENCES identity_member(id) ON DELETE CASCADE,
    token_hash VARCHAR(64) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    used_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uc_identity_password_reset_token_hash UNIQUE (token_hash)
);
