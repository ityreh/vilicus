-- liquibase formatted sql

-- changeset finance:005-goal author:subq
-- comment: Household savings goals; progress is derived from the linked account
CREATE TABLE finance_goal (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    target_amount NUMERIC(19,2) NOT NULL,
    target_date DATE,
    account_id BIGINT NOT NULL REFERENCES finance_account(id) ON DELETE CASCADE,
    started_on DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_by BIGINT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ck_finance_goal_target CHECK (target_amount > 0),
    CONSTRAINT ck_finance_goal_status CHECK (status IN ('ACTIVE', 'ARCHIVED'))
);

-- changeset finance:006-debt author:subq
-- comment: Standalone liabilities; remaining balance is computed from the schedule
CREATE TABLE finance_debt (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    principal NUMERIC(19,2) NOT NULL,
    annual_interest_rate NUMERIC(5,2) NOT NULL DEFAULT 0,
    monthly_payment NUMERIC(19,2) NOT NULL,
    started_on DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_by BIGINT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ck_finance_debt_principal CHECK (principal > 0),
    CONSTRAINT ck_finance_debt_rate CHECK (annual_interest_rate >= 0 AND annual_interest_rate <= 100),
    CONSTRAINT ck_finance_debt_payment CHECK (monthly_payment > 0),
    CONSTRAINT ck_finance_debt_status CHECK (status IN ('ACTIVE', 'ARCHIVED'))
);
