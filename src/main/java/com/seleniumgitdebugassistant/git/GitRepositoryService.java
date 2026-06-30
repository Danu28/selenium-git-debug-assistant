package com.seleniumgitdebugassistant.git;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.StreamSupport;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.diff.DiffEntry;
import org.eclipse.jgit.lib.Constants;
import org.eclipse.jgit.lib.ObjectId;
import org.eclipse.jgit.lib.ObjectLoader;
import org.eclipse.jgit.lib.ObjectReader;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.revwalk.RevCommit;
import org.eclipse.jgit.treewalk.CanonicalTreeParser;
import org.eclipse.jgit.treewalk.TreeWalk;

public final class GitRepositoryService {

    public Git open(Path repositoryPath) {
        Objects.requireNonNull(repositoryPath, "repositoryPath must not be null");
        try {
            return Git.open(repositoryPath.toFile());
        } catch (IOException exception) {
            throw new GitRepositoryException("Unable to open Git repository: " + repositoryPath, exception);
        }
    }

    public void checkoutBranch(Git git, String branchName) {
        Objects.requireNonNull(git, "git must not be null");
        requireText(branchName, "branchName");
        try {
            git.checkout().setName(branchName).call();
        } catch (GitAPIException exception) {
            throw new GitRepositoryException("Unable to checkout branch: " + branchName, exception);
        }
    }

    public List<GitChangedFile> changedFiles(Git git, String oldRef, String newRef) {
        Objects.requireNonNull(git, "git must not be null");
        requireText(oldRef, "oldRef");
        requireText(newRef, "newRef");

        try {
            Repository repository = git.getRepository();
            try (ObjectReader reader = repository.newObjectReader()) {
                CanonicalTreeParser oldTree = treeParser(repository, reader, oldRef);
                CanonicalTreeParser newTree = treeParser(repository, reader, newRef);
                return git.diff()
                        .setOldTree(oldTree)
                        .setNewTree(newTree)
                        .call()
                        .stream()
                        .map(this::toChangedFile)
                        .toList();
            }
        } catch (IOException | GitAPIException exception) {
            throw new GitRepositoryException(
                    "Unable to compare changed files between " + oldRef + " and " + newRef,
                    exception);
        }
    }

    public List<GitCommitInfo> logForPath(Git git, String ref, String path, int maxCount) {
        Objects.requireNonNull(git, "git must not be null");
        requireText(ref, "ref");
        requireText(path, "path");
        if (maxCount < 1) {
            throw new IllegalArgumentException("maxCount must be greater than zero");
        }

        try {
            ObjectId start = resolve(git.getRepository(), ref);
            Iterable<RevCommit> commits = git.log()
                    .add(start)
                    .addPath(path)
                    .setMaxCount(maxCount)
                    .call();
            return StreamSupport.stream(commits.spliterator(), false)
                    .map(this::toCommitInfo)
                    .toList();
        } catch (IOException | GitAPIException exception) {
            throw new GitRepositoryException("Unable to read Git history for path: " + path, exception);
        }
    }

    public String showFile(Git git, String ref, String path) {
        Objects.requireNonNull(git, "git must not be null");
        requireText(ref, "ref");
        requireText(path, "path");

        try {
            Repository repository = git.getRepository();
            ObjectId blobId = repository.resolve(ref + ":" + path);
            if (blobId == null) {
                throw new GitRepositoryException("File does not exist at " + ref + ": " + path);
            }
            ObjectLoader loader = repository.open(blobId);
            return new String(loader.getBytes(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new GitRepositoryException("Unable to read file at " + ref + ": " + path, exception);
        }
    }

    public List<String> listFiles(Git git, String ref, String suffix) {
        Objects.requireNonNull(git, "git must not be null");
        requireText(ref, "ref");
        Objects.requireNonNull(suffix, "suffix must not be null");

        List<String> files = new ArrayList<>();
        try {
            Repository repository = git.getRepository();
            ObjectId treeId = resolve(repository, ref + "^{tree}");
            try (TreeWalk walk = new TreeWalk(repository)) {
                walk.addTree(treeId);
                walk.setRecursive(true);
                while (walk.next()) {
                    String path = walk.getPathString();
                    if (path.endsWith(suffix)) {
                        files.add(path);
                    }
                }
            }
        } catch (IOException exception) {
            throw new GitRepositoryException("Unable to list files at " + ref, exception);
        }
        return files;
    }

    public String findFileContainingClass(Git git, String ref, String className) {
        Objects.requireNonNull(git, "git must not be null");
        requireText(ref, "ref");
        requireText(className, "className");

        try {
            Repository repository = git.getRepository();
            ObjectId treeId = resolve(repository, ref + "^{tree}");
            try (TreeWalk walk = new TreeWalk(repository)) {
                walk.addTree(treeId);
                walk.setRecursive(true);
                while (walk.next()) {
                    String path = walk.getPathString();
                    if (!path.endsWith(".java")) continue;
                    ObjectLoader loader = repository.open(walk.getObjectId(0));
                    String content = new String(loader.getBytes(), StandardCharsets.UTF_8);
                    if (content.contains("class " + className + " ")
                            || content.contains("class " + className + "<")
                            || content.contains("class " + className + "{")) {
                        return path;
                    }
                }
            }
        } catch (IOException exception) {
            throw new GitRepositoryException("Unable to search files at " + ref, exception);
        }
        return null;
    }

    private CanonicalTreeParser treeParser(Repository repository, ObjectReader reader, String ref)
            throws IOException {
        ObjectId treeId = resolve(repository, ref + "^{tree}");
        CanonicalTreeParser treeParser = new CanonicalTreeParser();
        treeParser.reset(reader, treeId);
        return treeParser;
    }

    private ObjectId resolve(Repository repository, String ref) throws IOException {
        ObjectId objectId = repository.resolve(ref);
        if (objectId == null) {
            throw new GitRepositoryException("Unknown Git ref: " + ref);
        }
        return objectId;
    }

    private GitChangedFile toChangedFile(DiffEntry entry) {
        return new GitChangedFile(
                normalizePath(entry.getOldPath()),
                normalizePath(entry.getNewPath()),
                toChangeType(entry.getChangeType()));
    }

    private GitCommitInfo toCommitInfo(RevCommit commit) {
        return new GitCommitInfo(
                commit.getId().name(),
                commit.getId().abbreviate(7).name(),
                commit.getAuthorIdent().getName(),
                commit.getShortMessage(),
                Instant.ofEpochSecond(commit.getCommitTime()));
    }

    private GitChangeType toChangeType(DiffEntry.ChangeType changeType) {
        return switch (changeType) {
            case ADD -> GitChangeType.ADD;
            case MODIFY -> GitChangeType.MODIFY;
            case DELETE -> GitChangeType.DELETE;
            case RENAME -> GitChangeType.RENAME;
            case COPY -> GitChangeType.COPY;
        };
    }

    private String normalizePath(String path) {
        if (DiffEntry.DEV_NULL.equals(path)) {
            return null;
        }
        return path;
    }

    private void requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " must not be blank");
        }
    }
}
