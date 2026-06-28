# Selenium Git Debug Assistant

A CLI tool that traces Selenium test failures to suspicious Git commits by comparing Java method changes between passing and failing branches.

## How It Works

```
Validate Input → Load Repository → Compare Branches → Parse Breaking Method →
Extract Call Graph → Diff Methods → Score Confidence → Print Report
```

1. Accepts a Git repo path, passing branch, failing branch, and a fully qualified breaking test method
2. Compares changed Java files between branches using JGit
3. Parses the breaking method with JavaParser AST to extract its first-level method calls
4. Compares method bodies across branches and identifies which called methods changed
5. Generates a console report with confidence score and line-level diffs

## Quick Start

```bash
# Build
mvn package -DskipTests

# Run
java -jar target/selenium-git-debug-assistant-0.1.0-SNAPSHOT.jar \
  -r /path/to/repo \
  -p passing-branch \
  -f failing-branch \
  -m com.example.LoginTest.testLogin
```

## Example Report

```
============================================================
  SELENIUM GIT DEBUG ASSISTANT - ANALYSIS REPORT
============================================================

Breaking Method: com.example.LoginTest.testLogin
  Status: Unchanged
  Confidence: 80% (HIGH)

Changed Methods in Call Graph:
  [CHANGED] com.example.LoginTest.login
            File: LoginTest.java

            --- Body diff (passing vs failing) ---
             {
          -      System.out.println("login");
          +      System.out.println("login v2");
             }

  [CHANGED] com.example.LoginTest.validate
            File: LoginTest.java

            --- Body diff (passing vs failing) ---
             {
          -      System.out.println("validate");
          +      System.out.println("validate v2");
             }

============================================================
Summary:
  Total changed methods: 2
  Confidence score: 80% (HIGH)
  Suspicious commits: Check the Git log for the files listed above.
============================================================
```

## Tech Stack

- **Java 17** — Language
- **Maven** — Build
- **JGit** — Git operations
- **JavaParser** — Java source AST parsing
- **Picocli** — CLI framework
- **JUnit 5** — Testing
- **SLF4J / Logback** — Logging

## Project Structure

```
src/main/java/com/seleniumgitdebugassistant/
  cli/        — Picocli command entry points and input validation
  git/        — JGit repository operations (open, checkout, diff, log, show)
  parser/     — JavaParser AST analysis (method location, call extraction)
  diff/       — Method body comparison across branches
  service/    — Orchestration (analysis pipeline, report generation)
  model/      — Immutable domain records
  exception/  — Domain-specific exceptions
```

## Tests

```bash
mvn test
```

33 tests across all modules covering CLI, Git, parsing, diff analysis, and reporting.

## Confidence Scoring

| Condition | Score |
|---|---|
| Breaking method changed | 90%+ |
| Breaking method + call graph methods changed | 95% |
| Only call graph methods changed | 70-85% |
| No changes | 0% |
