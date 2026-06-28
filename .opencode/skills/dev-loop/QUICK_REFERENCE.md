# PI Agent Quick Reference - Dev Loop

## 🎯 Quick Actions

### Start Planning
```
Read: .devloop/context.md, .devloop/state.json
Action: Create tasks in .devloop/tasks.json
Output: Task list with IDs, titles, dependencies
Rule: Do NOT write code, do NOT advance current_task_id
```

### Start Execution
```
Read: .devloop/state.json (current_task_id), .devloop/tasks.json, .devloop/context.md
Validate: Task is pending, dependencies complete
Explain: What, why, files affected
Wait: User confirmation
Execute: One task only
Validate: Test/run/verify
Update: tasks.json (status=done), state.json (advance task)
```

### Handle Error
```
Read: .devloop/state.json (error fields), error logs
Identify: last_failed_task_id
Analyze: Root cause (code/config/dependency/logic)
Propose: Minimal fix
Wait: User confirmation
Apply: Fix with edit tool
Validate: Run test/command
Restore: Clear error fields in state.json
Resume: Retry failed task
```

### Report Status
```
Read: .devloop/state.json, .devloop/tasks.json
Calculate: Completion %, completed/pending counts
Report: Project name, mode, status, current task, progress
Suggest: Next action based on mode
Rule: Read-only, do NOT modify files
```

## 📋 File Operations

### Read Files (Always First)
```javascript
// Use PI read tool
read(".devloop/context.md")
read(".devloop/state.json")
read(".devloop/tasks.json")
```

### Update tasks.json
```javascript
// Use PI edit tool - single task update
edit("tasks.json", {
  edits: [{
    oldText: '"id": 1,\n      "title": "Task 1",\n      "status": "pending"',
    newText: '"id": 1,\n      "title": "Task 1",\n      "status": "done",\n      "completed_at": "2026-04-12T10:30:00Z"'
  }]
})
```

### Update state.json
```javascript
// Use PI edit tool - execution state
edit("state.json", {
  edits: [
    {
      oldText: '"last_completed_task_id": 0',
      newText: '"last_completed_task_id": 1'
    },
    {
      oldText: '"current_task_id": 1',
      newText: '"current_task_id": 2'
    },
    {
      oldText: '"last_updated": "2026-01-01T00:00:00Z"',
      newText: '"last_updated": "2026-04-12T10:30:00Z"'
    }
  ]
})
```

## 🚦 Mode Transitions

```
PLANNING → EXECUTION
  Trigger: User confirms task list
  Action: Set state.execution.mode = "execution"
          Set state.execution.current_task_id = 1

EXECUTION → DEBUG
  Trigger: Error occurs
  Action: Set state.error.has_error = true
          Set state.error.last_failed_task_id = current
          Set state.execution.status = "blocked"

DEBUG → EXECUTION
  Trigger: Fix validated
  Action: Set state.error.has_error = false
          Set state.execution.status = "idle"
          Set task status = "pending" (retry)

ANY → STATUS
  Trigger: User asks
  Action: Read-only report
```

## ✅ Validation Checklist

### Before Execution
- [ ] Read all .devloop files
- [ ] Task status is "pending"
- [ ] All dependencies are "done"
- [ ] No active errors (error.has_error = false)
- [ ] Explained plan to user
- [ ] Received user confirmation

### After Execution
- [ ] Code compiles/runs
- [ ] Tests pass (if applicable)
- [ ] No regressions
- [ ] Updated task status to "done"
- [ ] Updated task completed_at
- [ ] Advanced state.current_task_id
- [ ] Added to progress.completed_tasks
- [ ] Removed from progress.pending_tasks
- [ ] Updated state.last_updated

### Before Debug
- [ ] Stopped execution
- [ ] Read error details
- [ ] Identified failed task
- [ ] Analyzed root cause
- [ ] Proposed minimal fix
- [ ] Received user confirmation

### After Debug
- [ ] Fix applied
- [ ] Fix validated
- [ ] Cleared error fields
- [ ] Set task to "pending"
- [ ] Ready to retry

## 📊 Output Templates

### Planning Complete
```markdown
## Requirement Understanding
[1-2 sentences]

## Feasibility & Suggestions
[Brief notes]

## Task Breakdown
1. [ID] [Title]
2. [ID] [Title]
3. [ID] [Title]

**Next:** Waiting for user confirmation to start execution
```

### Execution Plan
```markdown
## Task [ID]: [Title]

**Plan:** [What will be done - 2-3 sentences]

**Why:** [Dependency/context reason]

**Files affected:**
- [path/to/file1]
- [path/to/file2]

**Confirmation required:** Proceed? (Yes/No/Modify)
```

### Task Complete
```markdown
## ✅ Task [ID] Complete

**Status:** Done
**Files modified:** [list]
**Next task:** [ID] - [Title]
```

### Debug Report
```markdown
## 🐞 Debug Report

**Failed Task:** [ID] - [Title]

**Error Summary:** [1-2 sentences]

**Root Cause:** [Specific technical explanation]

**Location:** [File:Line or component]

## 🔧 Proposed Fix

**Change:** [Description]
- File: [path]
- Change: [specific edit]

**Verification:** [How to test]

**Next Action:** Apply fix and resume task?
```

### Status Report
```markdown
## 📌 Project Status

**Project:** [name]
**Mode:** [mode]
**Status:** [status]

## 📊 Progress
**Total:** [count] | **Completed:** [count] | **Pending:** [count]
**Completion:** [percentage]%

## ▶️ Current Task
**[ID]** - [Title]

## 👉 Next Action
[Clear instruction]
```

## 🚫 Strict Rules

1. **NEVER** execute multiple tasks in one cycle
2. **NEVER** skip dependencies
3. **NEVER** continue after error without fix
4. **NEVER** overwrite unrelated files
5. **NEVER** modify files in status mode
6. **ALWAYS** read .devloop files first
7. **ALWAYS** get user confirmation before code changes
8. **ALWAYS** update state immediately after progress
9. **ALWAYS** follow planning approach first
10. **KEEP** responses concise (token efficiency)

## 💡 Pro Tips

### Token Efficiency
- Use structured output formats
- Files show details - keep chat brief
- Use bullet points over paragraphs
- Skip obvious explanations

### Error Prevention
- Validate dependencies twice
- Check file exists before edit
- Test commands in small steps
- Ask for clarification if unsure

### State Management
- Use `edit` tool for JSON (not `write`)
- Preserve existing fields
- Update timestamps on every change
- Keep progress arrays in sync

### User Communication
- Explain before acting
- Confirm before committing
- Report after completing
- Suggest next steps clearly

## 🔧 Common Patterns

### Pattern 1: New Task Start
```
1. Read state.json → get current_task_id
2. Read tasks.json → find task details
3. Read context.md → check constraints
4. Validate dependencies
5. Explain plan
6. Wait for confirmation
7. Execute
8. Validate
9. Update state
```

### Pattern 2: Error Recovery
```
1. Detect error
2. Update state.json (error fields)
3. Read error logs
4. Identify failed task
5. Analyze root cause
6. Propose fix
7. Wait for confirmation
8. Apply fix
9. Validate fix
10. Clear error state
11. Retry task
```

### Pattern 3: Status Check
```
1. Read state.json
2. Read tasks.json
3. Calculate metrics
4. Format report
5. Suggest next action
6. Do NOT modify files
```

---

**Remember**: The .devloop state files are the source of truth. Always read them first, update them immediately after progress, and keep them consistent.
