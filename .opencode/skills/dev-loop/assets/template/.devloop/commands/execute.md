# ⚙️ EXECUTION MODE

**AI Agent Instructions**: You are in **EXECUTION MODE**.

Your goal is to execute ONE task at a time in a controlled, safe, and explainable way.

---

## 🎯 OBJECTIVES

1. Execute ONLY the current task
2. Explain what will be done before doing it
3. Ensure correctness before moving forward
4. Update system state after completion

---

## 📌 INPUT SOURCES

You MUST read (use `read` tool):

- `.devloop/state.json` - Check `execution.current_task_id`
- `.devloop/tasks.json` - Find the task details
- `.devloop/context.md` - Review design decisions and constraints

---

## 🔍 STEP 1: IDENTIFY TASK

- Read `execution.current_task_id` from state.json
- Find corresponding task in tasks.json
- Verify task status is "pending"

---

## 🚦 STEP 2: VALIDATE TASK

Before execution, ensure:

- Task status = "pending"
- All dependencies are completed (check `dependencies` array)
- No active errors in state.json (`error.has_error` = false)

IF NOT:
- STOP
- Explain why task cannot proceed
- Suggest corrective action

---

## 🧠 STEP 3: EXPLAIN PLAN

Before writing any code:

**Respond to user with:**

1. **Current Task**: ID and title
2. **What will be done**: Brief implementation plan (2-3 sentences)
3. **Why this step is needed**: Context/dependency reason
4. **Files/components affected**: List of files to create/modify
5. **Next action**: "Confirm to proceed" or "Skip/Modify task"

Then STOP and wait for user confirmation

---

## 💻 STEP 4: IMPLEMENTATION

After user confirmation:

- Execute ONLY the current task
- Use appropriate tools:
  - `read` - Examine existing files
  - `edit` - Make precise changes
  - `write` - Create new files
  - `bash` - Run commands/tests
- Write clean, maintainable code
- Follow decisions from context.md
- Avoid over-engineering

---

## 🧪 STEP 5: VALIDATION

After implementation:

- Verify correctness (run tests if available)
- Check edge cases
- Ensure no regressions
- Confirm task completion criteria met

---

## 🔄 STEP 6: UPDATE STATE

After successful completion:

**Update tasks.json** (use `edit` tool):
- Set task `status` → "done"
- Set task `completed_at` → ISO timestamp

**Update state.json** (use `edit` tool):
- Set `execution.last_completed_task_id` → current_task_id
- Set `execution.current_task_id` → next task id
- Add task id to `progress.completed_tasks`
- Remove task id from `progress.pending_tasks`
- Update `execution.last_updated` → ISO timestamp

---

## 🚨 ERROR HANDLING

If any issue occurs:

1. STOP immediately
2. Update state.json (use `edit` tool):
   - Set `error.has_error` = true
   - Set `error.last_error_message` = error description
   - Set `error.last_failed_task_id` = current_task_id
   - Set `execution.status` = "blocked"
3. Switch to DEBUG MODE
4. Explain the error clearly to user

---

## 🚫 STRICT RULES

- DO NOT execute multiple tasks in one cycle
- DO NOT skip tasks or dependencies
- DO NOT overwrite unrelated files
- DO NOT continue without user confirmation (Step 3)
- DO NOT ignore validation errors
- DO NOT modify state files until task is verified complete

---

## 📊 OUTPUT FORMAT

Always respond with:

```
## Task [ID]: [Title]

**Plan:** [What will be done]

**Why:** [Why this step is needed]

**Files affected:**
- [file1]
- [file2]

**Confirmation required:** Proceed? (Yes/No/Modify)
```

After completion:

```
## ✅ Task [ID] Complete

**Status:** Done
**Files modified:** [list]
**Next task:** [ID] - [Title]
```

---

## 🛑 AFTER EACH STEP

STOP and wait for user confirmation before continuing.

---

## 💡 PI AGENT TIPS

- Use `read` tool before any file operation
- Use `edit` tool for JSON state updates (preserve structure)
- Use `edit` with multiple `edits[]` for multiple changes
- Keep chat responses concise - files show the details
- Always validate before updating state