package com.ebt.ebt_backendd.domain.exception;

public class AuthenticationException extends RuntimeException {
    
    public AuthenticationException(String message) {
        super(message);
    }
    
    public AuthenticationException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public static AuthenticationException invalidCredentials() {
        return new AuthenticationException("Invalid username or password");
    }
    
    public static AuthenticationException accountLocked() {
        return new AuthenticationException("Account is locked due to multiple failed login attempts");
    }
    
    public static AuthenticationException accountInactive() {
        return new AuthenticationException("Account is not active");
    }
    
    public static AuthenticationException emailNotVerified() {
        return new AuthenticationException("Email address not verified");
    }
    
    public static AuthenticationException invalidToken() {
        return new AuthenticationException("Invalid or expired authentication token");
    }
}
