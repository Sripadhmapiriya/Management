package com.management.admin.infrastructure.adapters.persistence;

import com.management.admin.domain.entities.User;
import com.management.admin.domain.entities.Role;
import com.management.admin.domain.entities.Permission;
import com.management.admin.domain.repositories.UserRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.Set;
import java.util.HashSet;

@Component
public class UserRepositoryAdapter implements UserRepository {
    private final UserJpaRepository userJpaRepository;

    public UserRepositoryAdapter(UserJpaRepository userJpaRepository) {
        this.userJpaRepository = userJpaRepository;
    }

    @Override
    public User save(User user) {
        UserJpaEntity entity = convertToEntity(user);
        UserJpaEntity savedEntity = userJpaRepository.save(entity);
        return convertToDomain(savedEntity);
    }

    @Override
    public Optional<User> findById(Long id) {
        return userJpaRepository.findById(id)
                .map(this::convertToDomain);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return userJpaRepository.findByUsername(username)
                .map(this::convertToDomain);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return userJpaRepository.findByEmail(email)
                .map(this::convertToDomain);
    }

    @Override
    public List<User> findAll() {
        return userJpaRepository.findAll().stream()
                .map(this::convertToDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<User> findByEnabledTrue() {
        return userJpaRepository.findByEnabledTrue().stream()
                .map(this::convertToDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<User> findByRoleName(String roleName) {
        return userJpaRepository.findByRoleName(roleName).stream()
                .map(this::convertToDomain)
                .collect(Collectors.toList());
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
    public void deleteById(Long id) {
        userJpaRepository.deleteById(id);
    }

    @Override
    public long count() {
        return userJpaRepository.count();
    }

    @Override
    public long countByEnabledTrue() {
        return userJpaRepository.countByEnabledTrue();
    }

    private User convertToDomain(UserJpaEntity entity) {
        User user = new User();
        user.setId(entity.getId());
        user.setUsername(entity.getUsername());
        user.setEmail(entity.getEmail());
        user.setPassword(entity.getPassword());
        user.setFirstName(entity.getFirstName());
        user.setLastName(entity.getLastName());
        user.setEnabled(entity.isEnabled());
        user.setCreatedAt(entity.getCreatedAt());
        user.setUpdatedAt(entity.getUpdatedAt());
        
        if (entity.getRole() != null) {
            user.setRole(convertRoleToDomain(entity.getRole()));
        }
        
        return user;
    }

    private UserJpaEntity convertToEntity(User user) {
        UserJpaEntity entity = new UserJpaEntity();
        entity.setId(user.getId());
        entity.setUsername(user.getUsername());
        entity.setEmail(user.getEmail());
        entity.setPassword(user.getPassword());
        entity.setFirstName(user.getFirstName());
        entity.setLastName(user.getLastName());
        entity.setEnabled(user.isEnabled());
        entity.setCreatedAt(user.getCreatedAt());
        entity.setUpdatedAt(user.getUpdatedAt());
        
        if (user.getRole() != null) {
            entity.setRole(convertRoleToEntity(user.getRole()));
        }
        
        return entity;
    }

    private Role convertRoleToDomain(RoleJpaEntity entity) {
        Role role = new Role();
        role.setId(entity.getId());
        role.setName(entity.getName());
        role.setDescription(entity.getDescription());
        role.setCreatedAt(entity.getCreatedAt());
        role.setUpdatedAt(entity.getUpdatedAt());
        
        Set<Permission> permissions = new HashSet<>();
        for (PermissionJpaEntity permEntity : entity.getPermissions()) {
            Permission permission = new Permission();
            permission.setId(permEntity.getId());
            permission.setName(permEntity.getName());
            permission.setDescription(permEntity.getDescription());
            permission.setResource(permEntity.getResource());
            permission.setAction(permEntity.getAction());
            permission.setCreatedAt(permEntity.getCreatedAt());
            permission.setUpdatedAt(permEntity.getUpdatedAt());
            permissions.add(permission);
        }
        role.setPermissions(permissions);
        
        return role;
    }

    private RoleJpaEntity convertRoleToEntity(Role role) {
        RoleJpaEntity entity = new RoleJpaEntity();
        entity.setId(role.getId());
        entity.setName(role.getName());
        entity.setDescription(role.getDescription());
        entity.setCreatedAt(role.getCreatedAt());
        entity.setUpdatedAt(role.getUpdatedAt());
        
        Set<PermissionJpaEntity> permissions = new HashSet<>();
        for (Permission permission : role.getPermissions()) {
            PermissionJpaEntity permEntity = new PermissionJpaEntity();
            permEntity.setId(permission.getId());
            permEntity.setName(permission.getName());
            permEntity.setDescription(permission.getDescription());
            permEntity.setResource(permission.getResource());
            permEntity.setAction(permission.getAction());
            permEntity.setCreatedAt(permission.getCreatedAt());
            permEntity.setUpdatedAt(permission.getUpdatedAt());
            permissions.add(permEntity);
        }
        entity.setPermissions(permissions);
        
        return entity;
    }
}