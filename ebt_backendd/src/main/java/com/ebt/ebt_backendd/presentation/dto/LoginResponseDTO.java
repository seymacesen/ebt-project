package com.ebt.ebt_backendd.presentation.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponseDTO {
    
    private String accessToken;
    
    private String refreshToken;
    
    @Builder.Default
    private String tokenType = "Bearer";
    
    private Long expiresIn;
    
    private LocalDateTime issuedAt;
    
    private LocalDateTime expiresAt;
    
    private UserInfoDTO user;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UserInfoDTO {
        private Long id;
        private String username;
        private String email;
        private String firstName;
        private String lastName;
        private String phone;
        private String status;
        private Long companyId;
        private String companyName;
        private Set<String> roles;
        private Set<String> permissions;
    }
}
