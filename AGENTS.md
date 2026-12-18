# AGENTS.md - vilicus

Self-hosted household platform. Finance is the first module; calendar, lists,
movies, house tasks and fitness follow. One household per instance, web UI only.
Stack: Spring Boot 4.1 (Java 25), Angular 18, PostgreSQL 18. Backend serves
`/api` on :8080, frontend on :4200.

## Repo map

| Path | What |
|---|---|
| `src/main/java/de/ityreh/vilicus` | backend, one package per module |
| `src/main/java/de/ityreh/vilicus/identity` | household, members, roles, invites, session auth |
| `src/main/java/de/ityreh/vilicus/finance` | accounts, transactions, import, budgets, bills, goals, debts |
| `src/test/java` | backend tests |
| `frontend/src/app` | Angular shell, shared kit, one folder per module |
| `docs/product` | vision and capability map - the source for specs |
| `docs/specs` | specs, the task source for agents |
| `docs/adr` | architecture decisions |
| `docs/templates` | spec/ADR/threat-model/definition-of-done templates |
| `deploy/` | Kubernetes manifests for the Pi cluster |
| `CONTEXT.md` | ubiquitous language - use these terms, not synonyms |

## Commands

Dev servers: backend `:8080` (`mvn spring-boot:run`), frontend `:4200`
(`npm start`, proxies `/api` to the backend via `proxy.conf.json`).

Backend (needs Docker for the DB; `docker-compose up -d` first):

- `mvn test` - full backend suite
- `mvn test -Dtest=AccountControllerTest` - one test
- `mvn clean package -DskipTests` - build

Frontend:

- `cd frontend && npm start` - dev server with API proxy
- `cd frontend && npm test -- --watch=false --browsers=ChromeHeadless` - unit tests
- `cd frontend && npm run build` - production build
- `cd frontend && npm run e2e` - Playwright E2E (backend + Postgres must be running)

`check` = backend suite + frontend tests + frontend build + E2E. Paste the
result in the PR; do not claim done without it.

## Architecture rules

- Modules are Spring Modulith modules: a small `api` package (interfaces, DTOs,
  events) and an `internal` package (everything else). A module never imports
  another module's internals - architecture tests enforce it.
- Modules read each other through `api`; reactions go through domain events.
- Tables are owned by exactly one module and prefixed (`identity_`,
  `finance_`). No cross-module JOINs; references are IDs resolved through the
  owning module's interface.
- Migrations: Liquibase changelogs under `src/main/resources/db/changelog/`,
  one directory per module, included from the master changelog (ADR 0006).
- Base package is `de.ityreh.vilicus`; modules live below it. Do not reintroduce a
  layer-first layout (`controller/`, `service/` at the root).
- API: REST under `/api/<module>/...`; errors are RFC 9457 problem+json.
- Frontend: shell + lazy-loaded module routes + shared UI kit. A module's UI
  does not import another module's internals.

## Security rules

- Session cookie auth (httpOnly, SameSite) with a CSRF token on state-changing
  requests. Never JWT in localStorage.
- Access control: identity owns roles and module toggles; each module owns its
  resource permissions. Services enforce explicitly (`access.require(...)`) -
  never rely on the UI hiding something.
- Queries over household data are member-scoped by construction; no unscoped
  `findById` on household-owned rows.
- Never commit secrets; credentials come from the environment.
- File uploads keep size and format limits (CAMT: XML only).
- Do not weaken security config, CORS or CSRF without an ADR.
- New dependencies: justify them in the PR.

## Testing

Every module must ship with: architecture tests (module boundaries), unit
tests, integration tests (Testcontainers Postgres), API contract tests, and
E2E (Playwright) coverage of its critical paths.

## Workflow: spec before code

Non-trivial changes (behavior, API, data model, dependencies) start as a spec:

1. Write `docs/specs/NNN-<slug>.md` from `docs/templates/spec.md` (next number),
   tracing back to a line in `docs/product/CAPABILITIES.md`.
2. Break it into tasks; each task is one worktree-sized unit.
3. Implement task by task, tests alongside the code.
4. Review with fresh eyes (`code-review`, plus `security-review`/`arch-review`
   when applicable), verify, then merge.

If reality diverges from the spec, update the spec in the same PR.
Architectural decisions that outlive the feature go to `docs/adr/`.
Trivial changes (typo, docs, one-liner) skip the spec.

## Commits and PRs

Conventional commits (`feat:`, `fix:`, `docs:` ...) - enforced by commitlint.
Work on a branch, open a PR, never push to `main` directly.

## Definition of done

`docs/templates/definition-of-done.md` - copy it into the PR description.
