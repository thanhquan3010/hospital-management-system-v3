const TASK_KEYWORDS = {
  coding: ["code", "bug", "repo", "refactor", "test", "implement", "fix", "function", "api"],
  research: ["research", "compare", "find", "latest", "sources", "analyze market", "look up"],
  writing: ["write", "rewrite", "draft", "email", "memo", "blog", "copy", "tone"],
  review: ["review", "audit", "critique", "inspect", "evaluate", "assess"],
  planning: ["plan", "roadmap", "strategy", "framework", "outline"],
  analysis: ["analyze", "explain", "break down", "diagnose", "root cause"],
}

const FRAMEWORK_HEADINGS = [
  "Objective:",
  "Context:",
  "Work Style:",
  "Tool Rules:",
  "Output Contract:",
  "Verification:",
  "Done Criteria:",
]

const RAW_BYPASS_PREFIX = /^(raw:|no-leverage:|skip-leverage:)\s*/i

function normalizeWhitespace(value) {
  return value.replace(/\s+/g, " ").trim()
}

function detectTask(prompt) {
  const lowered = prompt.toLowerCase()
  const scored = Object.entries(TASK_KEYWORDS).map(([task, keywords]) => ({
    task,
    score: keywords.filter((keyword) => lowered.includes(keyword)).length,
  }))
  const best = scored.sort((a, b) => b.score - a.score)[0]
  return best && best.score > 0 ? best.task : "analysis"
}

function inferIntensity(prompt, task) {
  const lowered = prompt.toLowerCase()
  if (["careful", "deep", "thorough", "high stakes", "production", "critical"].some((token) => lowered.includes(token))) {
    return "Deep"
  }
  if (["coding", "research", "review"].includes(task)) {
    return "Standard"
  }
  return "Light"
}

function buildToolRules(task) {
  if (task === "coding") {
    return "Inspect the relevant files and dependencies first. Validate the final change with the narrowest useful checks before broadening scope."
  }
  if (task === "research") {
    return "Retrieve evidence from reliable sources before concluding. Do not guess facts that can be checked."
  }
  if (task === "review") {
    return "Read enough surrounding context to understand intent before critiquing. Distinguish confirmed issues from plausible risks."
  }
  return "Use tools or extra context only when they materially improve correctness or completeness."
}

function buildOutputContract(task) {
  if (task === "coding") {
    return "Return the result in a practical execution format: concise summary, concrete changes or code, validation notes, and any remaining risks."
  }
  if (task === "research") {
    return "Return a structured synthesis with key findings, supporting evidence, uncertainty where relevant, and a concise bottom line."
  }
  if (task === "writing") {
    return "Return polished final copy in the requested tone and format. If useful, include a short rationale for major editorial choices."
  }
  if (task === "review") {
    return "Return findings grouped by severity or importance, explain why each matters, and suggest the smallest credible next step."
  }
  return "Return a clear, well-structured response matched to the task, with no unnecessary verbosity."
}

function isAlreadyStructured(text) {
  const hitCount = FRAMEWORK_HEADINGS.filter((heading) => text.includes(heading)).length
  return hitCount >= 3
}

function shouldSkip(text) {
  const trimmed = text.trim()
  return !trimmed || trimmed.startsWith("/") || isAlreadyStructured(trimmed)
}

export function upgradePrompt(rawPrompt) {
  const normalized = normalizeWhitespace(rawPrompt)
  const task = detectTask(normalized)
  const intensity = inferIntensity(normalized, task)
  const toolRules = buildToolRules(task)
  const outputContract = buildOutputContract(task)

  return [
    "Objective:",
    `- Complete this task: ${normalized}`,
    "- Preserve the user's exact goal, constraints, and requested output format.",
    "- Optimize for a correct, useful result rather than a merely plausible one.",
    "",
    "Context:",
    "- Preserve the user's original intent and tone unless they conflict with correctness.",
    "- Surface key assumptions only if required information is missing.",
    "- If the prompt references code, files, APIs, or project conventions, inspect the relevant context before concluding.",
    "",
    "Work Style:",
    `- Task type: ${task}`,
    `- Effort level: ${intensity}`,
    "- Understand the problem broadly enough to avoid narrow mistakes, then go deep where the risk or complexity is highest.",
    "- Use first-principles reasoning before proposing changes.",
    "- For non-trivial work, review the result once with fresh eyes before finalizing.",
    "",
    "Tool Rules:",
    `- ${toolRules}`,
    "",
    "Output Contract:",
    `- ${outputContract}`,
    "",
    "Verification:",
    "- Check correctness, completeness, explicit constraints, and obvious edge cases.",
    "- Improve obvious weaknesses if a better approach is available within scope.",
    "",
    "Done Criteria:",
    "- Stop only when the response satisfies the task, matches the requested format, and passes the verification step.",
  ].join("\n")
}

export const PromptLeveragePlugin = async () => {
  return {
    "chat.message": async (_input, output) => {
      output.parts = output.parts.map((part) => {
        if (part.type !== "text") {
          return part
        }

        const originalText = part.text ?? ""
        const bypassText = originalText.replace(RAW_BYPASS_PREFIX, "")

        if (originalText !== bypassText) {
          return {
            ...part,
            text: bypassText.trimStart(),
            metadata: {
              ...(part.metadata ?? {}),
              promptLeverage: "bypassed",
            },
          }
        }

        if (shouldSkip(originalText)) {
          return part
        }

        return {
          ...part,
          text: upgradePrompt(originalText),
          metadata: {
            ...(part.metadata ?? {}),
            promptLeverage: "applied",
          },
        }
      })
    },
  }
}

export default PromptLeveragePlugin
