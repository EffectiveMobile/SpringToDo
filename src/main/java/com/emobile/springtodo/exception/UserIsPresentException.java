package com.emobile.springtodo.exception;

public class UserIsPresentException extends RuntimeException{
    public UserIsPresentException(String userName) {
       super(userName + " user is present");
    }
}
