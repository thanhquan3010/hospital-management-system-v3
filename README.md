# Project Setup

This repository intentionally contains multiple agent integrations.

## Skill Roots

- `.agents/skills/` is the primary project-local skill directory used by Codex and AGENTS-based sessions. Install new shared skills here.
- `.agent/skills/` is a pinned subset for the local `.agent` workflow layer. The overlapping skills are byte-identical to the copies in `.agents/skills/`.
- `skills-lock.json` tracks only the `.agent/skills/` subset. It is not a manifest for `.agents/skills/`.

## BMAD and OpenCode Files

- `.agent/workflows/` contains BMAD workflow entrypoints.
- `.opencode/agents/` and `.opencode/commands/` mirror BMAD entrypoints for OpenCode.

## Current Status

- No content conflicts were found between duplicated skills in `.agent/skills/` and `.agents/skills/`.
- OpenAI curated skills are installed under `.agents/skills/`.
