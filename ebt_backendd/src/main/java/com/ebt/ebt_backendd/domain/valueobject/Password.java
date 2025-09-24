package com.ebt.ebt_backendd.domain.valueobject;

import lombok.Value;

import java.util.regex.Pattern;

@Value
public class Password {
    String value;
    
    private static final Pattern PASSWORD_PATTERN = 
        Pattern.compile("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}$");
    
    public Password(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        
        if (value.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters long");
        }
        
        if (!PASSWORD_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException("Password must contain at least one digit, one lowercase letter, one uppercase letter, and one special character");
        }
        
        this.value = value;
    }
    
    @Override
    public String toString() {
        return value;
    }
}
