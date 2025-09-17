package com.management.admin.application.usecases;

import com.management.admin.application.ports.PasswordEncoder;
import com.management.admin.domain.entities.Role;
import com.management.admin.domain.entities.User;
import com.management.admin.domain.repositories.RoleRepository;
import com.management.admin.domain.repositories.UserRepository;

import java.util.Optional;

public class CreateUserUseCase {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public CreateUserUseCase(UserRepository userRepository, 
                           RoleRepository roleRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public CreateUserResult execute(CreateUserCommand command) {
        // Validate username uniqueness
        if (userRepository.existsByUsername(command.getUsername())) {
            return CreateUserResult.failure("Username already exists");
        }

        // Validate email uniqueness
        if (userRepository.existsByEmail(command.getEmail())) {
            return CreateUserResult.failure("Email already exists");
        }

        // Find role
        Optional<Role> roleOptional = roleRepository.findByName(command.getRoleName());
        if (!roleOptional.isPresent()) {
            return CreateUserResult.failure("Role not found: " + command.getRoleName());
        }

        // Encode password
        String encodedPassword = passwordEncoder.encode(command.getPassword());

        // Create user
        User user = new User(
            command.getUsername(),
            command.getEmail(),
            encodedPassword,
            command.getFirstName(),
            command.getLastName(),
            roleOptional.get()
        );

        User savedUser = userRepository.save(user);
        return CreateUserResult.success(savedUser);
    }

    public static class CreateUserCommand {
        private final String username;
        private final String email;
        private final String password;
        private final String firstName;
        private final String lastName;
        private final String roleName;

        public CreateUserCommand(String username, String email, String password, 
                               String firstName, String lastName, String roleName) {
            this.username = username;
            this.email = email;
            this.password = password;
            this.firstName = firstName;
            this.lastName = lastName;
            this.roleName = roleName;
        }

        public String getUsername() { return username; }
        public String getEmail() { return email; }
        public String getPassword() { return password; }
        public String getFirstName() { return firstName; }
        public String getLastName() { return lastName; }
        public String getRoleName() { return roleName; }
    }

    public static class CreateUserResult {
        private final boolean success;
        private final String message;
        private final User user;

        private CreateUserResult(boolean success, String message, User user) {
            this.success = success;
            this.message = message;
            this.user = user;
        }

        public static CreateUserResult success(User user) {
            return new CreateUserResult(true, "User created successfully", user);
        }

        public static CreateUserResult failure(String message) {
            return new CreateUserResult(false, message, null);
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public User getUser() { return user; }
    }
}