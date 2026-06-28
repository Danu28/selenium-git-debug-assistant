package com.seleniumgitdebugassistant.model;

import java.util.Objects;

public record MethodCall(
        String scope,
        String methodName,
        int lineNumber) {

    public MethodCall {
        Objects.requireNonNull(methodName, "methodName must not be null");
    }
}
