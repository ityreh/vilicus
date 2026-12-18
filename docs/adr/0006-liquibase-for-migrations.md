# Liquibase for database migrations

Vilicus uses Liquibase for schema migrations. The repository was originally
Liquibase-based - `V1` is Liquibase-formatted SQL, the docs list Liquibase, and
`MigrationTest` is disabled with "Convert Flyway to Liquibase" - so this
restores the intended tool rather than adding a new one. Changelogs live under
`src/main/resources/db/changelog/` with one directory per module and a single
master changelog including them in order; changesets are formatted SQL so
review diffs stay readable.

## Consequences

- `flyway-core` and `flyway-database-postgresql` leave the pom; `liquibase-core` enters.
- Liquibase's `databasechangelog` tables join the schema; they are infrastructure, not module-owned data.
- Changesets are ordered globally even though they are split by module directory.
