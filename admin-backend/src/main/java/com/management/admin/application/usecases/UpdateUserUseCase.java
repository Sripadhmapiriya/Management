package com.management.admin.application.usecases;

import com.management.admin.domain.entities.User;
import com.management.admin.domain.repositories.UserRepository;

import java.util.Optional;

public class UpdateUserUseCase {
    private final UserRepository userRepository;

    public UpdateUserUseCase(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UpdateUserResult execute(UpdateUserCommand command) {
        Optional<User> userOptional = userRepository.findById(command.getUserId());
        
        if (!userOptional.isPresent()) {
            return UpdateUserResult.failure("User not found");
        }

        User user = userOptional.get();
        
        // Update profile
        user.updateProfile(command.getFirstName(), command.getLastName(), command.getEmail());
        
        User savedUser = userRepository.save(user);
        return UpdateUserResult.success(savedUser);
    }

    public UpdateUserResult enableUser(Long userId) {
        Optional<User> userOptional = userRepository.findById(userId);
        
        if (!userOptional.isPresent()) {
            return UpdateUserResult.failure("User not found");
        }

        User user = userOptional.get();
        user.enable();
        
        User savedUser = userRepository.save(user);
        return UpdateUserResult.success(savedUser);
    }

    public UpdateUserResult disableUser(Long userId) {
        Optional<User> userOptional = userRepository.findById(userId);
        
        if (!userOptional.isPresent()) {
            return UpdateUserResult.failure("User not found");
        }

        User user = userOptional.get();
        user.disable();
        
        User savedUser = userRepository.save(user);
        return UpdateUserResult.success(savedUser);
    }

    public static class UpdateUserCommand {
        private final Long userId;
        private final String firstName;
        private final String lastName;
        private final String email;

        public UpdateUserCommand(Long userId, String firstName, String lastName, String email) {
            this.userId = userId;
            this.firstName = firstName;
            this.lastName = lastName;
            this.email = email;
        }

        public Long getUserId() { return userId; }
        public String getFirstName() { return firstName; }
        public String getLastName() { return lastName; }
        public String getEmail() { return email; }
    }

    public static class UpdateUserResult {
        private final boolean success;
        private final String message;
        private final User user;

        private UpdateUserResult(boolean success, String message, User user) {
            this.success = success;
            this.message = message;
            this.user = user;
        }

        public static UpdateUserResult success(User user) {
            return new UpdateUserResult(true, "User updated successfully", user);
        }

        public static UpdateUserResult failure(String message) {
            return new UpdateUserResult(false, message, null);
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public User getUser() { return user; }
    }
}