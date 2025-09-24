package com.ebt.ebt_backendd.domain.service;

import com.ebt.ebt_backendd.domain.model.User;
import com.ebt.ebt_backendd.domain.model.UserStatus;

import java.util.List;
import java.util.Optional;

public interface UserService {
    
    User createUser(User user);
    
    User updateUser(User user);
    
    Optional<User> getUserById(Long id);
    
    Optional<User> getUserByUsername(String username);
    
    Optional<User> getUserByEmail(String email);
    
    List<User> getUsersByCompanyId(Long companyId);
    
    List<User> getUsersByStatus(UserStatus status);
    
               List<User> getUsersByRoleName(String roleName);

           List<User> getAllUsers();

           User activateUser(Long userId);
    
    User deactivateUser(Long userId);
    
    User suspendUser(Long userId);
    
    User unlockUser(Long userId);
    
    void deleteUser(Long userId);
    
    boolean isUsernameAvailable(String username);
    
    boolean isEmailAvailable(String email);
    
    User recordLogin(String username);
    
    User incrementFailedLoginAttempts(String username);
}
