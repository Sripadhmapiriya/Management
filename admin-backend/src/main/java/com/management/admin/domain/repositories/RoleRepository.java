package com.management.admin.domain.repositories;

import com.management.admin.domain.entities.Role;
import java.util.List;
import java.util.Optional;

public interface RoleRepository {
    Role save(Role role);
    
    Optional<Role> findById(Long id);
    
    Optional<Role> findByName(String name);
    
    List<Role> findAll();
    
    boolean existsByName(String name);
    
    void deleteById(Long id);
    
    long count();
}