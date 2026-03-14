# Agent Capability Inventory

This inventory summarizes the agent-facing capabilities currently stored inside this repo.

## Status Legend

- `Yes`: usable now in this repo and environment with no obvious missing prerequisite.
- `Conditional`: present and callable, but needs auth, MCP, API keys, external service setup, or a matching task context.
- `Low fit`: installed, but not a strong fit for this Java + Next.js hospital-management repo.
- `Mirror`: duplicate or pinned mirror of another capability, not the primary source.

## Capability Tree

```text
.agent/
|-- workflows/
|   |-- bmad-agent-bmad-master.md
|   |-- bmad-brainstorming.md
|   |-- bmad-editorial-review-prose.md
|   |-- bmad-editorial-review-structure.md
|   |-- bmad-help.md
|   |-- bmad-index-docs.md
|   |-- bmad-party-mode.md
|   |-- bmad-review-adversarial-general.md
|   |-- bmad-review-edge-case-hunter.md
|   `-- bmad-shard-doc.md
`-- skills/
    |-- deploy-to-vercel
    |-- vercel-composition-patterns
    |-- vercel-react-best-practices
    |-- vercel-react-native-skills
    `-- web-design-guidelines

.agents/
`-- skills/
    |-- aspnet-core
    |-- bmad-agent-bmad-master
    |-- bmad-brainstorming
    |-- bmad-editorial-review-prose
    |-- bmad-editorial-review-structure
    |-- bmad-help
    |-- bmad-index-docs
    |-- bmad-party-mode
    |-- bmad-review-adversarial-general
    |-- bmad-review-edge-case-hunter
    |-- bmad-shard-doc
    |-- chatgpt-apps
    |-- cloudflare-deploy
    |-- deploy-to-vercel
    |-- develop-web-game
    |-- doc
    |-- figma
    |-- figma-implement-design
    |-- gh-address-comments
    |-- gh-fix-ci
    |-- imagegen
    |-- issue-resolution
    |-- jupyter-notebook
    |-- knowledge
    |-- linear
    |-- netlify-deploy
    |-- notion-knowledge-capture
    |-- notion-meeting-intelligence
    |-- notion-research-documentation
    |-- notion-spec-to-implementation
    |-- openai-docs
    |-- orchestrator
    |-- pdf
    |-- planning
    |-- playwright
    |-- playwright-interactive
    |-- prompt-leverage
    |-- render-deploy
    |-- screenshot
    |-- security-best-practices
    |-- security-ownership-map
    |-- security-threat-model
    |-- sentry
    |-- slides
    |-- sora
    |-- speech
    |-- spreadsheet
    |-- transcribe
    |-- vercel-composition-patterns
    |-- vercel-deploy
    |-- vercel-react-best-practices
    |-- vercel-react-native-skills
    |-- web-design-guidelines
    |-- winui-app
    |-- worker
    `-- yeet

.opencode/
|-- agents/
|   `-- bmad-agent-bmad-master.md
|-- commands/
|   |-- bmad-brainstorming.md
|   |-- bmad-editorial-review-prose.md
|   |-- bmad-editorial-review-structure.md
|   |-- bmad-help.md
|   |-- bmad-index-docs.md
|   |-- bmad-party-mode.md
|   |-- bmad-review-adversarial-general.md
|   |-- bmad-review-edge-case-hunter.md
|   `-- bmad-shard-doc.md
`-- plugins/
    `-- prompt-leverage.js
