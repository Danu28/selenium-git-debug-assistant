package com.seleniumgitdebugassistant.cli;

import java.util.List;

final class InputValidationResult {

    private final List<String> errors;

    private InputValidationResult(List<String> errors) {
        this.errors = List.copyOf(errors);
    }

    static InputValidationResult valid() {
        return new InputValidationResult(List.of());
    }

    static InputValidationResult invalid(List<String> errors) {
        return new InputValidationResult(errors);
    }

    boolean isValid() {
        return errors.isEmpty();
    }

    List<String> errors() {
        return errors;
    }
}
