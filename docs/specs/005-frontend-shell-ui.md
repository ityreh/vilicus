# 005 - Frontend shell & UI system

| | |
|---|---|
| Status | review |
| Author | main + SubQ Savant |
| Date | 2026-12-19 |
| Related | `docs/product/CAPABILITIES.md`, specs 001-004, ADR 0001/0005 |

## Problem

The frontend grew page by page: every page carries its own ad-hoc styles,
several pages render hardcoded mock data instead of the API, the navbar shows
placeholder people, only the auth pages are translated, the Analytics page
charts data no backend provides, and the layout breaks on a phone. There is no
design system and no consistent shell - "everything" about it needs a pass.

## Goals

- One dark design system: tokens and a small shared UI kit, used by every page.
- A real shell: responsive layout, member-aware navigation, language switcher.
- Module-shaped frontend: `shell/`, `shared/ui/`, `modules/finance/`,
  `modules/identity/` with lazy routes.
- Every finance page on real endpoints (no mock data left), Analytics removed
  until its backend exists.
- Complete German/English i18n.
- Permission-aware navigation: what a member may not open is not shown.

## Non-goals

- New backend features (analytics, per-module dashboards, exports).
- Light theme - dark only (systematic version of the current Nocturne look).
- Other household modules (calendar, lists, ...) beyond nav placeholders.
- Charting library: dashboard stays card/table based.

## Constraints

- Working flows must keep working: setup, login, invite, logout, budgets,
  bills, planning, members.
- E2E selectors are part of the contract - update the specs deliberately when
  labels change, never silently.
- No per-page style blocks beyond layout-specific rules; visuals come from the
  kit.

## Proposed design

### Design tokens (`src/styles.css`)

```
--bg: #161826;        --surface: #1e2130;   --surface-2: #242838;
--border: #2a2e40;    --text: #cdd6f4;       --text-muted: #8b90a8;
--accent: #9184d9;    --success: #a6e3a1;    --warning: #f9e2af;   --danger: #f38ba8;
--radius: 10px;       --gap: 1rem;
font: system stack, 15px base
```

Utility classes: `.card`, `.btn` (+ `.btn-ghost`, `.btn-danger`), `.table`,
`.badge` (+ variants), `.field` (label + input), `.progress`, `.empty`,
`.page` (max-width container), `.row`, `.stack`.

### Shared UI kit (`shared/ui/`)

Standalone components wrapping the recurring patterns:

- `PageHeaderComponent` - title, subtitle, actions slot
- `CardComponent` - surface container
- `EmptyStateComponent` - icon-less message + optional action
- `BadgeComponent` - tone input (success/warning/danger/neutral)
- `ProgressBarComponent` - value/max with over-budget tone
- `MoneyPipe` - one number format for the whole app

i18n lives in `shared/i18n` (moved from `services`), dictionaries grow to cover
every page.

### Shell (`shell/`)

- `ShellComponent` = navbar + sidebar + `router-outlet`, one `.page` wrapper.
- Navbar: household name, current member (name, role badge), language select,
  logout. No fake account selector.
- Sidebar: grouped items (Finance: Dashboard, Accounts, Transactions, Import,
  Budgets, Bills, Planning; Administration: Members, Settings). Items are
  filtered by role/module: children see only Dashboard/Accounts/Transactions;
  Members only for admins. Collapses into a drawer below 880px with a backdrop.
- Guards as today (`authGuard`, `adminGuard`), plus a `childSafe` check where a
  route is planning-only.

### Module structure

```
frontend/src/app
├── shell/            layout, navbar, sidebar, guards
├── shared/           i18n service + dictionary, ui kit, money pipe
├── modules/
│   ├── finance/      pages: dashboard, accounts, transactions, import,
│   │                 budgets, bills, planning; finance services/models
│   └── identity/     pages: login, setup, invite, reset, members; auth service
└── app.routes.ts     lazy loadChildren per module
```

`services/api.service.ts` is split per module (`finance-api.service.ts`,
`identity-api.service.ts`) so a module only depends on its own client.

### Page content (all real data)

| Page | Content |
|---|---|
| Dashboard | overview endpoint (budget totals, bills due in 30 days, overdue count), account cards with balances, empty state when no accounts |
| Accounts | list with owner/shared/type/balance; admin create form (owner select, shared flag); archive |
| Transactions | account selector, paginated list with filters, categorize action |
| Import | account select + CAMT upload, preview summary, confirm with `importId` |
| Budgets | as built, styled with the kit |
| Bills | tracked bills with derived state, admin candidates section |
| Planning | net worth cards, goals, debts, admin forms |
| Members | invite form, member list, reset links |
| Settings | profile (from `/auth/me`), language, admin shortcut to Members - no fake export/category sections |

### Analytics

The Analytics page, its service and its nav entry are deleted. It returns
with a spec once the backend has analytics endpoints.

## Acceptance criteria

- [ ] Every page uses the shared kit; no page-level style blocks beyond layout
      rules, no hardcoded colors outside `styles.css`.
- [ ] No mock data remains in any page component; every table comes from an API
      call.
- [ ] Every visible string goes through i18n and exists in both `en` and `de`.
- [ ] Sidebar shows Members only to admins and hides planning pages for
      children; a child navigating to `/planning` is redirected or denied.
- [ ] Layout works at 375px (drawer nav) and 1440px (fixed sidebar).
- [ ] Analytics route, page and service are gone.
- [ ] Unit tests (kit, i18n, guards) and all updated page specs pass.
- [ ] E2E covers: setup/login, invite accept, logout, budget limit, planning
      debt, and one dashboard render with real API data.
- [ ] Full `check` green (backend untouched but included, frontend tests,
      build, E2E).

## Task breakdown

1. **Tokens + global styles**: design tokens, utility classes, base typography.
2. **UI kit + i18n**: PageHeader, Card, EmptyState, Badge, ProgressBar, MoneyPipe; move i18n to shared and grow the dictionaries; unit tests.
3. **Shell**: layout/navbar/sidebar rewrite with permission filtering and responsive drawer; guards; specs updated.
4. **Module restructure**: move pages/services into `modules/finance|identity`, lazy routes, split api services, delete Analytics.
5. **Dashboard**: real overview + account cards + empty states.
6. **Accounts + Import**: real API forms and import flow with `importId`.
7. **Transactions**: account selector, filters, pagination, categorize.
8. **Restyle the rest**: budgets, bills, planning, members, settings, auth pages.
9. **Tests + check**: update every spec, extend E2E, run the full check.

## Open questions

| Question | Owner | Answer |
|---|---|---|
| Should the sidebar reserve entries for future modules (calendar, lists) as disabled placeholders? | you | yes |
| Settings: keep anything beyond profile/language/members shortcut? | you | no - minimal settings |

## Implementation notes (2026-12-19)

Done: tokens and global styles, UI kit (page header, badge, progress, money
pipe), shell (permission-aware sidebar with module placeholders, responsive
drawer), module layout with path aliases and lazy routes, Dashboard on real
overview/net-worth/accounts data, Accounts, Import (with `importId`),
Transactions, Settings, auth pages on the kit, Analytics removed, i18n audit
(no missing keys), unit specs for i18n/money/sidebar/guard, E2E updated.

Remaining polish: Budgets, Bills, Planning and Members still carry their own
small style blocks instead of the global kit classes - templates are
consistent but not fully tokenized.
