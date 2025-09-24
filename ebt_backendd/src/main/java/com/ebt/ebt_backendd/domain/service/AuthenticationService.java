package com.ebt.ebt_backendd.domain.service;

import com.ebt.ebt_backendd.domain.model.User;

public interface AuthenticationService {
    
    String authenticateUser(String username, String password);
    
    String refreshToken(String refreshToken);
    
    void logout(String token);
    
    User getCurrentUser();
    
    boolean isAuthenticated();
    
    boolean hasRole(String roleName);
    
    boolean hasPermission(String permissionName);
    
    void validateToken(String token);
}
