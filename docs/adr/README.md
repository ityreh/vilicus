# Architecture decision records

One file per decision that outlives the feature that prompted it:
`NNNN-<slug>.md`, numbered in order. Start from `../templates/adr.md`.

Write one when a change picks a dependency, defines a service/module boundary,
changes a protocol or data ownership, or deliberately crosses an architecture
rule. Never rewrite an accepted ADR: supersede it with a new one and set the
old one's status to `superseded by NNNN`.
