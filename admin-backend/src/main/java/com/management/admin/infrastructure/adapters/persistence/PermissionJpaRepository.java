package com.management.admin.infrastructure.adapters.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PermissionJpaRepository extends JpaRepository<PermissionJpaEntity, Long> {
    Optional<PermissionJpaEntity> findByName(String name);
    
    List<PermissionJpaEntity> findByResource(String resource);
    
    List<PermissionJpaEntity> findByResourceAndAction(String resource, String action);
    
    boolean existsByName(String name);
}