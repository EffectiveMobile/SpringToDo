package com.emobile.springtodo.exception;

public class TodoNotFoundException extends RuntimeException{
    public TodoNotFoundException(String title) {
        super(title + " not found");
    }
}
