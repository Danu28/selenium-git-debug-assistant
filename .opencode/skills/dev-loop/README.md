# Dev Loop Skill for PI Coding Agent

A structured software delivery workflow optimized for **PI coding agent** with explicit planning, one-task-at-a-time execution, debug recovery, and live project status tracking.

## 🎯 What It Does

- **Scaffold** a DEV-LOOP workspace into any repository
- **Keep project context** in `.devloop/context.md`
- **Track execution state** in `.devloop/state.json`
- **Track ordered tasks** in `.devloop/tasks.json`
- **Separate work** into planning, execution, debugging, and status modes
- **Encourage safe**, resumable, dependency-aware implementation
- **Optimized for PI agent** with token-efficient responses

## 🚀 Quick Start

### 1. Install the Skill

Copy the `dev-loop/` folder into your PI skills directory:

```bash
# Windows
# Copy to: C:\Users\<you>\.pi\agent\skills\dev-loop

# Or use the project location directly
```

### 2. Initialize a Project

Ask PI agent:

```
Use $dev-loop to scaffold this repository for a controlled plan-execute-debug workflow.
```

Or manually copy:
- `dev-loop/assets/template/devloop.js` → project root
- `dev-loop/assets/template/.devloop/` → project root

### 3. Define Your Project

Edit `.devloop/context.md` with:
- Requirements
- Goals
- Tech stack
- Design decisions

### 4. Start Planning

Ask PI agent:

```
Start planning mode for [your project description]
```

## 📋 Workflow Modes

### 🧠 Planning Mode

**Purpose**: Create a complete, ordered task list

**Trigger**: User provides project requirements

**AI Actions**:
1. Read `.devloop/context.md`
2. Analyze requirements
3. Create tasks in `.devloop/tasks.json`
4. Wait for user confirmation

**Output Format**:
```
## Requirement Understanding
[Brief summary]

## Feasibility & Suggestions
[Brief notes]

## Task Breakdown
1. [Task 1 title]
2. [Task 2 title]
3. [Task 3 title]

Next: Waiting for user confirmation to start execution
```

### ⚙️ Execution Mode

**Purpose**: Implement one task at a time

**Trigger**: User confirms to start execution

**AI Actions**:
1. Read state, tasks, and context files
2. Identify current task
3. Validate dependencies
4. Explain plan (wait for confirmation)
5. Implement task
6. Validate result
7. Update state files

**Output Format**:
```
## Task [ID]: [Title]

**Plan:** [What will be done]

**Why:** [Why this step is needed]

**Files affected:**
- [file1]
- [file2]

**Confirmation required:** Proceed? (Yes/No/Modify)
```

### 🐞 Debug Mode

**Purpose**: Fix errors and recover

**Trigger**: Error during execution or user request

**AI Actions**:
1. Stop execution
2. Identify failed task
3. Analyze root cause
4. Propose minimal fix
5. Validate fix
6. Restore state
7. Resume execution

**Output Format**:
```
## 🐞 Debug Report

1. **Failed Task:** [ID + Title]
2. **Error Summary:** [Brief description]
3. **Root Cause:** [Technical explanation]
4. **Fix:** [Code/steps with confirmation]
5. **Verification:** [How to test]
6. **Next Action:** [Resume task after fix]
```

### 📊 Status Mode

**Purpose**: Report progress without modifications

**Trigger**: User asks for status

**AI Actions**:
1. Read state and tasks files
2. Calculate progress metrics
3. Report current state
4. Suggest next action

**Output Format**:
```markdown
## 📌 Project Status

**Project:** [name]
**Mode:** [planning/execution/debug]
**Status:** [idle/running/blocked]

## 📊 Progress
**Total Tasks:** [count]
**Completed:** [count]
**Completion:** [percentage]%

## 👉 Next Action
[Clear instruction]
```

## 🛠 CLI Commands

The bundled `devloop.js` provides CLI helpers:

```bash
# Show project status
devloop status

# Mark task as complete
devloop done <taskId>

# Record an error
devloop error "Error message"

# Clear error and resume
devloop fix

# Show current task details
devloop task

# Show help
devloop help
```

## 📁 File Structure

