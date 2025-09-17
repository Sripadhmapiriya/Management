package com.management.admin.application.usecases;

import com.management.admin.application.ports.JwtTokenProvider;
import com.management.admin.application.ports.PasswordEncoder;
import com.management.admin.domain.entities.User;
import com.management.admin.domain.repositories.UserRepository;

import java.util.Optional;

public class AuthenticateUserUseCase {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthenticateUserUseCase(UserRepository userRepository, 
                                 PasswordEncoder passwordEncoder,
                                 JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public AuthenticationResult execute(String username, String password) {
        Optional<User> userOptional = userRepository.findByUsername(username);
        
        if (!userOptional.isPresent()) {
            return AuthenticationResult.failure("Invalid username or password");
        }

        User user = userOptional.get();
        
        if (!user.isEnabled()) {
            return AuthenticationResult.failure("User account is disabled");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            return AuthenticationResult.failure("Invalid username or password");
        }

        String token = jwtTokenProvider.generateToken(user.getUsername());
        return AuthenticationResult.success(token, user);
    }

    public static class AuthenticationResult {
        private final boolean success;
        private final String message;
        private final String token;
        private final User user;

        private AuthenticationResult(boolean success, String message, String token, User user) {
            this.success = success;
            this.message = message;
            this.token = token;
            this.user = user;
        }

        public static AuthenticationResult success(String token, User user) {
            return new AuthenticationResult(true, "Authentication successful", token, user);
        }

        public static AuthenticationResult failure(String message) {
            return new AuthenticationResult(false, message, null, null);
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public String getToken() {
            return token;
        }

        public User getUser() {
            return user;
        }
    }
}