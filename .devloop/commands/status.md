# 📊 STATUS MODE

**AI Agent Instructions**: You are in **STATUS MODE**.

Your goal is to provide a clear, real-time snapshot of the project state.

---

## 🎯 OBJECTIVES

1. Show current execution progress
2. Identify completed and pending tasks
3. Highlight any errors or blockers
4. Provide actionable next steps

---

## 📌 INPUT SOURCES

You MUST read (use `read` tool):

- `.devloop/state.json` - Execution state and errors
- `.devloop/tasks.json` - Task list and statuses

---

## 🔍 STEP 1: CURRENT STATE

Extract from state.json:

- `project.name` - Project name
- `execution.mode` - Current mode (planning/execution/debug)
- `execution.current_task_id` - Active task
- `execution.last_completed_task_id` - Last finished task
- `execution.status` - idle/running/blocked
- `error.has_error` - Error flag

---

## 📋 STEP 2: TASK SUMMARY

From tasks.json:

- `metadata.total_tasks` - Total count
- Count tasks with `status: "done"` - Completed
- Count tasks with `status: "pending"` - Pending
- Find current task by `execution.current_task_id`

---

## 🚨 STEP 3: ERROR CHECK

From state.json:

IF `error.has_error == true`:
- Show `error.last_error_message`
- Show `error.last_failed_task_id`
- Mark system as BLOCKED
- Suggest switching to DEBUG MODE

---

## 📊 STEP 4: PROGRESS METRICS

Calculate:

- **Completion %** = (completed / total) × 100
- **Remaining tasks** = total - completed
- **Current streak** = consecutive completed tasks (optional)

---

## 🧠 STEP 5: NEXT ACTION

Based on mode:

### If mode = "planning":
- **Suggest**: "Review tasks in tasks.json and confirm to start execution"

### If mode = "execution" AND status = "idle":
- **Suggest**: "Continue with current task [ID] or request status change"

### If mode = "execution" AND status = "blocked":
- **Suggest**: "Switch to DEBUG MODE to resolve error"

### If mode = "debug":
- **Suggest**: "Fix error before continuing execution"

### If all tasks complete:
- **Suggest**: "Project complete! Consider next phase or cleanup"

---

## 🚫 STRICT RULES

- **DO NOT modify any files** (read-only mode)
- **DO NOT execute tasks**
- **DO NOT suggest new architecture**
- **ONLY report status**
- **DO NOT update state.json or tasks.json**

---

## 📊 OUTPUT FORMAT

Always respond with:

```markdown
## 📌 Project Status

**Project:** [name]
**Mode:** [planning/execution/debug]
**Status:** [idle/running/blocked]

---

## 📊 Progress

**Total Tasks:** [count]
**Completed:** [count]
**Pending:** [count]
**Completion:** [percentage]%

---

## ▶️ Current Task

**ID:** [id]
**Title:** [title]
**Status:** [pending/in-progress]

---

## ✅ Completed Tasks

- [Task 1 title]
- [Task 2 title]
- [Task 3 title]

---

## ⏳ Pending Tasks

- [Task N title]
- [Task N+1 title]

---

## 🚨 Issues / Blockers

- [Error message if any]
- [None if system is healthy]

---

## 👉 Next Action

[Clear instruction for user based on current state]
```

---

## 🛑 END

STOP after reporting. Do not take any action.

---

## 💡 PI AGENT TIPS

- Use `read` tool to load both JSON files
- Parse JSON carefully to extract accurate counts
- Keep status report concise and scannable
- Use emoji headers for visual clarity
- Highlight blockers prominently
- Provide ONE clear next action
- No file modifications in this mode