package com.seleniumgitdebugassistant.git;

import java.util.Objects;

public record GitChangedFile(
        String oldPath,
        String newPath,
        GitChangeType changeType) {

    public GitChangedFile {
        Objects.requireNonNull(changeType, "changeType must not be null");
    }

    public String displayPath() {
        if (changeType == GitChangeType.DELETE) {
            return oldPath;
        }
        if (changeType == GitChangeType.ADD) {
            return newPath;
        }
        return newPath != null ? newPath : oldPath;
    }
}
