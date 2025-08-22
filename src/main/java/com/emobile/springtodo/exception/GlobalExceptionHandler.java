package com.emobile.springtodo.exception;

import com.emobile.springtodo.dto.response.ErrorResponse;
import com.emobile.springtodo.exception.exceptions.NotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleMethodArgumentNotValidException(MethodArgumentNotValidException e,
                                                               HttpServletRequest req) {
        return buildErrorResponse(e, req, HttpStatus.BAD_REQUEST, "Validation Failed");
    }

    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorResponse handleRuntimeException(RuntimeException e, HttpServletRequest req) {
        return buildErrorResponse(e, req, HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error");
    }

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleNotFoundException(NotFoundException e, HttpServletRequest req) {
        return buildErrorResponse(e, req, HttpStatus.NOT_FOUND, "Not Found");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleIllegalArgumentException(IllegalArgumentException e, HttpServletRequest req) {
        return buildErrorResponse(e, req, HttpStatus.BAD_REQUEST, "Illegal argument Exception");
    }

    private ErrorResponse buildErrorResponse(Throwable e, HttpServletRequest req, HttpStatus status, String error) {
        return ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .url(req.getRequestURI())
                .message(e.getMessage())
                .status(status.value())
                .error(error)
                .build();
    }

}