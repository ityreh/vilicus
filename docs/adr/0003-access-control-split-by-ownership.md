# Access control is split by ownership

Identity owns the member, role and per-module toggles; each module owns
permissions on its own resources (finance owns account permissions). Services
enforce access explicitly - `access.require(module, action)` for coarse checks
plus the owning module's check for resources - while controllers stay thin and
carry no authorization logic. Queries over household data are member-scoped by
construction, so a forgotten check cannot leak another member's rows.

## Consequences

- No central generic ACL: each module's permission model fits its resources.
- Every new module must provide its resource checks and scoped queries - the
  architecture test should require it.
