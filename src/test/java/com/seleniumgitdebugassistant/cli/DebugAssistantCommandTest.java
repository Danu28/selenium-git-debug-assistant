package com.seleniumgitdebugassistant.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;

import org.eclipse.jgit.api.Git;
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
    void runsAnalysisAndPrintsReport() throws Exception {
        StringWriter output = new StringWriter();
        Path repository = createRealGitRepo();
        DebugAssistantCommand command = new DebugAssistantCommand(new PrintWriter(output));
        CommandLine commandLine = new CommandLine(command);

        int exitCode = commandLine.execute(
                "--repository", repository.toString(),
                "--passing", "passing",
                "--failing", "failing",
                "--method", "com.example.LoginTest.testLogin");

        assertEquals(0, exitCode);
        String result = output.toString();
        assertTrue(result.contains("SELENIUM GIT DEBUG ASSISTANT"));
        assertTrue(result.contains("com.example.LoginTest.testLogin"));
        assertTrue(result.contains("Confidence"));
    }

    @Test
    void handlesAnalysisExceptionGracefully() throws Exception {
        StringWriter output = new StringWriter();
        StringWriter error = new StringWriter();
        Path repository = createFakeGitWorkingTree();
        DebugAssistantCommand command = new DebugAssistantCommand(
                new PrintWriter(output), new PrintWriter(error));
        CommandLine commandLine = new CommandLine(command);

        int exitCode = commandLine.execute(
                "--repository", repository.toString(),
                "--passing", "nonexistent",
                "--failing", "also-nonexistent",
                "--method", "com.example.LoginTest.testLogin");

        assertEquals(2, exitCode);
        assertTrue(error.toString().contains("Error:"));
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
        Path repository = createFakeGitWorkingTree();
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
        Path repository = createFakeGitWorkingTree();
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

    private Path createRealGitRepo() throws Exception {
        Path repository = Files.createDirectory(tempDir.resolve("repo-" + System.nanoTime()));
        try (Git git = Git.init().setDirectory(repository.toFile()).call()) {
            Files.createDirectories(repository.resolve("src"));
            Files.writeString(repository.resolve("src/LoginTest.java"), """
                    public class LoginTest {
                        public void testLogin() {
                            login("user");
                        }
                        public void login(String user) {}
                    }
                    """);
            git.add().addFilepattern("src/LoginTest.java").call();
            git.commit().setMessage("Initial")
                    .setAuthor("Test", "test@test.com")
                    .setCommitter("Test", "test@test.com")
                    .call();
            git.branchCreate().setName("passing").call();
            git.checkout().setCreateBranch(true).setName("failing").call();
            Files.writeString(repository.resolve("src/LoginTest.java"), """
                    public class LoginTest {
                        public void testLogin() {
                            login("user");
                        }
                        public void login(String user) {
                            System.out.println("extra");
                        }
                    }
                    """);
            git.add().addFilepattern("src/LoginTest.java").call();
            git.commit().setMessage("Modified login")
                    .setAuthor("Test", "test@test.com")
                    .setCommitter("Test", "test@test.com")
                    .call();
            git.checkout().setName("master").call();
        }
        return repository;
    }

    private Path createFakeGitWorkingTree() {
        try {
            Path repository = Files.createDirectory(tempDir.resolve("repo-" + System.nanoTime()));
            Files.createDirectory(repository.resolve(".git"));
            return repository;
        } catch (Exception exception) {
            throw new AssertionError("Failed to create test Git working tree", exception);
        }
    }
}
