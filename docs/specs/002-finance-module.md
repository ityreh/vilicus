# 002 - Finance module restructure

| | |
|---|---|
| Status | implemented |
| Author | main + SubQ Savant |
| Date | 2026-12-18 |
| Related | ADR 0001-0006, spec 001, `docs/product/CAPABILITIES.md` (Finance module), `CONTEXT.md` |

## Problem

Finance is only half a module: layer-first packages (`controller/`, `service/`,
`repository/` at the module root), unprefixed table names, endpoints outside
`/api/finance`, a duplicate `users` table bridged from identity, auth-era DTOs,
and no per-account access control. Budgets, bills and goals will build on it,
so it must become a proper module first.

## Goals

- `finance.api` + `finance.internal` structure verified by Spring Modulith.
- Module-owned tables with the `finance_` prefix; no `users` table.
- People referenced by `member_id` directly (identity resolves the rest).
- Per-account access: owner + shared flag, enforced in the service layer.
- All endpoints under `/api/finance/**`; frontend services updated.
- Problem+json errors with stable codes for finance-specific failures.

## Non-goals

- New finance features (budgets, bills, goals, net worth) - specs 003 and 004.
- Dashboard/analytics endpoints.
- Manual transaction entry: the ledger stays import-only.
- Rewriting the CAMT parser.

## Constraints

- Existing behavior (import preview/confirm, categorization, queries) keeps
  working; existing tests move with the code.
- No real household data exists yet, so the schema may still be rewritten
  (see Migration).
- Member references are IDs only (ADR 0002); no cross-module FKs.

## Proposed design

### Module layout

```
de.ityreh.vilicus.finance
├── api                      AccountId, AccountAccess, AccountAction, events
└── internal
    ├── domain               Account, Transaction, Category, CategoryRule
    ├── repository
    ├── service              AccountService, TransactionService, ImportService, CamtParser
    └── web                  controllers + dto
```

- `finance.api.AccountAccess`:

  ```java
  public interface AccountAccess {
      void require(AccountId account, AccountAction action);
      List<AccountId> visibleAccounts();
  }
  ```

  `AccountAction` is `VIEW` or `MANAGE`. Other modules (dashboards, future
  gamification) use this instead of touching finance tables.

### Data model

| Table | Content |
|---|---|
| `finance_account` | id, owner_member_id, shared, iban, name, type, currency, balance, status, created_at, updated_at |
| `finance_transaction` | id, account_id, tx_id, tx_date, amount, direction, description, counterparty, category_id, status, tags/notes, timestamps |
| `finance_category` | id, name, color, "order", created_at - defaults + household-defined |
| `finance_category_rule` | id, category_id, pattern, "order", timestamps |

- The `users` table, `User` entity, `UserRepository` and
  `UserProjectionListener` are deleted.
- Visibility rules (enforced by `AccountAccess`):

  | Role | Sees |
  |---|---|
  | admin | every account |
  | adult | shared accounts + own accounts |
  | child | own accounts only |

- Account creation/editing and category management are admin-only.
  Categories and category rules are household-global (not per-member).

### Migration

Nothing is deployed yet, so the finance baseline changelog is rewritten to
the final module schema instead of layering rename/backfill changesets on top
of `001-baseline.sql` (normally forbidden once deployed - it is not). The dev
docker volume is dropped and recreated, which discards only demo data. After
this spec, changelog rewrites stop.

### API

All endpoints move under `/api/finance`, require a session, and enforce
account access where an account is involved:

| Method | Path |
|---|---|
| GET/POST | `/api/finance/accounts` (list returns visible accounts only) |
| GET/PUT/DELETE | `/api/finance/accounts/{id}` |
| GET | `/api/finance/transactions` (+ `/filter`, `/by-category/{id}`, `/{id}`, `/stats`) |
| PUT | `/api/finance/transactions/{id}/category` |
| POST | `/api/finance/transactions/recategorize` |
| POST | `/api/finance/accounts/{accountId}/import/preview` |
| POST | `/api/finance/accounts/{accountId}/import/confirm` |

Errors: RFC 9457 problem+json with stable codes (`CAMT_PARSE_FAILED`,
`RESOURCE_NOT_FOUND`, `ACCESS_DENIED` from shared).

## Security

Threat model summary (full template: `docs/templates/threat-model.md`):

| Asset | Entry point | Threat | Mitigation |
|---|---|---|---|
| Money data | account endpoints | IDOR - member reads another's personal account | `AccountAccess.require` in every account-scoped service method; tests per role |
| Money data | list endpoints | incidental exposure through lists | queries scoped to visible account IDs, never filtered after loading |
| Money data | child role | shared accounts visible to children | child visibility is owner-only; test asserts shared account is hidden |
| Imports | file upload | malformed/huge XML | existing size + format limits kept |

## Acceptance criteria

- [ ] Architecture test passes: `finance.internal` hidden, no identity imports in finance code beyond `identity.api`.
- [ ] `users` table, `User` entity, `UserRepository` and `UserProjectionListener` are gone.
- [ ] Fresh database migrates cleanly (`MigrationTest` green) with all finance tables prefixed `finance_`.
- [ ] Endpoints exist only under `/api/finance/**`; the frontend uses them and an E2E smoke run passes.
- [ ] Visibility integration tests: admin sees all, adult sees shared + own, child sees own only.
- [ ] IDOR test: an adult gets 403 (or 404) on another adult's personal account, on read *and* write.
- All five test layers green for the module: architecture, unit, integration (Testcontainers), API contract, E2E.

## Task breakdown

1. **Module skeleton**: move finance packages into `api`/`internal`, keep the architecture test green.
2. **Data model**: delete User stack, add `owner_member_id`/`shared`, update entities and DTOs.
3. **Migration rewrite**: finance baseline changeset to the new schema, volume reset, `MigrationTest` green.
4. **AccountAccess**: api interface + internal implementation over `AccessControl` + role rules, unit tests.
5. **Enforcement**: every account-scoped service method goes through `AccountAccess`; IDOR tests.
6. **Paths**: move controllers to `/api/finance/**`; contract tests updated.
7. **Frontend**: update `ApiService` paths, remove stale auth models, E2E smoke.
8. **Cleanup**: `docs/API.md`, old DTOs, `AGENTS.md` repo map if needed.
9. **Check**: full `check` green (backend, frontend, E2E).

## Open questions

| Question | Owner | Answer |
|---|---|---|
| Do categories/rules stay household-global or become per-member? | you | household-global |
| Should a child's own account be creatable only by an admin? | you | yes - only admin creates accounts and categories |
