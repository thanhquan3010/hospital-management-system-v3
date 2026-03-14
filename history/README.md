# History Folder Guide

`history/` is the canonical place for feature-specific and workstream-specific context.

## What Belongs Here

- customer requirements
- remediation plans
- execution plans
- implementation records
- review findings tied to a feature or workstream
- handoff notes for future sessions

## Current Streams

- `patient-flow-remediation/`
- `patient-profile-runtime-remediation/`
- `user-feedback-fixes-and-email/`
- `phase-01-11-rollout/`
- `phase-12-16-operational-modules/`
- `modular-improvement-wave-1/`
- `adversarial-remediation/`

## Recommended Shape For A New Requirement

Create a new folder:

- `history/<feature-slug>/requirement.md`
- `history/<feature-slug>/clarifications.md`
- `history/<feature-slug>/execution-plan.md`
- `history/<feature-slug>/acceptance-checklist.md`
- `history/<feature-slug>/handoff.md`

## Working Rule

- If the file explains one specific delivery stream, keep it in `history/`.
- If the file teaches the product, system, or architecture for many future tasks, move the distilled version into `docs/`.
