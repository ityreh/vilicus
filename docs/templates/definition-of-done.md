# Definition of done

Copy the list into the PR description (or check it in the spec).

## Spec

- [ ] Spec exists (or the change is trivial: typo/docs/one-liner)
- [ ] All tasks in the spec are complete
- [ ] Spec updated where behavior diverged from the plan
- [ ] ADR written if the change makes an architectural decision

## Code

- [ ] `check` command passes locally (lint, typecheck, tests, build) - paste the result
- [ ] New behavior covered by tests; bug fix has a regression test
- [ ] No dead code, commented-out code or debug output left behind
- [ ] Public interface changes documented

## Contracts & data

- [ ] API/event/DB changes versioned; consumers updated
- [ ] Migration is reversible or has a rollback plan

## Security

- [ ] Security review done if auth/input/money/secrets/uploads/PII are touched
- [ ] No secrets committed; new dependencies audited and justified
- [ ] No critical/high findings open

## Review

- [ ] Reviewed by someone other than the implementer (human or fresh agent)
- [ ] CI is green on the final commit
