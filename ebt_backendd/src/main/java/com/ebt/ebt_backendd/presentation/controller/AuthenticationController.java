package com.ebt.ebt_backendd.presentation.controller;

import com.ebt.ebt_backendd.application.service.AuthenticationApplicationService;
import com.ebt.ebt_backendd.domain.model.User;
import com.ebt.ebt_backendd.infrastructure.service.RefreshTokenService;
import com.ebt.ebt_backendd.presentation.dto.LoginRequestDTO;
import com.ebt.ebt_backendd.presentation.dto.LoginResponseDTO;
import com.ebt.ebt_backendd.presentation.dto.LoginResponseDTO.UserInfoDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationApplicationService authenticationService;
    private final RefreshTokenService refreshTokenService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO loginRequest) {
        log.info("User login attempt: {}", loginRequest.getUsername());
        String token = authenticationService.authenticateUser(loginRequest.getUsername(), loginRequest.getPassword());
        
        // Get current user for response
        User currentUser = authenticationService.getCurrentUser();
        
        // Generate refresh token
        String refreshToken = refreshTokenService.createRefreshToken(currentUser).getToken();
        
        LoginResponseDTO response = LoginResponseDTO.builder()
                .accessToken(token)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(3600L)
                .issuedAt(java.time.LocalDateTime.now())
                .expiresAt(java.time.LocalDateTime.now().plusHours(1))
                .user(buildUserInfo(currentUser))
                .build();
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponseDTO> refreshToken(@RequestParam String refreshToken) {
        log.info("Token refresh attempt");
        String newToken = authenticationService.refreshToken(refreshToken);
        
        // Get user from the refresh token to generate a new refresh token
        var refreshTokenEntity = refreshTokenService.findByToken(refreshToken);
        User user = refreshTokenEntity.getUser();
        
        // Generate new refresh token
        String newRefreshToken = refreshTokenService.createRefreshToken(user).getToken();
        
        // Revoke the old refresh token
        refreshTokenService.revokeRefreshToken(refreshToken);
        
        LoginResponseDTO response = LoginResponseDTO.builder()
                .accessToken(newToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .expiresIn(3600L)
                .issuedAt(java.time.LocalDateTime.now())
                .expiresAt(java.time.LocalDateTime.now().plusHours(1))
                .user(buildUserInfo(user))
                .build();
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestParam String token) {
        log.info("User logout");
        authenticationService.logout(token);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/me")
    public ResponseEntity<UserInfoDTO> getCurrentUser() {
        log.info("Getting current user info");
        var currentUser = authenticationService.getCurrentUser();
        return ResponseEntity.ok(buildUserInfo(currentUser));
    }

    @GetMapping("/check")
    public ResponseEntity<Boolean> isAuthenticated() {
        log.info("Checking authentication status");
        boolean isAuthenticated = authenticationService.isAuthenticated();
        return ResponseEntity.ok(isAuthenticated);
    }

    @GetMapping("/check/role/{roleName}")
    public ResponseEntity<Boolean> hasRole(@PathVariable String roleName) {
        log.info("Checking if user has role: {}", roleName);
        boolean hasRole = authenticationService.hasRole(roleName);
        return ResponseEntity.ok(hasRole);
    }

    @GetMapping("/check/permission/{permissionName}")
    public ResponseEntity<Boolean> hasPermission(@PathVariable String permissionName) {
        log.info("Checking if user has permission: {}", permissionName);
        boolean hasPermission = authenticationService.hasPermission(permissionName);
        return ResponseEntity.ok(hasPermission);
    }
    
    private UserInfoDTO buildUserInfo(User user) {
        return UserInfoDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .phone(user.getPhone())
                .status(user.getStatus().toString())
                .companyId(user.getCompany() != null ? user.getCompany().getId() : null)
                .companyName(user.getCompany() != null ? user.getCompany().getName() : null)
                .roles(user.getRoles().stream().map(role -> role.getName()).collect(java.util.stream.Collectors.toSet()))
                .permissions(user.getRoles().stream()
                        .flatMap(role -> role.getPermissions().stream())
                        .map(permission -> permission.getName())
                        .collect(java.util.stream.Collectors.toSet()))
                .build();
    }
}
