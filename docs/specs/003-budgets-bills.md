# 003 - Budgets & bills

| | |
|---|---|
| Status | implemented |
| Author | main + SubQ Savant |
| Date | 2026-12-18 |
| Related | `docs/product/CAPABILITIES.md` (Budgets, Bills), spec 002, ADR 0001-0006 |

## Problem

The platform records money but does not help plan it. There is no way to see
whether a month is within its limits, and recurring payments (rent,
insurance, subscriptions) are invisible until they hit the account. Both
answers can already be derived from imported transactions - nothing surfaces
them.

## Goals

- A household budget per category per calendar month: limit, spent,
  remaining. Admin-managed.
- Bill *candidates* detected from imported history and confirmed by an admin
  into tracked bills with a predicted next due date.
- A finance overview endpoint that aggregates budget status and upcoming
  bills for the dashboard (wired to the UI in spec 005).
- Dedicated Budgets and Bills pages in the Angular app (German/English).

## Non-goals

- Dashboard wiring (spec 005).
- Email/push reminders, mark-paid, ICS calendar feed (roadmap).
- Budget rollover or per-member budgets.
- Executing payments - bills are forecasts.

## Constraints

- Finance module owns the data; tables are `finance_*`; schema changes are
  Liquibase changesets in `db/changelog/finance/`.
- Uses the existing household-global categories and imported transactions.
- Visibility uses `AccountAccess`: an adult's budget spending is computed over
  the accounts they can see.
- Management is admin-only; children do not see household budgets or bills.

## Proposed design

### Domain

`finance_budget`

| Column | Notes |
|---|---|
| id | BIGSERIAL |
| category_id | FK finance_category |
| year_month | DATE, always the first of the month |
| limit_amount | NUMERIC(19,2) > 0 |
| created_by / created_at / updated_at | member id + timestamps |

Unique `(category_id, year_month)` - one limit per category per month.

`finance_bill` (tracked bills only - candidates are computed, never stored)

| Column | Notes |
|---|---|
| id | BIGSERIAL |
| name | VARCHAR(120) |
| account_id | nullable, FK finance_account |
| category_id | nullable, FK finance_category |
| amount | NUMERIC(19,2) |
| cadence | WEEKLY / MONTHLY / QUARTERLY / YEARLY |
| next_due_date | DATE |
| status | TRACKED / ARCHIVED |
| created_by / created_at / updated_at | |

### Budget spending

For a member and month: sum of `amount` where `direction = 'DEBIT'`,
`tx_date` inside the month, category matches, and the account is visible to
the member. Remaining = limit - spent (may be negative). No rollover.

### Bill detection (deterministic, unit-tested)

Input: all DEBIT transactions of visible accounts, grouped by normalized
counterparty (trimmed, lowercased).

A group is a candidate when:

- at least 3 transactions,
- intervals between consecutive dates are similar - every interval within
  ±3 days of the median,
- amounts are similar - every amount within ±10% of the median.

Candidate output: counterparty, median amount, median interval mapped to a
cadence (7d → WEEKLY, 28-31d → MONTHLY, ~90d → QUARTERLY, ~365d → YEARLY),
occurrence count, last seen date, predicted next due date (last + cadence).
Groups not matching a cadence are reported with `cadence: null` and cannot be
tracked.

### Bill state (derived, never stored)

A tracked bill's state is computed on every read from its matching
transactions:

- **PAID** - a matching transaction exists in the current cycle; the
  displayed due date advances by the cadence until it is in the future.
- **OVERDUE** - the due date has passed and no matching transaction exists.
- **DUE** - due within 3 days.
- **UPCOMING** - otherwise.

A transaction matches a bill when it is a DEBIT, on the bill's account (when
set), within ±10% of the bill amount, dated within 7 days around the due date,
and its normalized counterparty equals the bill's normalized name. The name is
the match key - renaming a bill can stop matching, so the UI says so.

### API (all under `/api/finance`, session required)

| Method | Path | Access | Purpose |
|---|---|---|---|
| GET | `/budgets?month=YYYY-MM` | adult+ | limits with spent/remaining |
| PUT | `/budgets/{categoryId}?month=YYYY-MM` | admin | upsert `{limitAmount}` |
| DELETE | `/budgets/{categoryId}?month=YYYY-MM` | admin | remove |
| GET | `/bills` | adult+ | tracked bills, next due first |
| GET | `/bills/candidates` | admin | detected series |
| POST | `/bills` | admin | track `{name, amount, cadence, nextDueDate, accountId?, categoryId?}` |
| DELETE | `/bills/{id}` | admin | archive |
| GET | `/overview?month=YYYY-MM` | adult+ | budget totals + bills due in the next 30 days |

Validation: month format, positive limit, cadence enum, account (if given)
must be visible to the caller.

### Frontend

- `pages/budgets`: month picker, per-category rows with progress bar
  (spent/limit), inline limit editing for admins, delete.
- `pages/bills`: tracked bills table with next due date; for admins a
  candidates section with "track" and "dismiss".
- `ApiService` methods and models for the endpoints; i18n keys `de`/`en` for
  every label.

## Security

Threat model summary (`docs/templates/threat-model.md`):

| Asset | Entry point | Threat | Mitigation |
|---|---|---|---|
| Money data | budget/bill endpoints | member reads another's private spending | spending computed over `AccountAccess.visibleAccounts()` only |
| Admin power | budget/bill mutations | non-admin changes limits | `access.requireAdmin()` in every mutating service method; 403 tests |
| Child access | all endpoints | child sees household planning | child role rejected (403) by the service check |
| Bill creation | account reference | tracking a bill for an invisible account | `AccountAccess.require(account, VIEW)` before saving |

## Acceptance criteria

- [ ] Budget upsert/delete admin-only (403 for adult/child), one limit per category and month (409 or update on repeat), month validation.
- [ ] Spent is the DEBIT sum for that category and month over visible accounts only - verified with two members and private accounts.
- [ ] Detection unit tests: monthly series detected, irregular series rejected, amount outliers rejected, weekly/quarterly mapped correctly.
- [ ] Candidate confirm creates a tracked bill; archived bills disappear from the list.
- [ ] Overview returns totals for all budgets plus bills due within 30 days.
- [ ] Budgets and Bills pages work in the browser (E2E smoke: admin sets a limit, sees remaining change; adult invite + track flow covered by integration tests).
- [ ] Every new endpoint has contract tests; architecture test still green.
- [ ] Full `check` (backend, frontend, E2E) green.

## Task breakdown

1. **Domain + changelog**: Budget and Bill entities, repositories, Liquibase changeset, repository tests.
2. **Budget service + API**: upsert/delete/status with spending, admin checks, tests.
3. **Detection service**: candidate algorithm with unit tests.
4. **Bill service + API**: track/list/archive, candidates endpoint, tests.
5. **Overview endpoint**: aggregation + tests.
6. **Frontend**: models, ApiService methods, Budgets and Bills pages, i18n.
7. **E2E smoke + check**: budget flow in Playwright, full suite.

## Open questions

| Question | Owner | Answer |
|---|---|---|
| Should a bill be linkable to a category for better forecasts? | you | yes - optional category on bills |
| What happens when a tracked bill's due date passes - advance automatically or highlight? | you | highlight as overdue when no matching transaction exists |
| Should children see a budget for their own account? | you | no |
