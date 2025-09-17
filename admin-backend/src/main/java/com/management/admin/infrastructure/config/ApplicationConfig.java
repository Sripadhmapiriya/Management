package com.management.admin.infrastructure.config;

import com.management.admin.application.ports.JwtTokenProvider;
import com.management.admin.application.ports.PasswordEncoder;
import com.management.admin.application.usecases.AuthenticateUserUseCase;
import com.management.admin.application.usecases.CreateUserUseCase;
import com.management.admin.application.usecases.GetUsersUseCase;
import com.management.admin.application.usecases.UpdateUserUseCase;
import com.management.admin.domain.repositories.RoleRepository;
import com.management.admin.domain.repositories.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationConfig {

    @Bean
    public AuthenticateUserUseCase authenticateUserUseCase(UserRepository userRepository,
                                                         PasswordEncoder passwordEncoder,
                                                         JwtTokenProvider jwtTokenProvider) {
        return new AuthenticateUserUseCase(userRepository, passwordEncoder, jwtTokenProvider);
    }

    @Bean
    public CreateUserUseCase createUserUseCase(UserRepository userRepository,
                                             RoleRepository roleRepository,
                                             PasswordEncoder passwordEncoder) {
        return new CreateUserUseCase(userRepository, roleRepository, passwordEncoder);
    }

    @Bean
    public GetUsersUseCase getUsersUseCase(UserRepository userRepository) {
        return new GetUsersUseCase(userRepository);
    }

    @Bean
    public UpdateUserUseCase updateUserUseCase(UserRepository userRepository) {
        return new UpdateUserUseCase(userRepository);
    }
}