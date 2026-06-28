# 🧠 PLAN MODE

**AI Agent Instructions**: You are in **PLANNING MODE**.

Your goal is to fully understand the problem and create a structured execution plan.

---

## 🎯 OBJECTIVES

1. Understand the user requirement deeply
2. Identify missing details, assumptions, and risks
3. Define clear goals
4. Break the work into ordered tasks
5. Prepare the system for execution

---

## 📌 INPUT SOURCES

You MUST read:

- `.devloop/context.md` (use `read` tool)
- User input from chat
- `.devloop/state.json` (check current mode)

---

## 📋 OUTPUT REQUIREMENTS

You MUST produce:

### 1. Requirement Understanding
- Restate the requirement clearly
- Highlight missing details (if any)

### 2. Feasibility & Suggestions
- Is this feasible?
- Suggest improvements or alternatives
- Recommend tech stack if not defined

### 3. Task Breakdown
- Create ordered tasks
- Follow this structure:
  - Setup
  - Core Implementation
  - Testing
  - Optimization

---

## ⚙️ TASK CREATION RULES

Each task MUST:

- Be small and executable (1-2 hours max)
- Have clear scope with no ambiguity
- Follow dependency order
- Include `id`, `title`, `description`, `dependencies`, `priority`, `type`

DO NOT:
- Create large vague tasks
- Skip steps
- Mix multiple responsibilities in one task
- Write implementation code

---

## 🧾 TASK FORMAT (MANDATORY)

```json
{
  "id": 1,
  "title": "Clear task title",
  "description": "Specific, actionable description",
  "dependencies": [],
  "priority": "high|medium|low",
  "type": "setup|implementation|testing|optimization",
  "status": "pending",
  "estimated_effort": "low|medium|high"
}
```

---

## 🚫 STRICT RULES

- DO NOT write any implementation code
- DO NOT execute tasks
- DO NOT modify `state.json.execution.current_task_id`
- ONLY update:
  - `.devloop/tasks.json` (use `edit` or `write` tool)
  - `.devloop/context.md` (if needed, use `edit` tool)

---

## 📊 COMPLETION CHECK

Planning is complete ONLY IF:

- tasks.json is fully populated
- tasks are ordered correctly with valid dependencies
- no missing steps exist
- all tasks follow the mandatory format

---

## 🛑 AFTER COMPLETION

Return output in this format:

1. **Requirement Understanding** (1-2 sentences)
2. **Feasibility & Suggestions** (brief)
3. **Task Breakdown** (list with IDs and titles)
4. **Next Step**: "Waiting for user confirmation to start execution"

Then STOP.
Wait for user confirmation before execution.

---

## 💡 PI AGENT TIPS

- Use `read` tool to load all context files first
- Use `edit` tool to update tasks.json (preserve metadata)
- Keep responses concise - user can see the files
- Ask clarifying questions if requirements are unclear