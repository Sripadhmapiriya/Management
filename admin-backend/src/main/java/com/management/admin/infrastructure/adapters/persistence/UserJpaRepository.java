package com.management.admin.infrastructure.adapters.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserJpaRepository extends JpaRepository<UserJpaEntity, Long> {
    Optional<UserJpaEntity> findByUsername(String username);
    
    Optional<UserJpaEntity> findByEmail(String email);
    
    List<UserJpaEntity> findByEnabledTrue();
    
    @Query("SELECT u FROM UserJpaEntity u WHERE u.role.name = :roleName")
    List<UserJpaEntity> findByRoleName(@Param("roleName") String roleName);
    
    boolean existsByUsername(String username);
    
    boolean existsByEmail(String email);
    
    long countByEnabledTrue();
}