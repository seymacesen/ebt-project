package com.ebt.ebt_backendd.application.service;

import com.ebt.ebt_backendd.domain.exception.AuthenticationException;
import com.ebt.ebt_backendd.domain.exception.UserNotFoundException;
import com.ebt.ebt_backendd.domain.model.User;
import com.ebt.ebt_backendd.domain.model.RefreshToken;
import com.ebt.ebt_backendd.domain.service.AuthenticationService;
import com.ebt.ebt_backendd.domain.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.ebt.ebt_backendd.infrastructure.util.JwtService;
import com.ebt.ebt_backendd.infrastructure.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class AuthenticationApplicationService implements AuthenticationService {
    
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    
    @Override
    public String authenticateUser(String username, String password) {
        log.info("Authenticating user: {}", username);
        
        User user = userService.getUserByUsername(username)
                .orElseThrow(AuthenticationException::invalidCredentials);
        
        // Check if account is locked
        if (user.isLocked()) {
            throw AuthenticationException.accountLocked();
        }
        
        // Check if account is active
        if (!user.isActive()) {
            throw AuthenticationException.accountInactive();
        }
        
        // Email verification check removed
        // Verify password
        if (!passwordEncoder.matches(password, user.getPassword())) {
            userService.incrementFailedLoginAttempts(username);
            throw AuthenticationException.invalidCredentials();
        }
        
        // Record successful login
        userService.recordLogin(username);
        
        // Populate SecurityContext so that subsequent calls in the same request
        // (e.g., controller building response) can access the authenticated user
        UsernamePasswordAuthenticationToken authenticationToken =
                new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authenticationToken);

        // Generate JWT token
        String token = generateJwtToken(user);
        
        log.info("User authenticated successfully: {}", username);
        return token;
    }
    
    @Override
    public String refreshToken(String refreshToken) {
        log.info("Refreshing token");
        
        try {
            // Find and validate the refresh token from database
            RefreshToken token = refreshTokenService.findByToken(refreshToken);
            token = refreshTokenService.verifyExpiration(token);
            
            // Get user from the refresh token
            User user = token.getUser();
            
            // Generate new access token
            String newAccessToken = jwtService.generateAccessToken(
                user.getUsername(), 
                user.getId(), 
                user.getEmail()
            );
            
            log.info("Token refreshed successfully for user: {}", user.getUsername());
            return newAccessToken;
            
        } catch (Exception e) {
            log.warn("Token refresh failed: {}", e.getMessage());
            throw AuthenticationException.invalidToken();
        }
    }
    
    @Override
    public void logout(String token) {
        try {
            // Extract user information from token
            String username = jwtService.extractUsername(token);
            Long userId = jwtService.extractUserId(token);
            
            // Revoke all refresh tokens for the user
            refreshTokenService.revokeAllUserTokens(userId);
            
            log.info("User logged out successfully: {}", username);
        } catch (Exception e) {
            log.warn("Error during logout: {}", e.getMessage());
            // Continue with logout even if token validation fails
        }
    }
    
    @Override
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw AuthenticationException.invalidToken();
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof User user) {
            return user;
        }
        if (principal instanceof org.springframework.security.core.userdetails.UserDetails userDetails) {
            String usernameFromDetails = userDetails.getUsername();
            return userService.getUserByUsername(usernameFromDetails)
                    .orElseThrow(() -> UserNotFoundException.withUsername(usernameFromDetails));
        }

        String username = authentication.getName();
        return userService.getUserByUsername(username)
                .orElseThrow(() -> UserNotFoundException.withUsername(username));
    }
    
    @Override
    public boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.isAuthenticated();
    }
    
    @Override
    public boolean hasRole(String roleName) {
        User currentUser = getCurrentUser();
        return currentUser.hasRole(roleName);
    }
    
    @Override
    public boolean hasPermission(String permissionName) {
        User currentUser = getCurrentUser();
        return currentUser.hasPermission(permissionName);
    }
    
    @Override
    public void validateToken(String token) {
        if (!jwtService.validateToken(token)) {
            throw AuthenticationException.invalidToken();
        }
    }
    
    private String generateJwtToken(User user) {
        return jwtService.generateAccessToken(
            user.getUsername(), 
            user.getId(), 
            user.getEmail()
        );
    }
}
