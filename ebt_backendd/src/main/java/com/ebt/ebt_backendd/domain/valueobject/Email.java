package com.ebt.ebt_backendd.domain.valueobject;

import lombok.Value;

import java.util.regex.Pattern;

@Value
public class Email {
    String value;
    
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    
    public Email(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be null or empty");
        }
        
        if (!EMAIL_PATTERN.matcher(value.trim()).matches()) {
            throw new IllegalArgumentException("Invalid email format: " + value);
        }
        
        this.value = value.trim().toLowerCase();
    }
    
    @Override
    public String toString() {
        return value;
    }
}
