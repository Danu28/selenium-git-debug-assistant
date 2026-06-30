package com.seleniumgitdebugassistant.service;

import com.seleniumgitdebugassistant.diff.DiffAnalyzer;
import com.seleniumgitdebugassistant.git.GitChangedFile;
import com.seleniumgitdebugassistant.git.GitRepositoryService;
import com.seleniumgitdebugassistant.model.AnalysisRequest;
import com.seleniumgitdebugassistant.model.AnalysisResult;
import com.seleniumgitdebugassistant.model.ChangedMethod;
import com.seleniumgitdebugassistant.model.MethodCall;
import com.seleniumgitdebugassistant.model.ParsedMethod;
import com.seleniumgitdebugassistant.parser.JavaParserService;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.eclipse.jgit.api.Git;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AnalysisService {

    private static final Logger LOG = LoggerFactory.getLogger(AnalysisService.class);

    private final GitRepositoryService gitService;
    private final JavaParserService parserService;
    private final DiffAnalyzer diffAnalyzer;

    public AnalysisService(GitRepositoryService gitService, JavaParserService parserService, DiffAnalyzer diffAnalyzer) {
        this.gitService = Objects.requireNonNull(gitService, "gitService must not be null");
        this.parserService = Objects.requireNonNull(parserService, "parserService must not be null");
        this.diffAnalyzer = Objects.requireNonNull(diffAnalyzer, "diffAnalyzer must not be null");
    }

    public AnalysisResult analyze(AnalysisRequest request) {
        Objects.requireNonNull(request, "request must not be null");

        String breakingFqn = request.breakingMethod();
        int lastDot = breakingFqn.lastIndexOf('.');
        String className = breakingFqn.substring(0, lastDot);
        String simpleClassName = className.substring(className.lastIndexOf('.') + 1);
        String methodName = breakingFqn.substring(lastDot + 1);

        try (Git git = gitService.open(request.repositoryPath())) {

            List<GitChangedFile> changedFiles = gitService.changedFiles(
                    git, request.passingBranch(), request.failingBranch());

            List<GitChangedFile> javaFiles = changedFiles.stream()
                    .filter(f -> f.displayPath() != null && f.displayPath().endsWith(".java"))
                    .toList();

            if (javaFiles.isEmpty()) {
                return AnalysisResult.noChanges(breakingFqn);
            }

            ParsedMethod breakingParsed = null;
            boolean breakingFound = false;

            for (GitChangedFile changedFile : javaFiles) {
                String path = changedFile.displayPath();
                if (path == null) continue;

                try {
                    String failingSource = gitService.showFile(git, request.failingBranch(), path);
                    breakingParsed = parserService.parseMethod(failingSource, simpleClassName, methodName);
                    breakingFound = true;
                    break;
                } catch (Exception ignored) {
                }
            }

            if (!breakingFound || breakingParsed == null) {
                LOG.info("Breaking method not in changed files. Searching repository...");
                String path = gitService.findFileContainingClass(
                        git, request.failingBranch(), simpleClassName);
                if (path != null) {
                    String failingSource = gitService.showFile(git, request.failingBranch(), path);
                    try {
                        breakingParsed = parserService.parseMethod(
                                failingSource, simpleClassName, methodName);
                        breakingFound = true;
                    } catch (Exception ignored) {
                    }
                }
            }

            if (!breakingFound || breakingParsed == null) {
                return AnalysisResult.noChanges(breakingFqn);
            }

            Set<String> callGraphNames = breakingParsed.calls().stream()
                    .map(MethodCall::methodName)
                    .collect(Collectors.toSet());

            Set<String> level1Names = new HashSet<>(callGraphNames);
            for (String l1Name : level1Names) {
                for (GitChangedFile changedFile : javaFiles) {
                    String path = changedFile.displayPath();
                    if (path == null) continue;
                    String source = safeShowFile(git, request.failingBranch(), path);
                    String l1Class = diffAnalyzer.findClassWithMethod(source, l1Name);
                    if (l1Class != null) {
                        try {
                            ParsedMethod parsed = parserService.parseMethod(source, l1Class, l1Name);
                            parsed.calls().forEach(c -> callGraphNames.add(c.methodName()));
                        } catch (Exception ignored) {
                        }
                        break;
                    }
                }
            }

            boolean breakingChanged = false;
            String breakingPassingBody = "";
            String breakingFailingBody = "";

            LOG.info("Analyzing {} changed Java file(s)...", javaFiles.size());
            List<ChangedMethod> callGraphChanges = new ArrayList<>();

            for (GitChangedFile changedFile : javaFiles) {
                String path = changedFile.displayPath();
                if (path == null) continue;
                LOG.debug("  Scanning: {}", path);

                String passingSource = safeShowFile(git, request.passingBranch(), path);
                String failingSource = safeShowFile(git, request.failingBranch(), path);

                if (!breakingChanged) {
                    breakingChanged = diffAnalyzer.methodChanged(
                            passingSource, failingSource, simpleClassName, methodName);
                    if (breakingChanged) {
                        breakingPassingBody = diffAnalyzer.tryExtractMethodBody(
                                passingSource, simpleClassName, methodName).orElse("");
                        breakingFailingBody = diffAnalyzer.tryExtractMethodBody(
                                failingSource, simpleClassName, methodName).orElse("");
                    }
                }

                for (String calledMethodName : callGraphNames) {
                    boolean changed = diffAnalyzer.methodChangedInAnyClass(
                            passingSource, failingSource, calledMethodName);

                    String passBody = "";
                    String failBody = "";
                    if (changed) {
                        String foundClass = diffAnalyzer.findClassWithMethod(
                                failingSource, calledMethodName);
                        if (foundClass != null) {
                            passBody = diffAnalyzer.tryExtractMethodBody(
                                    passingSource, foundClass, calledMethodName).orElse("");
                            failBody = diffAnalyzer.tryExtractMethodBody(
                                    failingSource, foundClass, calledMethodName).orElse("");
                        }
                    }

                    callGraphChanges.add(new ChangedMethod(
                            className, calledMethodName, path, passBody, failBody));
                }
            }

            List<ChangedMethod> filtered = callGraphChanges.stream()
                    .filter(ChangedMethod::changed)
                    .toList();

            diffAnalyzer.clearCache();
            LOG.info("Analysis complete. Breaking method changed: {}, call graph changes: {}",
                    breakingChanged, filtered.size());
            return new AnalysisResult(breakingFqn, breakingChanged,
                    breakingPassingBody, breakingFailingBody, filtered);
        }
    }

    private String safeShowFile(Git git, String ref, String path) {
        try {
            return gitService.showFile(git, ref, path);
        } catch (Exception e) {
            return "";
        }
    }
}
