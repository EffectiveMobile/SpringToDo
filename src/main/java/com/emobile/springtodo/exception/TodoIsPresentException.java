package com.emobile.springtodo.exception;

public class TodoIsPresentException extends RuntimeException{
    public TodoIsPresentException(String title) {
        super(title + " is already present");
    }
}
