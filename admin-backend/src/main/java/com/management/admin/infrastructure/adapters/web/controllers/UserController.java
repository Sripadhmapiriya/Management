package com.management.admin.infrastructure.adapters.web.controllers;

import com.management.admin.application.usecases.CreateUserUseCase;
import com.management.admin.application.usecases.GetUsersUseCase;
import com.management.admin.application.usecases.UpdateUserUseCase;
import com.management.admin.domain.entities.User;
import com.management.admin.infrastructure.adapters.web.dto.CreateUserRequestDto;
import com.management.admin.infrastructure.adapters.web.dto.UserResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/users")
@CrossOrigin(origins = "*")
@Tag(name = "User Management", description = "User management endpoints")
@SecurityRequirement(name = "JWT")
public class UserController {
    private final CreateUserUseCase createUserUseCase;
    private final GetUsersUseCase getUsersUseCase;
    private final UpdateUserUseCase updateUserUseCase;

    public UserController(CreateUserUseCase createUserUseCase,
                         GetUsersUseCase getUsersUseCase,
                         UpdateUserUseCase updateUserUseCase) {
        this.createUserUseCase = createUserUseCase;
        this.getUsersUseCase = getUsersUseCase;
        this.updateUserUseCase = updateUserUseCase;
    }

    @GetMapping
    @Operation(summary = "Get all users", description = "Retrieve all users in the system")
    @ApiResponse(responseCode = "200", description = "Users retrieved successfully")
    public ResponseEntity<List<UserResponseDto>> getAllUsers() {
        List<User> users = getUsersUseCase.getAllUsers();
        List<UserResponseDto> userDtos = users.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(userDtos);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID", description = "Retrieve a specific user by their ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "User found"),
        @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<UserResponseDto> getUserById(@Parameter(description = "User ID") @PathVariable Long id) {
        Optional<User> user = getUsersUseCase.getUserById(id);
        if (user.isPresent()) {
            return ResponseEntity.ok(convertToDto(user.get()));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    @Operation(summary = "Create new user", description = "Create a new user in the system (Admin only)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "User created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input or user already exists")
    })
    public ResponseEntity<?> createUser(@Valid @RequestBody CreateUserRequestDto request) {
        CreateUserUseCase.CreateUserCommand command = new CreateUserUseCase.CreateUserCommand(
                request.getUsername(),
                request.getEmail(),
                request.getPassword(),
                request.getFirstName(),
                request.getLastName(),
                request.getRoleName()
        );

        CreateUserUseCase.CreateUserResult result = createUserUseCase.execute(command);

        if (result.isSuccess()) {
            return ResponseEntity.status(HttpStatus.CREATED).body(convertToDto(result.getUser()));
        } else {
            return ResponseEntity.badRequest().body(new ErrorResponse(result.getMessage()));
        }
    }

    @PutMapping("/{id}/enable")
    public ResponseEntity<?> enableUser(@PathVariable Long id) {
        UpdateUserUseCase.UpdateUserResult result = updateUserUseCase.enableUser(id);
        
        if (result.isSuccess()) {
            return ResponseEntity.ok(convertToDto(result.getUser()));
        } else {
            return ResponseEntity.badRequest().body(new ErrorResponse(result.getMessage()));
        }
    }

    @PutMapping("/{id}/disable")
    public ResponseEntity<?> disableUser(@PathVariable Long id) {
        UpdateUserUseCase.UpdateUserResult result = updateUserUseCase.disableUser(id);
        
        if (result.isSuccess()) {
            return ResponseEntity.ok(convertToDto(result.getUser()));
        } else {
            return ResponseEntity.badRequest().body(new ErrorResponse(result.getMessage()));
        }
    }

    @GetMapping("/stats")
    @Operation(summary = "Get user statistics", description = "Get total and active user counts (Admin only)")
    @ApiResponse(responseCode = "200", description = "Statistics retrieved successfully")
    public ResponseEntity<UserStatsDto> getUserStats() {
        long totalUsers = getUsersUseCase.getTotalUserCount();
        long activeUsers = getUsersUseCase.getActiveUserCount();
        
        UserStatsDto stats = new UserStatsDto(totalUsers, activeUsers);
        return ResponseEntity.ok(stats);
    }

    private UserResponseDto convertToDto(User user) {
        return new UserResponseDto(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getFullName(),
                user.isEnabled(),
                user.getRole().getName(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    private static class ErrorResponse {
        private final String message;

        public ErrorResponse(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }

    private static class UserStatsDto {
        private final long totalUsers;
        private final long activeUsers;

        public UserStatsDto(long totalUsers, long activeUsers) {
            this.totalUsers = totalUsers;
            this.activeUsers = activeUsers;
        }

        public long getTotalUsers() {
            return totalUsers;
        }

        public long getActiveUsers() {
            return activeUsers;
        }
    }
}