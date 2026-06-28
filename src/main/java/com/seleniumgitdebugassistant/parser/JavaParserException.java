package com.seleniumgitdebugassistant.parser;

import com.seleniumgitdebugassistant.exception.ApplicationException;

public class JavaParserException extends ApplicationException {

    public JavaParserException(String message) {
        super(message);
    }

    public JavaParserException(String message, Throwable cause) {
        super(message, cause);
    }
}
