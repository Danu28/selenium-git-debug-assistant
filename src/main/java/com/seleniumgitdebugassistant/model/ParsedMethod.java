package com.seleniumgitdebugassistant.model;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

public record ParsedMethod(
        String className,
        String methodName,
        List<MethodCall> calls) {

    public ParsedMethod {
        Objects.requireNonNull(className, "className must not be null");
        Objects.requireNonNull(methodName, "methodName must not be null");
        Objects.requireNonNull(calls, "calls must not be null");
    }

    public static ParsedMethod empty(String className, String methodName) {
        return new ParsedMethod(className, methodName, Collections.emptyList());
    }
}
