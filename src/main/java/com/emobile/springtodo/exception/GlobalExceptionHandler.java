package com.emobile.springtodo.exception;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(TodoException.class)
    public ResponseEntity<AppError> todoException(TodoException ex)
    {
        return new ResponseEntity<>(new AppError(HttpStatus.NOT_FOUND.value(),ex.getMessage()),HttpStatus.BAD_REQUEST);
    }

}
