# Vilicus

A self-hosted platform for running one household - finance first, more modules
(calendar, lists, movies, tasks, fitness) later. This glossary is the
ubiquitous language; code, specs and ADRs use these terms.

## Language

**Household**:
The unit of deployment and trust - one vilicus instance serves exactly one household, and every member and every piece of data belongs to it.
_Avoid_: family, tenant, organization

**Member**:
A person with a login in the household, identified by email and carrying a role.
_Avoid_: user, account, person

**Role**:
A member's preset access level - `admin`, `adult` or `child` - refined by per-module toggles and per-resource permissions.
_Avoid_: group, type, permission

**Module**:
An independently addable part of the platform (finance, calendar, lists, ...) that owns its capabilities, data and UI, and talks to other modules only through its published interface and events.
_Avoid_: feature, plugin, service
