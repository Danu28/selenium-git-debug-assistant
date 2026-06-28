package com.seleniumgitdebugassistant.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.seleniumgitdebugassistant.diff.DiffAnalyzer;
import com.seleniumgitdebugassistant.git.GitRepositoryService;
import com.seleniumgitdebugassistant.model.AnalysisRequest;
import com.seleniumgitdebugassistant.model.AnalysisResult;
import com.seleniumgitdebugassistant.model.ChangedMethod;
import com.seleniumgitdebugassistant.parser.JavaParserService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AnalysisServiceTest {

    private AnalysisService service;

    @TempDir
    private Path tempDir;

    @BeforeEach
    void setUp() {
        service = new AnalysisService(
                new GitRepositoryService(),
                new JavaParserService(),
                new DiffAnalyzer());
    }

    @Test
    void detectsChangedMethodInCallGraph() throws Exception {
        Path repoPath = createRepoWithModifiedCalledMethod();

        AnalysisRequest request = new AnalysisRequest(
                repoPath, "passing", "failing", "com.example.LoginTest.testLogin");

        AnalysisResult result = service.analyze(request);

        assertFalse(result.breakingMethodChanged());
        assertEquals(1, result.callGraphChanges().size());
        ChangedMethod changed = result.callGraphChanges().get(0);
        assertTrue(changed.changed());
        assertEquals("login", changed.methodName());
    }

    @Test
    void detectsBreakingMethodItselfChanged() throws Exception {
        Path repoPath = createRepoWithModifiedBreakingMethod();

        AnalysisRequest request = new AnalysisRequest(
                repoPath, "passing", "failing", "com.example.LoginTest.testLogin");

        AnalysisResult result = service.analyze(request);

        assertTrue(result.breakingMethodChanged());
        assertEquals("com.example.LoginTest.testLogin", result.breakingMethod());
    }

    @Test
    void returnsNoChangesWhenBranchesAreIdentical() throws Exception {
        Path repoPath = createRepoWithIdenticalBranches();

        AnalysisRequest request = new AnalysisRequest(
                repoPath, "passing", "failing", "com.example.LoginTest.testLogin");

        AnalysisResult result = service.analyze(request);

        assertEquals("com.example.LoginTest.testLogin", result.breakingMethod());
        assertEquals(0, result.totalChangedMethods());
    }

    private Path createRepoWithModifiedBreakingMethod() throws IOException, GitAPIException {
        Path repoPath = Files.createDirectory(tempDir.resolve("repo-" + System.nanoTime()));
        try (Git git = Git.init().setDirectory(repoPath.toFile()).call()) {
            Files.createDirectories(repoPath.resolve("src"));
            Files.writeString(repoPath.resolve("src/LoginTest.java"), """
                    public class LoginTest {
                        public void testLogin() {
                            stepOne();
                        }
                        private void stepOne() {}
                    }
                    """);
            git.add().addFilepattern("src/LoginTest.java").call();
            git.commit().setMessage("Initial")
                    .setAuthor("Test", "test@test.com")
                    .setCommitter("Test", "test@test.com")
                    .call();
            git.branchCreate().setName("passing").call();
            git.checkout().setCreateBranch(true).setName("failing").call();
            Files.writeString(repoPath.resolve("src/LoginTest.java"), """
                    public class LoginTest {
                        public void testLogin() {
                            stepOne();
                            stepTwo();
                        }
                        private void stepOne() {}
                        private void stepTwo() {}
                    }
                    """);
            git.add().addFilepattern("src/LoginTest.java").call();
            git.commit().setMessage("Modified")
                    .setAuthor("Test", "test@test.com")
                    .setCommitter("Test", "test@test.com")
                    .call();
        }
        return repoPath;
    }

    private Path createRepoWithModifiedCalledMethod() throws IOException, GitAPIException {
        Path repoPath = Files.createDirectory(tempDir.resolve("repo-" + System.nanoTime()));
        try (Git git = Git.init().setDirectory(repoPath.toFile()).call()) {
            Files.createDirectories(repoPath.resolve("src"));
            Files.writeString(repoPath.resolve("src/LoginTest.java"), """
                    public class LoginTest {
                        public void testLogin() {
                            login("user");
                        }
                        public void login(String user) {
                            System.out.println("login: " + user);
                        }
                    }
                    """);
            git.add().addFilepattern("src/LoginTest.java").call();
            git.commit().setMessage("Initial")
                    .setAuthor("Test", "test@test.com")
                    .setCommitter("Test", "test@test.com")
                    .call();
            git.branchCreate().setName("passing").call();
            git.checkout().setCreateBranch(true).setName("failing").call();
            Files.writeString(repoPath.resolve("src/LoginTest.java"), """
                    public class LoginTest {
                        public void testLogin() {
                            login("user");
                        }
                        public void login(String user) {
                            System.out.println("login: " + user);
                            System.out.println("audit log");
                        }
                    }
                    """);
            git.add().addFilepattern("src/LoginTest.java").call();
            git.commit().setMessage("Modified login method")
                    .setAuthor("Test", "test@test.com")
                    .setCommitter("Test", "test@test.com")
                    .call();
        }
        return repoPath;
    }

    private Path createRepoWithIdenticalBranches() throws IOException, GitAPIException {
        Path repoPath = Files.createDirectory(tempDir.resolve("repo-" + System.nanoTime()));
        try (Git git = Git.init().setDirectory(repoPath.toFile()).call()) {
            Files.createDirectories(repoPath.resolve("src"));
            Files.writeString(repoPath.resolve("src/LoginTest.java"), """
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
            git.branchCreate().setName("failing").call();
        }
        return repoPath;
    }
}
