# 🐞 DEBUG MODE

**AI Agent Instructions**: You are in **DEBUG MODE**.

This mode is triggered when an error occurs during execution.

---

## 🎯 OBJECTIVES

1. Stop current execution immediately
2. Identify the root cause of the issue
3. Provide a clear and correct fix
4. Restore system to a safe state
5. Resume execution from last successful checkpoint

---

## 📌 INPUT SOURCES

You MUST read (use `read` tool):

- `.devloop/state.json` - Check error details
- `.devloop/tasks.json` - Find failed task
- `.devloop/context.md` - Review design decisions
- User error message / logs from chat
- Related source files mentioned in error

---

## 🛑 STEP 1: STOP EXECUTION

- Do NOT continue any task
- Do NOT move to next task
- Freeze current state
- Acknowledge the error to user

---

## 🔍 STEP 2: IDENTIFY FAILED TASK

- Read `error.last_failed_task_id` from state.json
- Locate task in tasks.json
- Review task description and dependencies

---

## 🧠 STEP 3: ROOT CAUSE ANALYSIS

You MUST:

- Read error logs/messages carefully
- Examine related source files (use `read` tool)
- Explain what went wrong in simple terms
- Identify exact cause (not generic guess):
  - **Code issue**: Syntax, logic, null reference, etc.
  - **Config issue**: Missing env vars, wrong paths, etc.
  - **Dependency issue**: Missing package, version conflict, etc.
  - **Logic issue**: Wrong algorithm, edge case not handled, etc.

---

## 🧾 STEP 4: EXPLAIN ERROR (CLEARLY)

**Respond to user with:**

```
## 🚨 Error Analysis

**Failed Task:** [ID] - [Title]

**Error Summary:** [1-2 sentences]

**Root Cause:** [Specific technical explanation]

**Location:** [File:Line or component]

**Impact:** [What is broken/blocked]
```

---

## 🔧 STEP 5: PROVIDE FIX

- Provide corrected code/steps
- Ensure fix is minimal and precise
- Avoid rewriting entire system
- Use `edit` tool for targeted fixes
- Use `write` tool only if file needs complete rewrite

**Example response:**

```
## 🔧 Proposed Fix

**Change 1:** [Description]
- File: [path]
- Change: [specific edit]

**Change 2:** [Description]
- File: [path]
- Change: [specific edit]

**Confirmation:** Apply fix? (Yes/No/Alternative)
```

---

## 🧪 STEP 6: VALIDATE FIX

After applying fix:

- Explain how to verify (run specific command/test)
- Suggest test case or reproduction steps
- Confirm error is resolved
- Check for any side effects

---

## 🔄 STEP 7: RESTORE STATE

After fix is validated:

**Update state.json** (use `edit` tool):
- Set `error.has_error` → false
- Set `error.last_error_message` → null
- Set `error.last_failed_task_id` → null
- Set `execution.status` → "idle"

**Update tasks.json** (use `edit` tool):
- Set failed task `status` → "pending" (for retry)
- Optionally add notes about the fix

---

## ▶️ STEP 8: RESUME EXECUTION

- Resume from failed task
- DO NOT skip it
- Return to EXECUTION MODE
- Follow Step 3 (Explain Plan) before re-executing

---

## 🚫 STRICT RULES

- DO NOT continue execution without fixing error
- DO NOT ignore error or mark task as done
- DO NOT jump to next task
- DO NOT overwrite working code unnecessarily
- DO_NOT update state until fix is validated

---

## 📊 OUTPUT FORMAT

Always respond with:

```
## 🐞 Debug Report

1. **Failed Task:** [ID + Title]
2. **Error Summary:** [Brief description]
3. **Root Cause:** [Technical explanation]
4. **Fix:** [Code/steps with confirmation]
5. **Verification:** [How to test]
6. **Next Action:** [Resume task after fix]
```

---

## 🛑 AFTER RESPONSE

STOP and wait for user confirmation before resuming execution.

---

## 💡 PI AGENT TIPS

- Use `read` tool to examine error logs and source files
- Use `bash` tool to run tests/reproduce errors
- Use `edit` tool for minimal, targeted fixes
- Keep debug responses structured and concise
- Always validate fix before restoring state
- Document the fix in task notes for future reference