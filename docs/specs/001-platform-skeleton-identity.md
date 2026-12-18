# 001 - Platform skeleton & identity

| | |
|---|---|
| Status | implemented |
| Author | main + SubQ Savant |
| Date | 2026-12-18 |
| Related | ADR 0001-0006, `docs/product/CAPABILITIES.md` (Platform / Identity & access), `CONTEXT.md` |

## Problem

Vilicus is today a finance-only Spring Boot app: layer-first packages, JWT in
localStorage, a broken migration baseline, and no household or member model.
It cannot grow into a modular household platform until the module skeleton and
the identity module exist - every other module depends on knowing who the
member is and what they may access.

## Goals

- Module-first backend skeleton (Spring Modulith) under `de.ityreh.vilicus` with the
  `identity` module complete (`api` + `internal`) and the finance code living
  under `de.ityreh.vilicus.finance` (its module shape lands in spec 002).
- Household, member, role, per-module toggle and invite model.
- Session-cookie authentication with CSRF, first-run setup, invite flow,
  login/logout.
- An `AccessControl` interface other modules use to check module access.
- Architecture tests that fail the build on module-boundary violations.
- Minimal auth UI: setup, login, invite acceptance, logout, and an invite
  form for the admin (see "Scope note").

## Non-goals

- Finance features, budgets, bills, goals, debts (specs 002-004).
- Full frontend shell and member-administration UI (spec 005).
- Sending invitation or password-reset emails - admin shares links manually.
- Multi-household tenancy: one instance serves one household.
- Advanced audit reporting or a platform-wide event log: audit is thin
  (identity mutations only).
- Kubernetes deployment.

## Constraints

- Stack stays: Spring Boot 4.1, Java 25, Maven, Angular 18, PostgreSQL 18.
- Migrations use Liquibase (ADR 0006).
- The app must be runnable after every task.
- Existing finance behavior must not regress while it is being moved.

## Proposed design

### Module layout

```
de.ityreh.vilicus
├── VilicusApplication             (root, scans both modules)
├── shared                         (problem+json error handling, small common types)
├── identity
│   ├── api                        MemberId, ModuleKey, ModuleAction, AccessControl,
│   │                              DTOs, domain events (MemberInvited, MemberActivated)
│   └── internal                   domain, repositories, services, web, security
└── finance                        existing code, unchanged in this spec
```

- `identity.api.AccessControl`:

  ```java
  public interface AccessControl {
      MemberId currentMember();
      boolean canAccessModule(ModuleKey module);
      void requireModule(ModuleKey module);   // throws AccessDeniedException
  }
  ```

  Resource-level permissions stay with each module (ADR 0003); finance adds
  `AccountAccess` in spec 002.

- `ModuleKey` is an enum owned by identity (`FINANCE` in v1; new keys are added
  when a module exists, not ahead of time).

### Data model

All tables owned by identity, prefixed `identity_`:

| Table | Content |
|---|---|
| `identity_household` | id, name, created_at - exactly one row |
| `identity_member` | id, household_id, email (unique), password_hash, display_name, role, enabled, failed_login_attempts, locked_until, created_at, updated_at |
| `identity_module_permission` | member_id, module_key, enabled - explicit override per member |
| `identity_invite` | id, household_id, email, role, token_hash, expires_at, accepted_at, created_by, created_at |
| `identity_audit_log` | id, actor_member_id (null for setup), action, target_type, target_id, detail, created_at |

- Role presets: `ADMIN` = all modules; `ADULT` = all modules; `CHILD` =
  `FINANCE` only (per-account visibility is enforced by finance: a child sees
  only accounts they own).
- Session storage: Spring Session JDBC with custom table names
  `identity_session` / `identity_session_attributes` (configured, not default
  names).

### Migration baseline

The current V1-V4 stream cannot run on a fresh database (V1 is
Liquibase-formatted SQL that already creates `accounts`, V3 creates it again),
and Flyway was the wrong tool for this repo (ADR 0006). Move to Liquibase with
one master changelog and per-module directories:

```
src/main/resources/db/changelog/
├── db.changelog-master.yaml      includes everything, in order
├── finance/
│   ├── 001-baseline.sql         users, categories, category_rules, accounts, transactions
│   └── 002-seed-categories.sql
└── identity/
    ├── 001-identity.sql
    ├── 002-identity-session.sql
    └── 003-identity-audit.sql
```

- Formatted SQL changesets (`--liquibase formatted sql`,
  `--changeset <module>:<id> author:<name>`), one directory per module.
- `pom.xml`: drop `flyway-core`/`flyway-database-postgresql`, add
  `liquibase-core`; in `application.yml` the `spring.flyway.*` block is
  replaced by `spring.liquibase.change-log`.
- Re-enable `MigrationTest` against Liquibase on a Testcontainers Postgres.
- The local docker volume is disposable: drop it once
  (`docker compose down -v && docker compose up -d`) instead of baselining an
  old schema. No deployments exist yet.

### API

| Method | Path | Access |
|---|---|---|
| GET | `/api/setup/status` | public - `{needsSetup}` |
| POST | `/api/setup` | public, only while no household exists (atomic guard) |
| POST | `/api/auth/login` | public |
| POST | `/api/auth/logout` | member |
| GET | `/api/auth/me` | member |
| GET | `/api/invites/{token}` | public - invite info |
| POST | `/api/invites/{token}/accept` | public - sets display name + password, creates member |
| POST | `/api/members/invites` | admin |
| GET | `/api/members` | admin |
| PATCH | `/api/members/{id}` | admin - role, enabled, module toggles |
| POST | `/api/members/{id}/reset-password` | admin - returns a one-time reset link |

