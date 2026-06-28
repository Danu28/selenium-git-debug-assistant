package com.seleniumgitdebugassistant.git;

import java.util.Objects;

public record GitChangedFile(
        String oldPath,
        String newPath,
        GitChangeType changeType) {

    public GitChangedFile {
        Objects.requireNonNull(newPath, "newPath must not be null");
        Objects.requireNonNull(changeType, "changeType must not be null");
    }

    public String displayPath() {
        if (changeType == GitChangeType.DELETE && oldPath != null) {
            return oldPath;
        }
        return newPath;
    }
}
