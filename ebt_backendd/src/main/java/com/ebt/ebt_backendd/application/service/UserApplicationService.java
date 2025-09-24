package com.ebt.ebt_backendd.application.service;

import com.ebt.ebt_backendd.domain.exception.UserNotFoundException;
import com.ebt.ebt_backendd.domain.model.*;
import com.ebt.ebt_backendd.domain.repository.UserRepository;
import com.ebt.ebt_backendd.domain.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

//import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
//import java.util.Set;
//import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class UserApplicationService implements UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Override
    public User createUser(User user) {
        log.info("Creating new user: {}", user.getUsername());
        
        // Encode password
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        // Set status based on role
        if (user.hasRole("CARRIER")) {
            // Carriers are active by default
            user.setStatus(UserStatus.ACTIVE);
        } else if (user.hasRole("SHIPPER")) {
            // Shippers need approval
            user.setStatus(UserStatus.PENDING);
        } else {
            // Default for other roles (e.g. SUPER_ADMIN)
            user.setStatus(UserStatus.ACTIVE);
        }
        user.setIsEmailVerified(true); // Email verification disabled
        
        // Save user
        User savedUser = userRepository.save(user);
        log.info("User created successfully with ID: {}", savedUser.getId());
        
        return savedUser;
    }
    
    @Override
    public User updateUser(User user) {
        log.info("Updating user: {}", user.getId());
        
        User existingUser = userRepository.findById(user.getId())
                .orElseThrow(() -> UserNotFoundException.withId(user.getId()));
        
        // Update fields
        existingUser.setFirstName(user.getFirstName());
        existingUser.setLastName(user.getLastName());
        existingUser.setPhone(user.getPhone());
        existingUser.setRoles(user.getRoles());
        
        // Update password if provided
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            existingUser.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        
        User updatedUser = userRepository.save(existingUser);
        log.info("User updated successfully: {}", updatedUser.getId());
        
        return updatedUser;
    }
    
    @Override
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }
    
    @Override
    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    
    @Override
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }
    
    public User approveUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Check if user is a SHIPPER and in PENDING status
        if (!user.hasRole("SHIPPER") || user.getStatus() != UserStatus.PENDING) {
            throw new RuntimeException("Only pending shipper users can be approved");
        }

        user.setStatus(UserStatus.ACTIVE);
        return userRepository.save(user);
    }

    public List<User> getPendingShippers() {
        return userRepository.findByStatusAndRoles_Name(UserStatus.PENDING, "SHIPPER");
    }

    @Override
    public List<User> getUsersByCompanyId(Long companyId) {
        return userRepository.findByCompanyId(companyId);
    }
    
    @Override
    public List<User> getUsersByStatus(UserStatus status) {
        return userRepository.findByStatus(status);
    }
    
    @Override
    public List<User> getUsersByRoleName(String roleName) {
                   return userRepository.findByRoleName(roleName);
       }

       @Override
       public List<User> getAllUsers() {
           log.info("Getting all users");
           return userRepository.findAll();
       }
    
    @Override
    public User activateUser(Long userId) {
        log.info("Activating user: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> UserNotFoundException.withId(userId));
        
        user.activateAccount();
        User activatedUser = userRepository.save(user);
        log.info("User activated successfully: {}", activatedUser.getId());
        
        return activatedUser;
    }
    
    @Override
    public User deactivateUser(Long userId) {
        log.info("Deactivating user: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> UserNotFoundException.withId(userId));
        
        user.deactivateAccount();
        User deactivatedUser = userRepository.save(user);
        log.info("User deactivated successfully: {}", deactivatedUser.getId());
        
        return deactivatedUser;
    }
    
    @Override
    public User suspendUser(Long userId) {
        log.info("Suspending user: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> UserNotFoundException.withId(userId));
        
        user.suspendAccount();
        User suspendedUser = userRepository.save(user);
        log.info("User suspended successfully: {}", suspendedUser.getId());
        
        return suspendedUser;
    }
    
    @Override
    public User unlockUser(Long userId) {
        log.info("Unlocking user: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> UserNotFoundException.withId(userId));
        
        user.resetFailedLoginAttempts();
        User unlockedUser = userRepository.save(user);
        log.info("User unlocked successfully: {}", unlockedUser.getId());
        
        return unlockedUser;
    }
    
    @Override
    public void deleteUser(Long userId) {
        log.info("Deleting user: {}", userId);
        
        if (!userRepository.existsById(userId)) {
            throw UserNotFoundException.withId(userId);
        }
        
        userRepository.deleteById(userId);
        log.info("User deleted successfully: {}", userId);
    }
    
    @Override
    public boolean isUsernameAvailable(String username) {
        return !userRepository.existsByUsername(username);
    }
    
    @Override
    public boolean isEmailAvailable(String email) {
        return !userRepository.existsByEmail(email);
    }
    
    @Override
    public User recordLogin(String username) {
        log.info("Recording login for user: {}", username);
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> UserNotFoundException.withUsername(username));
        
        user.recordLogin();
        User updatedUser = userRepository.save(user);
        log.info("Login recorded successfully for user: {}", username);
        
        return updatedUser;
    }
    
    @Override
    public User incrementFailedLoginAttempts(String username) {
        log.info("Incrementing failed login attempts for user: {}", username);
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> UserNotFoundException.withUsername(username));
        
        user.incrementFailedLoginAttempts();
        User updatedUser = userRepository.save(user);
        log.info("Failed login attempts incremented for user: {}", username);
        
        return updatedUser;
    }
}
