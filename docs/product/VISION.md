# Vilicus - product vision

Vilicus is a self-hosted platform for running a household. Finance is its
first module, not the product: the platform is a set of modules (finance,
calendar, lists, movies, house tasks, fitness) that share one identity, one
permission model and one data store, and each new module must be addable
without touching the others.

## Who it is for

One household, deployed once, used by everyone in it:

- **Admin** - manages members, modules and all data.
- **Adult** - full access to the household's modules, with per-account rights.
- **Child** - limited access, toggled per module; in finance only their own
  accounts are visible.

Members are invited by the admin. There is no open registration.

## Principles

1. **Household-first**: permissions are a core concept, not an afterthought -
   roles, per-module toggles and per-account access.
2. **Modular**: a module owns its capabilities, data and UI. Adding one must
   not change the others.
3. **Self-hosted**: runs in the household's own Kubernetes cluster; data never
   leaves home.
4. **Web-first**: one responsive web UI; no native apps or chat bots.
5. **Read the bank, don't retype it**: financial data enters through imports.
6. **Maintainable**: a household, not a company, has to keep this alive -
   boring, well-enforced architecture over clever code.

## v1

Finance modules: accounts and transactions, CAMT.052 import, categories,
budgets, bills, savings goals, debts and net worth.

## Roadmap

Calendar, lists (shopping/wishlist/todo), movies (ratings, watchlist), house
tasks with points, fitness with family challenges and a highscore.

## Non-goals

- Multi-household SaaS or multi-tenancy.
- Native mobile apps, chat bots.
- Bank API sync (file import only).
- Multi-currency.
