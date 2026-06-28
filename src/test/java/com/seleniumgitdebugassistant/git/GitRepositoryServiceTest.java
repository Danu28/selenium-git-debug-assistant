package com.seleniumgitdebugassistant.git;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GitRepositoryServiceTest {

    private final GitRepositoryService service = new GitRepositoryService();

    @TempDir
    private Path tempDir;

    @Test
    void opensRepositoryAndChecksOutBranch() throws Exception {
        Path repositoryPath = createRepositoryWithBranches();

        try (Git git = service.open(repositoryPath)) {
            service.checkoutBranch(git, "failing");

            assertEquals("failing", git.getRepository().getBranch());
            assertEquals("changed", Files.readString(repositoryPath.resolve("src/LoginTest.java")));
        }
    }

    @Test
    void comparesChangedFilesBetweenBranches() throws Exception {
        Path repositoryPath = createRepositoryWithBranches();

        try (Git git = service.open(repositoryPath)) {
            List<GitChangedFile> changedFiles = service.changedFiles(git, "passing", "failing");

            assertEquals(1, changedFiles.size());
            GitChangedFile changedFile = changedFiles.get(0);
            assertEquals("src/LoginTest.java", changedFile.displayPath());
            assertEquals(GitChangeType.MODIFY, changedFile.changeType());
        }
    }

    @Test
    void readsHistoryForPath() throws Exception {
        Path repositoryPath = createRepositoryWithBranches();

        try (Git git = service.open(repositoryPath)) {
            List<GitCommitInfo> commits = service.logForPath(git, "failing", "src/LoginTest.java", 5);

            assertEquals(2, commits.size());
            assertEquals("Update failing test file", commits.get(0).message());
            assertEquals("Initial test file", commits.get(1).message());
            assertFalse(commits.get(0).shortId().isBlank());
        }
    }

    @Test
    void showsFileAtRef() throws Exception {
        Path repositoryPath = createRepositoryWithBranches();

        try (Git git = service.open(repositoryPath)) {
            String passingContent = service.showFile(git, "passing", "src/LoginTest.java");
            String failingContent = service.showFile(git, "failing", "src/LoginTest.java");

            assertEquals("original", passingContent);
            assertEquals("changed", failingContent);
        }
    }

    @Test
    void failsWhenFileDoesNotExistAtRef() throws Exception {
        Path repositoryPath = createRepositoryWithBranches();

        try (Git git = service.open(repositoryPath)) {
            GitRepositoryException exception = assertThrows(
                    GitRepositoryException.class,
                    () -> service.showFile(git, "passing", "src/Missing.java"));

            assertTrue(exception.getMessage().contains("File does not exist"));
        }
    }

    private Path createRepositoryWithBranches() throws IOException, GitAPIException {
        Path repositoryPath = Files.createDirectory(tempDir.resolve("repository-" + System.nanoTime()));
        try (Git git = Git.init().setDirectory(repositoryPath.toFile()).call()) {
            Files.createDirectories(repositoryPath.resolve("src"));
            Files.writeString(repositoryPath.resolve("src/LoginTest.java"), "original");
            git.add().addFilepattern("src/LoginTest.java").call();
            git.commit()
                    .setMessage("Initial test file")
                    .setAuthor("Test Author", "author@example.com")
                    .setCommitter("Test Author", "author@example.com")
                    .call();

            git.branchCreate().setName("passing").call();
            git.checkout().setCreateBranch(true).setName("failing").call();
            Files.writeString(repositoryPath.resolve("src/LoginTest.java"), "changed");
            git.add().addFilepattern("src/LoginTest.java").call();
            git.commit()
                    .setMessage("Update failing test file")
                    .setAuthor("Test Author", "author@example.com")
                    .setCommitter("Test Author", "author@example.com")
                    .call();
        }
        return repositoryPath;
    }
}
