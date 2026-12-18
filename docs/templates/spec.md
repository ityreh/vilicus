# NNN - <title>

| | |
|---|---|
| Status | draft / review / approved / implemented |
| Author | |
| Date | YYYY-MM-DD |
| Related | ADR NNNN, issue #, spec NNN |

## Problem

What hurts, for whom, and the evidence (bug report, metric, incident). One
paragraph.

## Goals

- ...

## Non-goals

- ... (mandatory - what this change deliberately does not do)

## Constraints

Compatibility, compliance, performance budgets, deadlines, people.

## Proposed design

Behavior first, structure second.

- **Contracts**: API endpoints/events/DB with names, shapes, status codes,
  error cases.
- **Data model**: new/changed entities, migration and rollback.
- **Flow**: the main and alternate paths (bullets or a small diagram).
- **Observability**: logs, metrics, traces added or changed.

## Security

For changes touching auth, input, money, secrets, uploads or PII: threat model
summary (assets, entry points, mitigations) - see `threat-model.md`.

## Acceptance criteria

Testable statements, each one verifiable by a command or test:

- [ ] ...
- [ ] Existing behavior X unchanged (covered by ...)

## Task breakdown

Each task: independently implementable and verifiable by one agent in one
worktree.

1. ...
2. ...

## Open questions

| Question | Owner | Answer |
|---|---|---|
| | | |