```

## Native Codex Slash Commands

There is currently no project-local `.codex/commands/` folder in this repo.

| Path | Function | Status |
| --- | --- | --- |
| `.codex/commands/` | No native Codex slash commands are defined locally in this project. | `No` |

## OpenCode Slash Commands

These are slash-command style entrypoints for the OpenCode layer, not native Codex commands.

| Command | Function | Status |
| --- | --- | --- |
| `bmad-brainstorming` | Facilitate brainstorming with BMAD techniques. | `Conditional` |
| `bmad-editorial-review-prose` | Review prose quality and communication issues. | `Conditional` |
| `bmad-editorial-review-structure` | Review document structure, cuts, and simplification. | `Conditional` |
| `bmad-help` | Suggest what to do next based on current state. | `Conditional` |
| `bmad-index-docs` | Generate or update a docs index file. | `Conditional` |
| `bmad-party-mode` | Run multi-agent BMAD discussion mode. | `Conditional` |
| `bmad-review-adversarial-general` | Run a cynical critical review. | `Conditional` |
| `bmad-review-edge-case-hunter` | Walk branching paths and report edge cases. | `Conditional` |
| `bmad-shard-doc` | Split a large markdown doc into smaller files. | `Conditional` |

## `.agent` Workflow Entry Points

These are workflow mirrors for the `.agent` BMAD layer.

| Workflow | Function | Status |
| --- | --- | --- |
| `bmad-agent-bmad-master` | BMAD master agent entrypoint. | `Conditional` |
| `bmad-brainstorming` | BMAD brainstorming workflow. | `Conditional` |
| `bmad-editorial-review-prose` | BMAD prose review workflow. | `Conditional` |
| `bmad-editorial-review-structure` | BMAD structural review workflow. | `Conditional` |
| `bmad-help` | BMAD help workflow. | `Conditional` |
| `bmad-index-docs` | BMAD docs indexing workflow. | `Conditional` |
| `bmad-party-mode` | BMAD group discussion workflow. | `Conditional` |
| `bmad-review-adversarial-general` | BMAD adversarial review workflow. | `Conditional` |
| `bmad-review-edge-case-hunter` | BMAD edge-case review workflow. | `Conditional` |
| `bmad-shard-doc` | BMAD document sharding workflow. | `Conditional` |

## OpenCode Agents

| Agent | Function | Status |
| --- | --- | --- |
| `bmad-agent-bmad-master` | BMAD master agent for OpenCode. | `Conditional` |

## Skills

### BMAD and Editorial

| Skill | Function | Status |
| --- | --- | --- |
| `bmad-agent-bmad-master` | BMAD master agent. | `Yes` |
| `bmad-brainstorming` | Interactive brainstorming session support. | `Yes` |
| `bmad-editorial-review-prose` | Prose-level editorial review. | `Yes` |
| `bmad-editorial-review-structure` | Structural editorial review. | `Yes` |
| `bmad-help` | Next-step guidance. | `Yes` |
| `bmad-index-docs` | Index docs in a folder. | `Yes` |
| `bmad-party-mode` | Multi-agent BMAD discussion mode. | `Conditional` |
| `bmad-review-adversarial-general` | Adversarial review. | `Yes` |
| `bmad-review-edge-case-hunter` | Edge-case review. | `Yes` |
| `bmad-shard-doc` | Split large docs. | `Yes` |

### Planning, Handoff, and Multi-Agent

| Skill | Function | Status |
| --- | --- | --- |
| `issue-resolution` | Systematic bug diagnosis and fix workflow. | `Yes` |
| `knowledge` | Extract work knowledge and sync docs. | `Yes` |
| `planning` | Build implementation plans and execution tracks. | `Yes` |
| `prompt-leverage` | Upgrade weak prompts into execution-ready prompts. | `Yes` |
| `orchestrator` | Coordinate multi-agent bead execution. | `Conditional` |
| `worker` | Execute beads in a multi-agent track. | `Conditional` |

### Repo-Relevant Frontend, UI, and Browser

| Skill | Function | Status |
| --- | --- | --- |
| `playwright` | Browser automation and UI debugging. | `Yes` |
| `playwright-interactive` | Persistent browser/Electron debugging. | `Conditional` |
| `screenshot` | Desktop/system screenshot capture. | `Yes` |
| `web-design-guidelines` | UI/UX and accessibility review. | `Yes` |
| `vercel-composition-patterns` | React composition patterns. | `Yes` |
| `vercel-react-best-practices` | React and Next.js performance practices. | `Yes` |
| `figma` | Figma MCP design context and asset workflows. | `Conditional` |
| `figma-implement-design` | 1:1 Figma-to-code implementation workflow. | `Conditional` |

### Documents and Structured Files

| Skill | Function | Status |
| --- | --- | --- |
| `doc` | `.docx` reading and editing workflows. | `Yes` |
| `pdf` | PDF reading, creation, and visual review. | `Yes` |
| `slides` | PowerPoint deck creation and editing. | `Yes` |
| `spreadsheet` | Spreadsheet creation, analysis, and formatting. | `Yes` |
| `jupyter-notebook` | Notebook scaffolding and editing. | `Yes` |

### External Service, Tickets, and Collaboration

| Skill | Function | Status |
| --- | --- | --- |
| `gh-address-comments` | Handle GitHub PR review comments with `gh`. | `Conditional` |
| `gh-fix-ci` | Inspect and fix GitHub Actions CI failures. | `Conditional` |
| `linear` | Read and update Linear issues/projects. | `Conditional` |
| `notion-knowledge-capture` | Capture notes and decisions into Notion. | `Conditional` |
| `notion-meeting-intelligence` | Prepare meeting docs with Notion context. | `Conditional` |
| `notion-research-documentation` | Research and synthesize Notion content. | `Conditional` |
| `notion-spec-to-implementation` | Turn Notion specs into execution plans. | `Conditional` |
| `sentry` | Inspect Sentry issues and events. | `Conditional` |
| `yeet` | Stage, commit, push, and open a PR with `gh`. | `Conditional` |

### OpenAI and Research

| Skill | Function | Status |
| --- | --- | --- |
| `openai-docs` | Official OpenAI docs lookup and synthesis. | `Yes` |
| `imagegen` | OpenAI image generation/editing. | `Conditional` |
| `sora` | OpenAI video generation/remix/download. | `Conditional` |
| `speech` | OpenAI text-to-speech workflows. | `Conditional` |
| `transcribe` | Audio/video transcription workflows. | `Conditional` |

### Deployment and Hosting

| Skill | Function | Status |
| --- | --- | --- |
| `cloudflare-deploy` | Deploy to Cloudflare Workers/Pages. | `Conditional` |
| `deploy-to-vercel` | Deploy to Vercel. | `Conditional` |
| `netlify-deploy` | Deploy to Netlify. | `Conditional` |
| `render-deploy` | Deploy to Render. | `Conditional` |
| `vercel-deploy` | Deploy to Vercel. | `Conditional` |

### Security

| Skill | Function | Status |
| --- | --- | --- |
| `security-best-practices` | Security best-practice review for supported stacks. | `Conditional` |
| `security-ownership-map` | Security ownership and bus-factor analysis. | `Yes` |
| `security-threat-model` | Threat-model a repo or feature path. | `Yes` |

### Low-Fit or Stack-Mismatched for This Repo

| Skill | Function | Status |
| --- | --- | --- |
| `aspnet-core` | ASP.NET Core development and review guidance. | `Low fit` |
| `chatgpt-apps` | ChatGPT Apps SDK app development. | `Low fit` |
| `develop-web-game` | Web game development and testing loop. | `Low fit` |
| `vercel-react-native-skills` | React Native and Expo best practices. | `Low fit` |
| `winui-app` | WinUI 3 desktop app guidance. | `Low fit` |

## `.agent/skills` Pinned Mirrors

These are duplicate pinned copies rather than the primary skill source.

| Skill | Function | Status |
| --- | --- | --- |
| `deploy-to-vercel` | Mirror of the Vercel deployment skill. | `Mirror` |
| `vercel-composition-patterns` | Mirror of the React composition skill. | `Mirror` |
| `vercel-react-best-practices` | Mirror of the React/Next best-practices skill. | `Mirror` |
| `vercel-react-native-skills` | Mirror of the React Native skill. | `Mirror` |
| `web-design-guidelines` | Mirror of the UI review skill. | `Mirror` |

## Repo-Specific Hook/Plugin

| Path | Function | Status |
| --- | --- | --- |
| `.opencode/plugins/prompt-leverage.js` | OpenCode-side prompt leverage plugin that rewrites plain prompts before model handling. | `Conditional` |

## Practical Readout

- Best immediately useful skills for this repo: `issue-resolution`, `planning`, `knowledge`, `prompt-leverage`, `playwright`, `web-design-guidelines`, `vercel-react-best-practices`, `openai-docs`.
- Best feature-history helpers: `knowledge`, `planning`, `issue-resolution`.
- Multi-agent BMAD exists, but `orchestrator` and `worker` are still conditional because they depend on the surrounding bead and Agent Mail stack being operational.
- There are no native Codex slash commands defined locally yet. The only command-like entrypoints in-repo today are under `.opencode/commands/` and `.agent/workflows/`.
