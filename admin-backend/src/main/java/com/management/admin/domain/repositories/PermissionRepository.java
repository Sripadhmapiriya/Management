package com.management.admin.domain.repositories;

import com.management.admin.domain.entities.Permission;
import java.util.List;
import java.util.Optional;

public interface PermissionRepository {
    Permission save(Permission permission);
    
    Optional<Permission> findById(Long id);
    
    Optional<Permission> findByName(String name);
    
    List<Permission> findAll();
    
    List<Permission> findByResource(String resource);
    
    List<Permission> findByResourceAndAction(String resource, String action);
    
    boolean existsByName(String name);
    
    void deleteById(Long id);
    
    long count();
}