package com.learn.exception;

public class StudentParseException extends RuntimeException {
    public StudentParseException(String message) {
        super(message);
    }

    public StudentParseException(String message, Throwable cause) {
        super(message, cause);
    }
}