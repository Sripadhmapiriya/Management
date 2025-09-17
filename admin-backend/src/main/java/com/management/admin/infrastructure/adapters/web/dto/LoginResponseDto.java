package com.management.admin.infrastructure.adapters.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Login response containing JWT token and user information")
public class LoginResponseDto {
    @Schema(description = "JWT authentication token", example = "eyJhbGciOiJIUzUxMiJ9...")
    private String token;
    
    @Schema(description = "Username of authenticated user", example = "admin")
    private String username;
    
    @Schema(description = "Email address of authenticated user", example = "admin@management.com")
    private String email;
    
    @Schema(description = "Full name of authenticated user", example = "System Administrator")
    private String fullName;
    
    @Schema(description = "Role of authenticated user", example = "ADMIN")
    private String role;

    public LoginResponseDto() {}

    public LoginResponseDto(String token, String username, String email, String fullName, String role) {
        this.token = token;
        this.username = username;
        this.email = email;
        this.fullName = fullName;
        this.role = role;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}