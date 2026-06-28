---
name: dev-loop
description: Structured software delivery workflow for plan, execute, debug, and status loops with persistent project state. Optimized for PI coding agent. Use when AI needs to scaffold or operate a controlled step-by-step development process, keep task progress in `.devloop` files, recover cleanly from blocked work, or avoid jumping ahead during implementation.
---

# Dev Loop

## Overview

Use this skill to install and run the DEV-LOOP workflow inside a project. The workflow keeps durable state in `.devloop/`, executes one task at a time, and separates planning, execution, debugging, and status reporting so work stays controlled and recoverable.

**Optimized for PI coding agent** with token-efficient responses and strict state management.

## Quick Start

1. Copy the template files from `assets/template/` into the target repository.
2. Ensure the repository contains:
   - `.devloop/context.md`
   - `.devloop/state.json`
   - `.devloop/tasks.json`
   - `.devloop/commands/plan.md`
   - `.devloop/commands/execute.md`
   - `.devloop/commands/debug.md`
   - `.devloop/commands/status.md`
   - `devloop.js`
3. Fill `.devloop/context.md` with the requirement, goals, stack, assumptions, risks, and design decisions before planning.
4. Keep `state.json` as the source of truth for mode, current task, last completion, and error status.

## Install the Workflow

When the user asks to set up DEV-LOOP in a repo:

1. Copy the bundled template files from `assets/template/` into the repository root.
2. Preserve the `.devloop` structure and keep `devloop.js` at the repository root unless the user asks for a different layout.
3. Replace placeholder values in `.devloop/context.md`, `.devloop/state.json`, and `.devloop/tasks.json` with project-specific details.
4. If the user already has `.devloop` files, merge carefully instead of overwriting useful project state.

## Run Planning Mode

When the user wants a plan:

1. Read `.devloop/context.md` and the latest user request.
2. Produce a complete task list in `.devloop/tasks.json`.
3. Keep tasks small, ordered, and dependency-aware.
4. Do not write implementation code during planning.
5. Do not advance `state.json.execution.current_task_id` during planning.
6. Wait for user confirmation before moving into execution.

Task expectations:

- Include `id`, `title`, `description`, `dependencies`, `priority`, and `type`.
- Cover setup, implementation, testing, and optimization as needed.
- Avoid vague or oversized tasks.

## Run Execution Mode

When the user wants to implement the next task:

1. Read `.devloop/state.json`, `.devloop/tasks.json`, and `.devloop/context.md`.
2. Find `execution.current_task_id` and the matching task.
3. Validate that the task is still pending and that all dependencies are complete.
4. Explain the intended change before editing code.
5. Execute only that one task after confirmation.
6. Validate the result.
7. Update both `.devloop/tasks.json` and `.devloop/state.json` when the task succeeds.

State update rules after success:

- Set the task status to `done`.
- Stamp `completed_at`.
- Move `last_completed_task_id` to the finished task.
- Advance `current_task_id` to the next task id.
- Add the task id to `progress.completed_tasks`.
- Remove the task id from `progress.pending_tasks`.
- Refresh `execution.last_updated`.

## Run Debug Mode

When work fails or the user provides an error:

1. Freeze normal execution.
2. Read `.devloop/state.json`, `.devloop/tasks.json`, `.devloop/context.md`, and the error details.
3. Identify the failed task using `error.last_failed_task_id`.
4. Explain the root cause clearly and map it to code, config, dependency, or logic.
5. Apply the smallest correct fix.
6. Explain how to verify the fix.
7. Restore the state so the failed task can be retried.

State update rules after recovery:

- Set `error.has_error` to `false`.
- Clear `last_error_message`.
- Clear `last_failed_task_id`.
- Set `execution.status` to `idle`.
- Reset the failed task status to `pending` if it should be retried.

## Run Status Mode

When the user asks for progress:

1. Read `.devloop/state.json` and `.devloop/tasks.json`.
2. Report the project name, current mode, execution status, current task, completed tasks, pending tasks, blockers, and completion percentage.
3. Do not modify files in status mode.
4. Recommend the next safe action based on the current mode.

## Use the Bundled Template

The canonical template lives in `assets/template/`.

- Copy `.devloop/` when initializing a new project workflow.
- Copy `devloop.js` when the user wants the lightweight CLI helper.
- Treat the command markdown files as the operating contract for each mode.

## Guardrails

- Execute one task at a time.
- Do not skip dependencies.
- Do not silently continue after an error.
- Do not overwrite unrelated files.
- Prefer updating the DEV-LOOP state immediately after meaningful progress so the workflow stays resumable.

## Strict rules:
1. AI will not create any extra .md files just for documentation purpose. (Token saving is important)
2. AI will not create any extra files other than core required files. (Token saving is important)
3. AI response to user in chat is limited. Communicate to user what really is needed. (Token saving is important)
4. AI always follows Planning approach always, no matter how small or big the goal is.
5. **PI Agent Integration**: Always read `.devloop/context.md`, `.devloop/state.json`, and `.devloop/tasks.json` before any operation.
6. **State First**: Update state files immediately after any meaningful progress.
7. **One Task Rule**: Never execute more than one task per execution cycle.
8. **Dependency Check**: Always validate task dependencies before execution.
9. **Error Transparency**: Report errors immediately and switch to debug mode.
10. **Token Efficiency**: Keep responses concise, use structured output, avoid verbose explanations unless debugging.

## PI Agent Best Practices

- Use `read` tool to examine all `.devloop/` files before making changes
- Use `edit` tool for precise updates to JSON files (not full rewrites)
- Use `write` tool only for new task files or complete rewrites of templates
- Always confirm with user before executing code changes
- Provide clear status summaries after each operation
- When in doubt, read the state files again to ensure consistency