Error bodies are RFC 9457 `application/problem+json` from `shared`, each with a
stable `code` field (e.g. `AUTH_INVALID_CREDENTIALS`) that the frontend maps to
a localized message.

### Auth mechanics

- Spring Security with form-less JSON login; session cookie `httpOnly`,
  `SameSite=Lax`, `Secure` outside dev; CSRF via `CookieCsrfTokenRepository`
  (Angular's `HttpClient` reads `XSRF-TOKEN` and sends `X-XSRF-TOKEN`).
- Session timeout: 12h idle.
- Password rules: min 8 chars (matches current app); hashing stays BCrypt.
- Brute force: per-member failed-attempt counter in the database; after 5
  failures the member is locked for 15 minutes (`locked_until`), reset on
  success. Wrong credentials answer 401, a locked login answers 423. No
  external dependency.
- Password reset: admin-only. The admin triggers a reset and hands the
  one-time link to the member out of band (same token mechanics as invites);
  the member sets a new password. No email.
- Invite tokens: 256-bit random, stored only as SHA-256 hash, one-time,
  7-day expiry.
- CORS: credentials allowed, origins configurable
  (dev `http://localhost:4200`; prod the nginx origin).

### Frontend (minimal)

- `core/auth` service on `/api/auth/*` with `withCredentials`.
- Pages: `/setup`, `/login`, `/invite/:token`; route guard redirecting to
  `/login` when `me` fails, and to `/setup` while setup is pending.
- Nav shows the member and logout.
- i18n: German and English at runtime (ngx-translate or equivalent). The
  backend's problem+json `code` is mapped to localized messages; the language
  switcher defaults to the browser language and persists in localStorage.
- **Scope note:** a small invite form on a minimal members page is included -
  without it the invite flow cannot be exercised end-to-end. Role and toggle
  editing stays in spec 005.

## Security

Threat model summary (full template: `docs/templates/threat-model.md`):

| Asset | Entry point | Threat | Mitigation |
|---|---|---|---|
| Household data | login | brute force | 5 failures → 15 min lockout, BCrypt cost, 423 while locked |
| Session | cookie | CSRF | Spring Security CSRF token, SameSite=Lax |
| Session | cookie | XSS stealing token | httpOnly cookie, no tokens in JS |
| Admin power | setup | takeover by re-running setup | atomic "only if empty" guard + unique household row |
| Admin power | member API | privilege escalation | admin check on every endpoint, tests for 403 |
| Admin power | member API | silent changes | thin audit log records actor, action and target |
| Invites | invite link | stolen/forwarded link | hashed at rest, one-time, 7-day expiry, email+role locked at creation |
| Passwords | register/accept | weak storage | BCrypt, min length validation |

## Acceptance criteria

- [ ] `mvn test` fails when finance imports `identity.internal` (architecture test proves it).
- [ ] Liquibase applies the full changelog on a fresh database; `MigrationTest` is green (no longer `@Disabled`).
- [ ] On a fresh database, `/setup` creates household + admin; a second setup attempt returns 409.
- [ ] Login sets an httpOnly session cookie; a state-changing request without CSRF token is rejected; logout invalidates the session.
- [ ] After five failed logins the next attempt returns 423 and stays locked for 15 minutes; a successful login resets the counter.
- [ ] No JWT code remains on the authentication path.
- [ ] Admin creates an invite; the member accepts it; the invite cannot be reused or accepted after expiry.
- [ ] An admin-generated reset link sets a new password exactly once.
- [ ] Identity mutations (setup, invite created/accepted, member change, password reset) leave audit rows with actor, action and target.
- [ ] A member without the finance module toggle gets 403 from `requireModule(FINANCE)`; the child preset starts with finance enabled.
- [ ] Every member endpoint returns 403 for non-admins and 401 unauthenticated.
- [ ] Frontend: setup → login → invite accept → logout works against the dev proxy; guarded routes redirect correctly; auth pages render in German and English.
- [ ] Tests exist in all five layers: architecture, unit, integration (Testcontainers), API contract, E2E (Playwright: setup, login, invite).

## Task breakdown

1. **Skeleton**: move `VilicusApplication` to `de.ityreh.vilicus`, add Spring Modulith, create `identity`/`shared` package structure, architecture test, problem+json error handling (with stable `code`) in `shared`.
2. **Liquibase conversion**: replace Flyway with Liquibase, write the master changelog plus the finance baseline and seed changesets, document the volume reset, re-enable `MigrationTest`.
3. **Identity domain**: entities, repositories, changesets for household/member/module permission/invite/audit.
4. **Setup flow**: status + create, atomic empty-guard, audit, tests.
5. **Session auth**: Spring Security config, session tables, login/logout/me, CSRF, CORS, lockout, tests.
6. **AccessControl**: role presets, module toggles, `requireModule`, tests.
7. **Invite flow**: create/info/accept, hashing, expiry, one-time, audit, tests.
8. **Member admin API**: list, patch role/enabled/toggles, reset-password link, 403 tests, audit.
9. **Frontend minimal**: auth service refactor, setup/login/invite pages, guard, nav logout, invite form, i18n (de/en).
10. **E2E + polish**: Playwright for the three flows, `check` green, AGENTS.md commands updated if needed.

## Decisions taken in review

| Question | Decision |
|---|---|
| Login rate limiting / lockout in v1? | Yes - 5 failures, 15 min lockout, DB-backed |
| Audit log of identity changes? | Thin audit log for identity mutations |
| Password reset without email? | Admin-only reset link |
| UI language German or English? | Both, runtime i18n |
