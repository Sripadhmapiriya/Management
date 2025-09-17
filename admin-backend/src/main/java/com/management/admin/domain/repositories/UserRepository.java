package com.management.admin.domain.repositories;

import com.management.admin.domain.entities.User;
import java.util.List;
import java.util.Optional;

public interface UserRepository {
    User save(User user);
    
    Optional<User> findById(Long id);
    
    Optional<User> findByUsername(String username);
    
    Optional<User> findByEmail(String email);
    
    List<User> findAll();
    
    List<User> findByEnabledTrue();
    
    List<User> findByRoleName(String roleName);
    
    boolean existsByUsername(String username);
    
    boolean existsByEmail(String email);
    
    void deleteById(Long id);
    
    long count();
    
    long countByEnabledTrue();
}