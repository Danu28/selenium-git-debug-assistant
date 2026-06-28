package com.seleniumgitdebugassistant.git;

import java.time.Instant;
import java.util.Objects;

public record GitCommitInfo(
        String id,
        String shortId,
        String authorName,
        String message,
        Instant commitTime) {

    public GitCommitInfo {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(shortId, "shortId must not be null");
        Objects.requireNonNull(authorName, "authorName must not be null");
        Objects.requireNonNull(message, "message must not be null");
        Objects.requireNonNull(commitTime, "commitTime must not be null");
    }
}
