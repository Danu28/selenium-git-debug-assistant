package com.seleniumgitdebugassistant.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class DebugAssistantCommandTest {

    @TempDir
    private Path tempDir;

    @Test
    void displaysHelp() {
        StringWriter help = new StringWriter();
        CommandLine commandLine = new CommandLine(new DebugAssistantCommand(new PrintWriter(new StringWriter())));
        commandLine.setOut(new PrintWriter(help));

        int exitCode = commandLine.execute("--help");

        assertEquals(0, exitCode);
        assertTrue(help.toString().contains("Usage: selenium-git-debug"));
        assertTrue(help.toString().contains("--repository"));
        assertTrue(help.toString().contains("--method"));
    }

    @Test
    void printsFoundationPlaceholderWhenRequiredOptionsArePresent() {
        StringWriter output = new StringWriter();
        Path repository = createGitWorkingTree();
        DebugAssistantCommand command = new DebugAssistantCommand(new PrintWriter(output));
        CommandLine commandLine = new CommandLine(command);

        int exitCode = commandLine.execute(
                "--repository", repository.toString(),
                "--passing", "maintenance/25.2",
                "--failing", "main",
                "--method", "com.company.tests.LoginTest.loginWithValidUser");

        assertEquals(0, exitCode);
        assertTrue(output.toString().contains("Repository: " + repository));
        assertTrue(output.toString().contains("Analysis workflow is not implemented yet."));
    }

    @Test
    void rejectsRepositoryThatIsNotAGitWorkingTree() {
        StringWriter output = new StringWriter();
        StringWriter error = new StringWriter();
        DebugAssistantCommand command = new DebugAssistantCommand(new PrintWriter(output), new PrintWriter(error));
        CommandLine commandLine = new CommandLine(command);

        int exitCode = commandLine.execute(
                "--repository", tempDir.toString(),
                "--passing", "maintenance/25.2",
                "--failing", "main",
                "--method", "com.company.tests.LoginTest.loginWithValidUser");

        assertEquals(2, exitCode);
        assertTrue(error.toString().contains("Repository path must point to a Git working tree"));
    }

    @Test
    void rejectsSamePassingAndFailingBranch() {
        StringWriter error = new StringWriter();
        Path repository = createGitWorkingTree();
        DebugAssistantCommand command = new DebugAssistantCommand(
                new PrintWriter(new StringWriter()),
                new PrintWriter(error));
        CommandLine commandLine = new CommandLine(command);

        int exitCode = commandLine.execute(
                "--repository", repository.toString(),
                "--passing", "main",
                "--failing", "main",
                "--method", "com.company.tests.LoginTest.loginWithValidUser");

        assertEquals(2, exitCode);
        assertTrue(error.toString().contains("Passing branch and failing branch must be different."));
    }

    @Test
    void rejectsMethodThatIsNotFullyQualified() {
        StringWriter error = new StringWriter();
        Path repository = createGitWorkingTree();
        DebugAssistantCommand command = new DebugAssistantCommand(
                new PrintWriter(new StringWriter()),
                new PrintWriter(error));
        CommandLine commandLine = new CommandLine(command);

        int exitCode = commandLine.execute(
                "--repository", repository.toString(),
                "--passing", "maintenance/25.2",
                "--failing", "main",
                "--method", "loginWithValidUser");

        assertEquals(2, exitCode);
        assertTrue(error.toString().contains("Breaking method must be fully qualified"));
    }

    private Path createGitWorkingTree() {
        try {
            Path repository = Files.createDirectory(tempDir.resolve("repository-" + System.nanoTime()));
            Files.createDirectory(repository.resolve(".git"));
            return repository;
        } catch (Exception exception) {
            throw new AssertionError("Failed to create test Git working tree", exception);
        }
    }
}
