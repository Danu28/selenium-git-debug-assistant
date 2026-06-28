package com.seleniumgitdebugassistant.cli;

import com.seleniumgitdebugassistant.model.AnalysisRequest;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

final class InputValidator {

    private static final Pattern QUALIFIED_METHOD_PATTERN = Pattern.compile(
            "[A-Za-z_$][A-Za-z\\d_$]*(\\.[A-Za-z_$][A-Za-z\\d_$]*)+");

    InputValidationResult validate(AnalysisRequest request) {
        List<String> errors = new ArrayList<>();
        validateRepository(request.repositoryPath(), errors);
        validateBranch("Passing branch", request.passingBranch(), errors);
        validateBranch("Failing branch", request.failingBranch(), errors);
        validateBranchPair(request.passingBranch(), request.failingBranch(), errors);
        validateBreakingMethod(request.breakingMethod(), errors);

        if (errors.isEmpty()) {
            return InputValidationResult.valid();
        }
        return InputValidationResult.invalid(errors);
    }

    private void validateRepository(Path repositoryPath, List<String> errors) {
        if (repositoryPath == null) {
            errors.add("Repository path is required.");
            return;
        }

        if (!Files.exists(repositoryPath)) {
            errors.add("Repository path does not exist: " + repositoryPath);
            return;
        }

        if (!Files.isDirectory(repositoryPath)) {
            errors.add("Repository path must be a directory: " + repositoryPath);
            return;
        }

        if (!Files.exists(repositoryPath.resolve(".git"))) {
            errors.add("Repository path must point to a Git working tree: " + repositoryPath);
        }
    }

    private void validateBranch(String label, String branch, List<String> errors) {
        if (branch == null || branch.isBlank()) {
            errors.add(label + " is required.");
            return;
        }

        if (!branch.equals(branch.trim())) {
            errors.add(label + " must not start or end with whitespace.");
        }
    }

    private void validateBranchPair(String passingBranch, String failingBranch, List<String> errors) {
        if (passingBranch != null
                && failingBranch != null
                && passingBranch.trim().equals(failingBranch.trim())) {
            errors.add("Passing branch and failing branch must be different.");
        }
    }

    private void validateBreakingMethod(String breakingMethod, List<String> errors) {
        if (breakingMethod == null || breakingMethod.isBlank()) {
            errors.add("Breaking method is required.");
            return;
        }

        if (!breakingMethod.equals(breakingMethod.trim())) {
            errors.add("Breaking method must not start or end with whitespace.");
            return;
        }

        if (!QUALIFIED_METHOD_PATTERN.matcher(breakingMethod).matches()) {
            errors.add("Breaking method must be fully qualified, for example: "
                    + "com.company.tests.LoginTest.loginWithValidUser");
        }
    }
}
