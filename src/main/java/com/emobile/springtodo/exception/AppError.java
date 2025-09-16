package com.emobile.springtodo.exception;


public record AppError(int status, String message, Object details) {
    public AppError(int status, String message) {
        this(status, message, null);
    }
}
