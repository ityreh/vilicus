# 004 - Goals, debts & net worth

| | |
|---|---|
| Status | implemented |
| Author | main + SubQ Savant |
| Date | 2026-12-18 |
| Related | `docs/product/CAPABILITIES.md` (Goals & debts, Net worth), specs 002-003, ADR 0001-0006 |

## Problem

The household can record money but cannot plan it long-term: there is no way
to save toward something, no record of what is still owed, and no single
number for where the household stands. All three answers exist in the data
already - transactions and account balances - or can be computed from a few
stored facts.

## Goals

- Household savings goals with a target and progress derived from the linked
  account's transactions.
- Standalone debts (loan facts) with a computed remaining schedule.
- A net worth figure: visible account balances minus remaining debt.
- A Planning page exposing all three (German/English).

## Non-goals

- Manual goal contributions - contributions come from transactions.
- Personal goals: goals are household-wide.
- Manual assets (house, car, pension) - roadmap.
- Debt payment automation or reminders.
- Dashboard wiring (spec 005).

## Constraints

- Finance module owns the data (`finance_*` tables, Liquibase changesets).
- Visibility follows the established rules: children have no planning view;
  mutations are admin-only (consistent with budgets and bills).
- Projection of goal progress must use only transactions on accounts the
  caller may see (`AccountAccess`).

## Proposed design

### Domain

`finance_goal`

| Column | Notes |
|---|---|
| id | BIGSERIAL |
| name | VARCHAR(120) |
| target_amount | NUMERIC(19,2) > 0 |
| target_date | DATE, nullable |
| account_id | FK finance_account - where the money is saved |
| started_on | DATE - only transactions from here count |
| status | ACTIVE / ARCHIVED (ACHIEVED is derived from progress) |
| created_by / created_at / updated_at | |

`finance_debt`

| Column | Notes |
|---|---|
| id | BIGSERIAL |
| name | VARCHAR(120) |
| principal | NUMERIC(19,2) > 0 - original amount |
| annual_interest_rate | NUMERIC(5,2) - percent, 0 allowed |
| monthly_payment | NUMERIC(19,2) > 0 |
| started_on | DATE |
| status | ACTIVE / ARCHIVED (PAID is derived from the schedule) |
| created_by / created_at / updated_at | |

### Computation

- **Goal progress** = net contributions on the linked account since
  `started_on`: `SUM(CREDIT amounts) - SUM(DEBIT amounts)`. Capped for display
  at the target; can be negative after withdrawals. One repository query.
- **Debt remaining** = annuity amortization from `started_on` to today with
  `monthly_payment` at `annual_interest_rate / 12` per month, unit-tested
  (zero interest, partial payoff, overpayment clamps to zero). Also derived:
  months remaining and payoff date.
- **Net worth** = sum of balances of the caller's visible accounts minus the
  remaining amount of all active debts.
- **ACHIEVED / PAID are derived at read time** (progress >= target, remaining
  == 0), never written back - imports change the underlying numbers without
  touching goal or debt rows.

### API (all under `/api/finance`, adult+ unless noted)

| Method | Path | Purpose |
|---|---|---|
| GET | `/goals` | goals with progress, contributions count |
| POST | `/goals` | create (admin) |
| PUT | `/goals/{id}` | update (admin) |
| DELETE | `/goals/{id}` | archive (admin) |
| GET | `/debts` | debts with remaining, months left, payoff date |
| POST | `/debts` | create (admin) |
| PUT | `/debts/{id}` | update (admin) |
| DELETE | `/debts/{id}` | archive (admin) |
| GET | `/net-worth` | `{assets, liabilities, netWorth}` |

Validation: target/principal/payment positive, interest 0-100, linked
account must be visible (`AccountAccess.require(VIEW)`), goal account must be
owned by the household.

### Frontend

- `pages/planning`: net worth card, goals table (name, target, progress bar,
  target date, linked account), debts table (name, remaining, months left,
  payoff date), create/edit forms for admins.
- i18n keys de/en, sidebar entry "Planning".

## Security

| Asset | Entry point | Threat | Mitigation |
|---|---|---|---|
| Money data | goal endpoints | member sees progress of an invisible account | progress query uses the linked account only after `AccountAccess.require(VIEW)`; goal list filters to visible accounts |
| Admin power | mutations | non-admin edits goals/debts | `access.requireAdmin()` in every mutating service method; 403 tests |
| Child access | all endpoints | child sees household planning | role check as in spec 003 |

## Acceptance criteria

- [ ] Goal progress equals CREDIT minus DEBIT on the linked account since `started_on`; a withdrawal lowers it; capped at the target for display.
- [ ] Debt remaining matches the amortization unit tests (0%, partial, overpaid → 0) and months/payoff date are derived.
- [ ] Net worth = visible balances - remaining debts, verified with two members and a private account.
- [ ] Non-admin mutations → 403; child reads → 403; unauthenticated → 401.
- [ ] Planning page renders all three sections and admin forms work (E2E smoke).
- [ ] Architecture test green; new endpoints covered by integration tests; full `check` green.

## Task breakdown

1. **Domain + changelog**: Goal, Debt entities, repositories, changeset, repository tests.
2. **Debt calculator**: amortization unit tests first, then the service.
3. **Goal service + API**: progress query, admin checks, tests.
4. **Debt service + API**: derived fields, tests.
5. **Net worth endpoint**: aggregation + tests.
6. **Frontend**: models, ApiService, Planning page, i18n, sidebar.
7. **E2E smoke + check**: create a goal and a debt as admin, see net worth update; full suite.

## Open questions

| Question | Owner | Answer |
|---|---|---|
| May adults create goals, or only admins (as assumed)? | you | admins |
| Should achieving a goal flip its status automatically? | you | yes - derived at read time |
