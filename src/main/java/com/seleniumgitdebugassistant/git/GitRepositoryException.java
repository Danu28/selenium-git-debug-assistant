package com.seleniumgitdebugassistant.git;

import com.seleniumgitdebugassistant.exception.ApplicationException;

public final class GitRepositoryException extends ApplicationException {

    public GitRepositoryException(String message) {
        super(message);
    }

    public GitRepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
