# Vilicus - REST API reference

## Base URL

```
http://localhost:8080/api
```

Every module owns a path prefix: identity under `/auth`, `/setup`, `/invites`,
`/members`; finance under `/finance`. The controllers in
`src/main/java/de/ityreh/vilicus/*/internal/web` are the authoritative list.

## Authentication

Cookie-session based (ADR 0004). `POST /auth/login` returns a `SESSION`
cookie (httpOnly, SameSite=Lax) that the browser sends automatically.

State-changing requests need a CSRF token: the server sets an `XSRF-TOKEN`
cookie on every response; send its value back in the `X-XSRF-TOKEN` header.
The Angular frontend does this automatically via `HttpClient`.

Public endpoints:

- `GET /setup/status`, `POST /setup` (only while no household exists)
- `POST /auth/login`
- `GET /invites/{token}`, `POST /invites/{token}/accept`
- `POST /auth/password-reset/{token}`

Everything else requires a session.

## Errors

RFC 9457 `application/problem+json`:

```json
{
  "type": "about:blank",
  "title": "Validation failed",
  "status": 400,
  "detail": "Request validation failed",
  "instance": "/finance/accounts",
  "code": "VALIDATION_FAILED",
  "errors": { "iban": "IBAN format is invalid ..." }
}
```

Stable `code` values: `VALIDATION_FAILED`, `INVALID_REQUEST`, `MISSING_INPUT`,
`MALFORMED_BODY`, `AUTH_INVALID_CREDENTIALS`, `AUTH_ACCOUNT_LOCKED`,
`AUTH_REQUIRED`, `ACCESS_DENIED`, `RESOURCE_NOT_FOUND`, `INTERNAL_ERROR`,
`SETUP_ALREADY_COMPLETED`, `INVITE_INVALID`, `RESET_TOKEN_INVALID`,
`CAMT_PARSE_FAILED`.

## Identity endpoints

| Method | Path | Access | Purpose |
|---|---|---|---|
| GET | `/setup/status` | public | `{needsSetup}` |
| POST | `/setup` | public once | create household + admin, logs in |
| POST | `/auth/login` | public | `{email, password}` - session cookie |
| POST | `/auth/logout` | member | invalidate session |
| GET | `/auth/me` | member | current member |
| POST | `/auth/password-reset/{token}` | public | `{password}` |
| POST | `/invites` | admin | `{email, role}` → `{token, expiresAt}` |
| GET | `/invites/{token}` | public | invite info |
| POST | `/invites/{token}/accept` | public | `{displayName, password}`, logs in |
| GET | `/members` | admin | list members |
| PATCH | `/members/{id}` | admin | role, enabled, module toggles |
| POST | `/members/{id}/reset-password` | admin | → `{token, expiresAt}` |

Roles: `ADMIN`, `ADULT`, `CHILD` with per-module toggles
(`identity_module_permission`). Invite and reset tokens are one-time and expire
(7 days / 24 hours).

## Finance endpoints

Finance data is account-owned. Visibility: admins see every account, adults
see shared accounts plus their own, children only their own. Account
creation/editing is admin-only.

| Method | Path | Purpose |
|---|---|---|
| GET | `/finance/accounts` | visible accounts |
| POST | `/finance/accounts` | create (admin) - owner, shared flag |
| GET | `/finance/accounts/{id}` | account detail |
| PUT | `/finance/accounts/{id}` | update name/type/currency/shared |
| DELETE | `/finance/accounts/{id}` | archive |
| GET | `/finance/transactions?accountId&page&size&sortBy` | paginated |
| GET | `/finance/transactions/filter?accountId&dateFrom&dateTo` | by date range |
| GET | `/finance/transactions/by-category/{categoryId}?accountId` | by category |
| GET | `/finance/transactions/{id}?accountId` | one transaction |
| GET | `/finance/transactions/stats?accountId` | status counts |
| PUT | `/finance/transactions/{id}/category?accountId` | categorize |
| POST | `/finance/transactions/recategorize` | bulk categorize |
| POST | `/finance/accounts/{accountId}/import/preview` | multipart CAMT.052 XML |
| POST | `/finance/accounts/{accountId}/import/confirm` | `{importId}` |
| GET | `/finance/categories` | household-global categories |
| GET | `/finance/budgets?month=YYYY-MM` | budget status (limit, spent, remaining) |
| PUT | `/finance/budgets/{categoryId}?month` | set limit (admin) |
| DELETE | `/finance/budgets/{categoryId}?month` | remove limit (admin) |
| GET | `/finance/bills` | tracked bills with derived state |
| GET | `/finance/bills/candidates` | detected recurring series (admin) |
| POST | `/finance/bills` | track a bill (admin) |
| DELETE | `/finance/bills/{id}` | archive a bill (admin) |
| GET | `/finance/overview?month=YYYY-MM` | budget totals + bills due soon |
| GET | `/finance/goals` | household goals with derived progress |
| POST | `/finance/goals` | create a goal (admin) |
| PUT | `/finance/goals/{id}` | update a goal (admin) |
| DELETE | `/finance/goals/{id}` | archive a goal (admin) |
| GET | `/finance/debts` | debts with remaining, months left, payoff date |
| POST | `/finance/debts` | create a debt (admin) |
| PUT | `/finance/debts/{id}` | update a debt (admin) |
| DELETE | `/finance/debts/{id}` | archive a debt (admin) |
| GET | `/finance/net-worth` | `{assets, liabilities, netWorth}` |

CAMT import accepts XML only, max 25 MB. Categories are household-global.

## Example session

```bash
# prime the CSRF cookie, then log in
curl -c jar -s http://localhost:8080/api/setup/status
curl -b jar -c jar -s -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -H "X-XSRF-TOKEN: $(awk '$6=="XSRF-TOKEN"{print $7}' jar)" \
  -d '{"email":"admin@example.org","password":"Secret123!"}'

# use the session
curl -b jar http://localhost:8080/api/finance/accounts
```
