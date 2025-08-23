package com.emobile.springtodo.exception;

public class InvalidPaginationParametersException extends RuntimeException {
    
    public InvalidPaginationParametersException(String message) {
        super(message);
    }
    
    public InvalidPaginationParametersException(String message, Throwable cause) {
        super(message, cause);
    }
}
