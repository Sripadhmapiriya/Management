package com.management.admin.infrastructure.config;

import com.management.admin.infrastructure.adapters.persistence.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserJpaRepository userRepository;
    private final RoleJpaRepository roleRepository;
    private final PermissionJpaRepository permissionRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public DataInitializer(UserJpaRepository userRepository,
                          RoleJpaRepository roleRepository,
                          PermissionJpaRepository permissionRepository,
                          BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        // Create permissions if they don't exist
        createPermissionsIfNotExist();
        
        // Create roles if they don't exist
        createRolesIfNotExist();
        
        // Create default admin user if not exists
        createDefaultAdminIfNotExists();
    }

    private void createPermissionsIfNotExist() {
        createPermissionIfNotExists("USER_READ", "Read users", "USER", "READ");
        createPermissionIfNotExists("USER_WRITE", "Create/Update users", "USER", "WRITE");
        createPermissionIfNotExists("USER_DELETE", "Delete users", "USER", "DELETE");
        createPermissionIfNotExists("ROLE_READ", "Read roles", "ROLE", "READ");
        createPermissionIfNotExists("ROLE_WRITE", "Create/Update roles", "ROLE", "WRITE");
        createPermissionIfNotExists("DASHBOARD_READ", "Read dashboard", "DASHBOARD", "READ");
    }

    private void createPermissionIfNotExists(String name, String description, String resource, String action) {
        if (!permissionRepository.existsByName(name)) {
            PermissionJpaEntity permission = new PermissionJpaEntity();
            permission.setName(name);
            permission.setDescription(description);
            permission.setResource(resource);
            permission.setAction(action);
            permission.setCreatedAt(LocalDateTime.now());
            permission.setUpdatedAt(LocalDateTime.now());
            permissionRepository.save(permission);
        }
    }

    private void createRolesIfNotExist() {
        // Create ADMIN role with all permissions
        if (!roleRepository.existsByName("ADMIN")) {
            RoleJpaEntity adminRole = new RoleJpaEntity();
            adminRole.setName("ADMIN");
            adminRole.setDescription("Administrator with full access");
            adminRole.setCreatedAt(LocalDateTime.now());
            adminRole.setUpdatedAt(LocalDateTime.now());
            
            Set<PermissionJpaEntity> adminPermissions = new HashSet<>(permissionRepository.findAll());
            adminRole.setPermissions(adminPermissions);
            
            roleRepository.save(adminRole);
        }

        // Create USER role with limited permissions
        if (!roleRepository.existsByName("USER")) {
            RoleJpaEntity userRole = new RoleJpaEntity();
            userRole.setName("USER");
            userRole.setDescription("Regular user with limited access");
            userRole.setCreatedAt(LocalDateTime.now());
            userRole.setUpdatedAt(LocalDateTime.now());
            
            Set<PermissionJpaEntity> userPermissions = new HashSet<>();
            permissionRepository.findByName("USER_READ").ifPresent(userPermissions::add);
            permissionRepository.findByName("DASHBOARD_READ").ifPresent(userPermissions::add);
            userRole.setPermissions(userPermissions);
            
            roleRepository.save(userRole);
        }
    }

    private void createDefaultAdminIfNotExists() {
        if (!userRepository.existsByUsername("admin")) {
            RoleJpaEntity adminRole = roleRepository.findByName("ADMIN").orElse(null);
            if (adminRole != null) {
                UserJpaEntity admin = new UserJpaEntity();
                admin.setUsername("admin");
                admin.setEmail("admin@management.com");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setFirstName("System");
                admin.setLastName("Administrator");
                admin.setEnabled(true);
                admin.setRole(adminRole);
                admin.setCreatedAt(LocalDateTime.now());
                admin.setUpdatedAt(LocalDateTime.now());
                
                userRepository.save(admin);
                System.out.println("Default admin user created:");
                System.out.println("Username: admin");
                System.out.println("Password: admin123");
            }
        }
    }
}