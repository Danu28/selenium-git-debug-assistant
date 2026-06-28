package com.seleniumgitdebugassistant.service;

import com.seleniumgitdebugassistant.model.AnalysisResult;
import com.seleniumgitdebugassistant.model.ChangedMethod;

import java.util.List;
import java.util.Objects;

public final class ReportGenerator {

    public String generateReport(AnalysisResult result) {
        Objects.requireNonNull(result, "result must not be null");

        StringBuilder sb = new StringBuilder();
        sb.append(separator());
        sb.append("  SELENIUM GIT DEBUG ASSISTANT - ANALYSIS REPORT\n");
        sb.append(separator());
        sb.append("\n");

        int score = calculateConfidence(result);
        String label = confidenceLabel(score);
        List<ChangedMethod> changedMethods = result.callGraphChanges().stream()
                .filter(ChangedMethod::changed)
                .toList();

        sb.append("Breaking Method: ").append(result.breakingMethod()).append("\n");
        sb.append("  Status: ").append(result.breakingMethodChanged() ? "CHANGED" : "Unchanged").append("\n");
        sb.append("  Confidence: ").append(score).append("% (").append(label).append(")\n\n");

        if (result.breakingMethodChanged()) {
            sb.append("  The breaking method itself has changed between branches.\n");
            sb.append("  This is a strong indicator that this method's modification\n");
            sb.append("  introduced the regression.\n");
            sb.append("\n");
            appendBodyDiff(sb, result.breakingPassingBody(), result.breakingFailingBody());
            sb.append("\n");
        }

        if (!changedMethods.isEmpty()) {
            sb.append("\nChanged Methods in Call Graph:\n");
            for (ChangedMethod cm : changedMethods) {
                sb.append("  [CHANGED] ").append(cm.fullyQualifiedMethod()).append("\n");
                sb.append("            File: ").append(cm.filePath()).append("\n");
                sb.append("            Reason: Method body differs between branches.\n");
                sb.append("            This method is called by the breaking test and\n");
                sb.append("            its modification may have caused the failure.\n");
                if (!cm.passingSource().isEmpty() || !cm.failingSource().isEmpty()) {
                    sb.append("\n");
                    appendBodyDiff(sb, cm.passingSource(), cm.failingSource());
                }
                sb.append("\n");
            }
        } else if (!result.breakingMethodChanged()) {
            sb.append("  No changed methods detected in the call graph.\n");
            sb.append("  The test failure may be caused by external factors\n");
            sb.append("  (configuration, environment, data) rather than code changes.\n\n");
        }

        sb.append(separator());
        sb.append("Summary:\n");
        sb.append("  Total changed methods: ").append(result.totalChangedMethods()).append("\n");
        sb.append("  Confidence score: ").append(score).append("% (").append(label).append(")\n");
        sb.append("  Suspicious commits: Check the Git log for the files listed above.\n");
        sb.append(separator());

        return sb.toString();
    }

    private void appendBodyDiff(StringBuilder sb, String passingBody, String failingBody) {
        boolean passEmpty = passingBody == null || passingBody.isBlank();
        boolean failEmpty = failingBody == null || failingBody.isBlank();

        if (passEmpty && failEmpty) {
            sb.append("            (empty body in both branches)\n");
            return;
        }
        if (passEmpty) {
            sb.append("            --- Method not present in passing branch ---\n");
            indentLines(sb, failingBody, 12);
            return;
        }
        if (failEmpty) {
            sb.append("            --- Method removed in failing branch ---\n");
            indentLines(sb, passingBody, 12);
            return;
        }

        sb.append("            --- Body diff (passing vs failing) ---\n");

        String[] passLines = passingBody.split("\n", -1);
        String[] failLines = failingBody.split("\n", -1);

        int maxLen = Math.max(passLines.length, failLines.length);
        boolean hasDifferences = false;

        for (int i = 0; i < maxLen; i++) {
            String p = i < passLines.length ? passLines[i] : null;
            String f = i < failLines.length ? failLines[i] : null;

            if (Objects.equals(p, f)) {
                sb.append("             ").append(p).append("\n");
            } else {
                hasDifferences = true;
                if (p != null) {
                    sb.append("          -  ").append(p).append("\n");
                }
                if (f != null) {
                    sb.append("          +  ").append(f).append("\n");
                }
            }
        }

        if (!hasDifferences) {
            sb.append("             (identical structure, whitespace only)\n");
        }
    }

    private void indentLines(StringBuilder sb, String text, int indent) {
        for (String line : text.split("\n", -1)) {
            sb.append(" ".repeat(indent)).append(line).append("\n");
        }
    }

    public int calculateConfidence(AnalysisResult result) {
        Objects.requireNonNull(result, "result must not be null");

        if (result.totalChangedMethods() == 0) {
            return 0;
        }

        int score = 0;

        if (result.breakingMethodChanged()) {
            score = 90;
        }

        long callGraphChanged = result.callGraphChanges().stream()
                .filter(ChangedMethod::changed)
                .count();

        if (callGraphChanged > 0) {
            score = Math.max(score, 70);
            score += (int) Math.min(callGraphChanged * 5, 15);
        }

        return Math.min(score, 99);
    }

    public String confidenceLabel(int score) {
        if (score >= 90) return "VERY HIGH";
        if (score >= 75) return "HIGH";
        if (score >= 50) return "MEDIUM";
        if (score >= 25) return "LOW";
        return "NONE";
    }

    private String separator() {
        return "============================================================\n";
    }
}
