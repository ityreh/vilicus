# Capability map

Status: `v1` = first usable version, `road` = roadmap, `open` = undecided.
Captured from the product interview on 2026-12-18. This is the source for
specs: every feature spec should trace back to a line here.

## Platform

### Identity & access

- [v1] Admin invites members; no open registration.
- [v1] Roles: admin, adult, child - fixed presets with per-module toggles.
- [v1] Per-account permissions (an account is shared or personal).
- [v1] Child in finance: sees only their own accounts and goals.
- [open] Guest role.
- [open] Audit trail of who changed money data.

### Operations

- [v1] Runs as Docker images on a Kubernetes cluster (Raspberry Pi, local network).
- [open] Automatic DB backups - deliberately deferred, flagged as a risk.
- [road] Notifications beyond the in-app dashboard.

### Platform shape

- [v1] Web UI only (responsive).
- [v1] Modules are independently addable; identity and permissions are shared.
- [road] Cross-module gamification (points/highscore shared by tasks & fitness).

## Finance module

### Accounts

- [v1] Multiple account types: bank, cash, credit card, savings.
- [v1] Transfers between own accounts (not income/expense).
- [v1] IBAN per account; imports match on it.
- [v1] Per-account access.
- Out: multi-currency.

### Transactions

- [v1] Imported ledger only - no manual add/edit (categorize + annotate only).
- [v1] Tags and notes.
- [v1] Categories: built-in defaults + household-defined custom ones.
- [road] Auto-categorization rules.
- [road] AI category suggestions.
- Out: splits, attachments, reconciliation, manual entry.

### Import

- [v1] CAMT.052 XML upload with preview/confirm.
- [v1] Auto-assign to account by IBAN.
- [v1] Deduplication on re-import.

### Budgets

- [v1] Monthly limit per category; spent vs left.

### Bills

- [v1] Auto-detect recurring transactions from imports.
- [v1] Upcoming bills on the dashboard (in-app only).
- [road] Mark paid + link to transaction; email reminders; ICS feed.

### Goals & debts

- [v1] Savings goals with target and contributions.
- [v1] Debts with interest rate and remaining schedule.

### Net worth

- [v1] Household overview from accounts and debts.
- [road] Manual assets (house, car, pension).

### Documents & export

- [road] Receipts/documents attached to transactions.
- [road] Yearly tax export.

## Roadmap modules

- **Calendar** - shared and personal events.
- **Lists** - shopping list, wishlist, todo.
- **Movies** - watchlist, ratings, history.
- **House tasks** - chores with points and a family highscore.
- **Fitness** - workouts, challenges, family highscore.

## Open questions

- Tax export: format and what it must contain.
- Goal contributions: manual or from transactions?
- What does a child do with their own account beyond viewing?
- UI language (German/English) and localization.
- Backup strategy before real household data is entered.
