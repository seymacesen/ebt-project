package com.ebt.ebt_backendd.infrastructure.repository;

import com.ebt.ebt_backendd.domain.model.User;
import com.ebt.ebt_backendd.domain.model.UserStatus;
import com.ebt.ebt_backendd.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepository {
    
    private final UserJpaRepository userJpaRepository;
    
    @Override
    public User save(User user) {
        return userJpaRepository.save(user);
    }
    
    @Override
    public Optional<User> findById(Long id) {
        return userJpaRepository.findById(id);
    }
    
    @Override
    public Optional<User> findByUsername(String username) {
        return userJpaRepository.findByUsername(username);
    }
    
    @Override
    public Optional<User> findByEmail(String email) {
        return userJpaRepository.findByEmail(email);
    }
    
    @Override
    public List<User> findByCompanyId(Long companyId) {
        return userJpaRepository.findByCompanyId(companyId);
    }
    
    @Override
    public List<User> findByStatus(UserStatus status) {
        return userJpaRepository.findByStatus(status);
    }
    
    @Override
    public List<User> findByRoleName(String roleName) {
        return userJpaRepository.findByRoleName(roleName);
    }
    
    @Override
    public boolean existsByUsername(String username) {
        return userJpaRepository.existsByUsername(username);
    }
    
    @Override
    public boolean existsByEmail(String email) {
        return userJpaRepository.existsByEmail(email);
    }
    
    @Override
    public boolean existsById(Long id) {
        return userJpaRepository.existsById(id);
    }
    
    @Override
    public void deleteById(Long id) {
        userJpaRepository.deleteById(id);
    }
    
    @Override
    public List<User> findAll() {
        return userJpaRepository.findAll();
    }
    
    @Override
    public List<User> findByStatusAndRoles_Name(UserStatus status, String roleName) {
        return userJpaRepository.findByStatusAndRoles_Name(status, roleName);
    }
    
    @Override
    public Optional<User> findByCompanyAndRolesContaining(com.ebt.ebt_backendd.domain.model.Company company, com.ebt.ebt_backendd.domain.model.Role role) {
        return userJpaRepository.findByCompanyAndRolesContaining(company, role);
    }
}
