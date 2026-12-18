# Specs

One file per non-trivial change, numbered in order: `NNN-<slug>.md`
(e.g. `001-budget-alerts.md`). Start from `../templates/spec.md`.

Lifecycle in the file header: `draft` -> `review` -> `approved` ->
`implemented`. The spec is the task source for agents - workers implement
"task 3 of spec 012", reviewers review against it.

Rules:

- Non-goals are mandatory.
- Acceptance criteria are testable statements.
- If implementation diverges, the spec is updated in the same PR.
- Trivial changes (typo, docs, one-liner) do not need a spec.
