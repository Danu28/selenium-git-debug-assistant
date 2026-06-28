# Project Context

## Requirement

Build a production-quality Java 17 Maven PoC named Selenium Git Debug Assistant.
It is a CLI tool that accepts a repository path, passing branch, failing branch,
and fully qualified breaking test method, then identifies likely responsible Git
commits by comparing Java method changes between branches.

Primary requirement source: `Requirements.txt`.

## Goals

- Create the foundation module first: Maven setup, dependencies, package layout,
  logging, CLI entry point, and initial tests.
- Keep Git analysis and Java parsing out of the foundation module until review.
- Preserve a modular architecture that can grow into an enterprise developer tool.

## Tech Stack

- Java 17
- Maven
- JGit
- JavaParser
- Picocli
- JUnit 5
- SLF4J with Logback

## Assumptions

- This is a single-module Maven PoC.
- Java source parsing will use JavaParser AST only.
- Constructor injection is required for dependencies.
- No GUI, REST API, plugins, AI ranking, or multi-module repository support.

## Risks / Edge Cases

- Branch checkout can mutate the target repository working tree.
- Java method resolution can be ambiguous for overloads and inherited methods.
- Git history and file moves may require careful handling in later modules.
- Test repositories must be isolated to avoid destructive branch operations.

## Design Decisions

- Use a layered package structure to keep CLI, Git, parsing, analysis, diffing,
  services, models, utilities, and exceptions separate.
- Use Picocli for CLI parsing because it is small and production friendly.
- Use JGit instead of shelling out to Git so behavior is testable and portable.
- Use JavaParser for all Java analysis; regex parsing is prohibited.
- Use SLF4J API with Logback runtime binding for clear console logging.
- Target Java 17 because it supports the project goals and matches the installed
  local toolchain.

## Architecture Notes

- `cli`: command entry points and input mapping.
- `git`: repository loading, checkout, history, and object lookup.
- `parser`: JavaParser configuration and AST extraction.
- `analyzer`: method dependency analysis.
- `diff`: changed file and changed method comparison.
- `service`: orchestration use cases.
- `model`: immutable domain data.
- `util`: focused shared helpers.
- `exception`: domain-specific exceptions.

## Changes / Iterations Log

- [2026-06-28] Requirements document cleaned and DEV-LOOP initialized.
- [2026-06-28] Project Foundation created with Maven, CLI, logging, package
  skeleton, and initial tests.
- [2026-06-28] Java target changed from 21 to 17 after user approval.
- [2026-06-28] Input validation added for repository path, branch names, branch
  pair, and fully qualified breaking method.
- [2026-06-28] Git repository services added for opening repositories, branch
  checkout, changed-file comparison, path history, and file content lookup.
- [2026-06-28] Java method parsing implemented using JavaParser AST.
- [2026-06-28] Changed method analysis implemented with DiffAnalyzer and AnalysisService.
- [2026-06-28] Report and scoring implemented with ReportGenerator and CLI integration.

## Known Issues

- ReportGenerator does not yet list specific Git commits (just changed method files).
- Confidence scoring is heuristic-based and can be refined with real-world data.

## Testing Notes

- JGit may log a sandbox-only warning when it cannot save user filesystem config
  under `C:\Users\dhanu\.config`; this does not affect test results.

## Testing Strategy

- Unit tests for CLI validation and command wiring in the foundation module.
- Later modules will use temporary Git repositories and Java fixtures.
- Manual test: run the CLI with `--help` and invalid inputs.

## Notes for AI

- Execute one DEV-LOOP task at a time.
- Update `.devloop/state.json` and `.devloop/tasks.json` after progress.
- Do not implement Git analysis or Java parsing during Project Foundation.

**Last Updated**: 2026-06-28T12:05:02Z
