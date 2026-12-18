# Modules own their data

One PostgreSQL database and one schema serve the whole platform, but every
table belongs to exactly one module, prefixed with that module's name
(`identity_member`, `finance_account`). A module never reads or writes another
module's tables - no cross-module JOINs, and cross-module references are by ID
only through the owning module's interface. Migrations are a single Liquibase
changelog stream (ADR 0006); each changeset lives in the owning module's
directory.

## Considered Options

- Schema per module: a hard boundary in the database, but more migration
  configuration and connection plumbing for little household-scale benefit.
- Database per module: maximum isolation, painful for shared identity and for
  a Raspberry Pi.
