# Project Knowledge Map

This file defines the canonical documentation layout for HMS v3 after normalizing the older BMAD-generated output.

## How To Read This Repo

- `docs/` contains durable product and system knowledge that should remain useful across many sessions.
- `history/` contains feature, remediation, rollout, and workstream records that are specific to a delivery stream.
- `_bmad-output/` is retained as the original generated archive, but it is no longer the primary source of truth.

## Durable Knowledge In `docs/`

### Product strategy and ideation

- `docs/product/ideation/`
  - brainstorming session summary
  - top idea shortlist
  - reusable ideation techniques
- `docs/product/roadmaps/`
  - consolidated roadmap
  - modular improvement roadmap
  - phase 12-16 implementation plan
  - recommended immediate next action

### System knowledge already present

- `docs/module-status-audit.md`
- `docs/integration-events.md`
- `docs/i18n-coverage-audit.md`

Use `docs/` when the knowledge should guide future design and implementation beyond a single feature.

## Delivery History In `history/`

- `history/patient-flow-remediation/`
  - plan
  - execution plan
  - implementation record
  - adversarial review
- `history/patient-profile-runtime-remediation/`
  - implementation record
- `history/user-feedback-fixes-and-email/`
  - implementation record
- `history/phase-01-11-rollout/`
  - phase completion records
  - implementation summary
- `history/phase-12-16-operational-modules/`
  - operational module delivery records
- `history/modular-improvement-wave-1/`
  - wave implementation record
- `history/adversarial-remediation/`
  - review findings
  - repository remediation review
  - remediation workstreams

Use `history/` when the document is tied to a specific requirement, bug, rollout, remediation stream, or delivery wave.

## Rules For New AI-Generated Docs

- New customer requirements should start in `history/<feature-slug>/`.
- Keep feature-local files small and explicit:
  - `requirement.md`
  - `clarifications.md`
  - `execution-plan.md`
  - `acceptance-checklist.md`
  - `handoff.md`
- Only promote information into `docs/` when it becomes durable product or system knowledge.
- Do not add new primary planning or implementation files under `_bmad-output/`.

## Legacy Archive

The original BMAD export tree remains under `_bmad-output/` for provenance and traceability. When there is any conflict:

1. `docs/` wins for durable knowledge.
2. `history/` wins for feature-specific truth.
3. `_bmad-output/` is historical context only.