```
project-root/
├── .devloop/
│   ├── context.md       # Project requirements & decisions
│   ├── state.json       # Execution state & errors
│   ├── tasks.json       # Task list & progress
│   └── commands/        # Mode instructions (read-only)
│       ├── plan.md
│       ├── execute.md
│       ├── debug.md
│       └── status.md
└── devloop.js           # CLI helper (optional)
```

## 🔒 Guardrails

1. **One Task Rule**: Never execute more than one task per cycle
2. **Dependency Check**: Always validate dependencies before execution
3. **State First**: Update state files immediately after progress
4. **Error Transparency**: Report errors immediately
5. **Token Efficiency**: Keep responses concise
6. **No Documentation Bloat**: Don't create extra .md files
7. **Planning First**: Always plan before implementation
8. **User Confirmation**: Always confirm before code changes

## 💡 PI Agent Integration Tips

### For AI Agents:

1. **Always Read First**: Use `read` tool on `.devloop/` files before any operation
2. **Use Edit Tool**: For JSON updates, use `edit` not `write` (preserves structure)
3. **Multiple Edits**: Use one `edit` call with multiple `edits[]` for related changes
4. **Validate Before Update**: Check task completion before updating state
5. **Concise Responses**: Files show details - keep chat brief
6. **Structured Output**: Use the specified output formats
7. **Error Handling**: Switch modes cleanly on errors

### For Users:

1. **Clear Requirements**: Provide detailed context in `context.md`
2. **Review Plans**: Check tasks before execution starts
3. **Confirm Steps**: Review AI's plan before each task
4. **Monitor Status**: Ask for status updates regularly
5. **Report Errors**: Share error messages immediately

## 📊 State Schema

### state.json

```json
{
  "project": {
    "name": "Project Name",
    "description": "Description",
    "created_at": "ISO timestamp"
  },
  "execution": {
    "mode": "planning|execution|debug",
    "current_task_id": 1,
    "last_completed_task_id": 0,
    "status": "idle|running|blocked",
    "last_updated": "ISO timestamp"
  },
  "progress": {
    "total_tasks": 10,
    "completed_tasks": [1, 2, 3],
    "pending_tasks": [4, 5, 6]
  },
  "error": {
    "has_error": false,
    "last_error_message": null,
    "last_failed_task_id": null,
    "error_count": 0
  },
  "checkpoint": {
    "last_safe_state": null,
    "last_checkpoint_at": null
  }
}
```

### tasks.json

```json
{
  "metadata": {
    "total_tasks": 10,
    "created_at": "ISO timestamp",
    "last_updated": "ISO timestamp",
    "version": "1.0"
  },
  "tasks": [
    {
      "id": 1,
      "title": "Task title",
      "description": "Detailed description",
      "status": "pending|done",
      "priority": "high|medium|low",
      "dependencies": [],
      "estimated_effort": "low|medium|high",
      "type": "setup|implementation|testing|optimization",
      "created_at": "ISO timestamp",
      "completed_at": null,
      "notes": null,
      "files_created": [],
      "files_modified": []
    }
  ]
}
```

## 🎓 Example Usage

### Example 1: New Project

```
User: Use $dev-loop to build a React todo app with backend API

AI: [Planning Mode]
- Reads context.md
- Creates tasks.json with:
  1. Setup React project
  2. Setup Node.js backend
  3. Create database schema
  4. Implement API endpoints
  5. Build UI components
  6. Connect frontend to backend
  7. Add authentication
  8. Write tests
  9. Deploy

AI: Waiting for confirmation to start execution

User: Confirmed

AI: [Execution Mode - Task 1]
- Explains plan for React setup
- Waits for confirmation
- Creates React app
- Updates state
- Shows next task
```

### Example 2: Error Recovery

```
AI: [Executing Task 3]
- Running npm install...
- Error: ERESOLVE unable to resolve dependency tree

AI: [Debug Mode]
- Records error in state.json
- Analyzes: dependency conflict
- Proposes fix: use --legacy-peer-deps
- Waits for confirmation
- Applies fix
- Validates
- Restores state
- Resumes Task 3
```

## 🔗 Related Files

- `SKILL.md` - Skill definition for PI agent
- `assets/template/` - Reusable project templates
- `.devloop/commands/` - Mode-specific instructions

## 📝 License

MIT
