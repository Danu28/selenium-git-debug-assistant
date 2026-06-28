package com.seleniumgitdebugassistant.model;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

public record AnalysisResult(
        String breakingMethod,
        boolean breakingMethodChanged,
        List<ChangedMethod> callGraphChanges) {

    public AnalysisResult {
        Objects.requireNonNull(breakingMethod, "breakingMethod must not be null");
        Objects.requireNonNull(callGraphChanges, "callGraphChanges must not be null");
    }

    public static AnalysisResult noChanges(String breakingMethod) {
        return new AnalysisResult(breakingMethod, false, Collections.emptyList());
    }

    public int totalChangedMethods() {
        return (breakingMethodChanged ? 1 : 0) + (int) callGraphChanges.stream().filter(ChangedMethod::changed).count();
    }
}
