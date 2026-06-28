package com.seleniumgitdebugassistant.model;

import java.util.Objects;

public record ChangedMethod(
        String className,
        String methodName,
        String filePath,
        String passingSource,
        String failingSource) {

    public ChangedMethod {
        Objects.requireNonNull(className, "className must not be null");
        Objects.requireNonNull(methodName, "methodName must not be null");
        Objects.requireNonNull(filePath, "filePath must not be null");
        Objects.requireNonNull(passingSource, "passingSource must not be null");
        Objects.requireNonNull(failingSource, "failingSource must not be null");
    }

    public boolean changed() {
        return !passingSource.equals(failingSource);
    }

    public String fullyQualifiedMethod() {
        return className + "." + methodName;
    }
}
