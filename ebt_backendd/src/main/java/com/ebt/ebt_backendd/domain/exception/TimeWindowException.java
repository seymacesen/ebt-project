package com.ebt.ebt_backendd.domain.exception;

public class TimeWindowException extends RuntimeException {
    
    public TimeWindowException(String message) {
        super(message);
    }
    
    public TimeWindowException(String message, Throwable cause) {
        super(message, cause);
    }
}
