package com.ebt.ebt_backendd.presentation.controller;

import com.ebt.ebt_backendd.application.service.UserApplicationService;
import com.ebt.ebt_backendd.domain.model.User;
import com.ebt.ebt_backendd.presentation.dto.UserResponseDTO;
import com.ebt.ebt_backendd.presentation.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserApplicationService userService;
    private final UserMapper userMapper;

    @PostMapping("/{userId}/approve")
    @PreAuthorize("hasRole('CARRIER')")
    public ResponseEntity<UserResponseDTO> approveShipper(@PathVariable Long userId) {
        User approvedUser = userService.approveUser(userId);
        return ResponseEntity.ok(userMapper.toResponseDTO(approvedUser));
    }

    @GetMapping("/pending-shippers")
    @PreAuthorize("hasRole('CARRIER')")
    public ResponseEntity<List<UserResponseDTO>> getPendingShippers() {
        List<User> pendingShippers = userService.getPendingShippers();
        return ResponseEntity.ok(pendingShippers.stream()
                .map(userMapper::toResponseDTO)
                .collect(java.util.stream.Collectors.toList()));
    }
}