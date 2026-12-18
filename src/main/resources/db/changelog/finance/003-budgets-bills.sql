-- liquibase formatted sql

-- changeset finance:003-budget author:subq
-- comment: Monthly spending limit per category
CREATE TABLE finance_budget (
    id BIGSERIAL PRIMARY KEY,
    category_id BIGINT NOT NULL REFERENCES finance_category(id) ON DELETE CASCADE,
    year_month DATE NOT NULL,
    limit_amount NUMERIC(19,2) NOT NULL,
    created_by BIGINT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uc_finance_budget_category_month UNIQUE (category_id, year_month),
    CONSTRAINT ck_finance_budget_limit CHECK (limit_amount > 0)
);

-- changeset finance:004-bill author:subq
-- comment: Tracked recurring payments; paid/overdue state is derived, not stored
CREATE TABLE finance_bill (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    account_id BIGINT REFERENCES finance_account(id) ON DELETE SET NULL,
    category_id BIGINT REFERENCES finance_category(id) ON DELETE SET NULL,
    amount NUMERIC(19,2) NOT NULL,
    cadence VARCHAR(20) NOT NULL,
    next_due_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'TRACKED',
    created_by BIGINT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ck_finance_bill_cadence CHECK (cadence IN ('WEEKLY', 'MONTHLY', 'QUARTERLY', 'YEARLY')),
    CONSTRAINT ck_finance_bill_status CHECK (status IN ('TRACKED', 'ARCHIVED')),
    CONSTRAINT ck_finance_bill_amount CHECK (amount > 0)
);
CREATE INDEX idx_finance_bill_status_due ON finance_bill(status, next_due_date);
