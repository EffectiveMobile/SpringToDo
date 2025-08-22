package com.emobile.springtodo.exception;


public class DatabaseUnavailableException extends RuntimeException {

    private static final String DEFAULT_MESSAGE = "Database is unavailable";

    public DatabaseUnavailableException() {
        super(DEFAULT_MESSAGE);
    }

    public DatabaseUnavailableException(String message) {
        super(message);
    }

    public DatabaseUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }

    public DatabaseUnavailableException(Throwable cause) {
        super(DEFAULT_MESSAGE, cause);
    }
}

