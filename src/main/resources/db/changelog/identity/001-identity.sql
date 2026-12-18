-- liquibase formatted sql

-- changeset identity:001-household author:subq
-- comment: The one household this instance serves; the unique singleton column rejects a second row
CREATE TABLE identity_household (
    id BIGSERIAL PRIMARY KEY,
    singleton BOOLEAN NOT NULL DEFAULT TRUE,
    name VARCHAR(120) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uc_identity_household_singleton UNIQUE (singleton),
    CONSTRAINT ck_identity_household_singleton CHECK (singleton)
);

-- changeset identity:002-member author:subq
-- comment: Household members with their role, lockout state and credentials
CREATE TABLE identity_member (
    id BIGSERIAL PRIMARY KEY,
    household_id BIGINT NOT NULL REFERENCES identity_household(id) ON DELETE CASCADE,
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    display_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    failed_login_attempts INT NOT NULL DEFAULT 0,
    locked_until TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uc_identity_member_email UNIQUE (email),
    CONSTRAINT ck_identity_member_role CHECK (role IN ('ADMIN', 'ADULT', 'CHILD'))
);
CREATE INDEX idx_identity_member_household ON identity_member(household_id);

-- changeset identity:003-module-permission author:subq
-- comment: Explicit per-member override of a module toggle
CREATE TABLE identity_module_permission (
    id BIGSERIAL PRIMARY KEY,
    member_id BIGINT NOT NULL REFERENCES identity_member(id) ON DELETE CASCADE,
    module_key VARCHAR(40) NOT NULL,
    enabled BOOLEAN NOT NULL,
    CONSTRAINT uc_identity_module_permission UNIQUE (member_id, module_key)
);

-- changeset identity:004-invite author:subq
-- comment: One-time invitations; only the SHA-256 hash of the token is stored
CREATE TABLE identity_invite (
    id BIGSERIAL PRIMARY KEY,
    household_id BIGINT NOT NULL REFERENCES identity_household(id) ON DELETE CASCADE,
    email VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    accepted_at TIMESTAMPTZ,
    created_by BIGINT REFERENCES identity_member(id) ON DELETE SET NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uc_identity_invite_token_hash UNIQUE (token_hash),
    CONSTRAINT ck_identity_invite_role CHECK (role IN ('ADMIN', 'ADULT', 'CHILD'))
);
CREATE INDEX idx_identity_invite_email ON identity_invite(email);

-- changeset identity:005-audit-log author:subq
-- comment: Thin audit trail for sensitive identity mutations
CREATE TABLE identity_audit_log (
    id BIGSERIAL PRIMARY KEY,
    actor_member_id BIGINT,
    action VARCHAR(60) NOT NULL,
    target_type VARCHAR(40) NOT NULL,
    target_id BIGINT,
    detail VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_identity_audit_log_created_at ON identity_audit_log(created_at);
