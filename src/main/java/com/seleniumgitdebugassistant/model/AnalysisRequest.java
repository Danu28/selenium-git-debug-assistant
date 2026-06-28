package com.seleniumgitdebugassistant.model;

import java.nio.file.Path;
import java.util.Objects;

public record AnalysisRequest(
        Path repositoryPath,
        String passingBranch,
        String failingBranch,
        String breakingMethod) {

    public AnalysisRequest {
        Objects.requireNonNull(repositoryPath, "repositoryPath must not be null");
        Objects.requireNonNull(passingBranch, "passingBranch must not be null");
        Objects.requireNonNull(failingBranch, "failingBranch must not be null");
        Objects.requireNonNull(breakingMethod, "breakingMethod must not be null");
    }
}
