package com.management.admin.infrastructure.adapters.web.controllers;

import com.management.admin.application.usecases.AuthenticateUserUseCase;
import com.management.admin.infrastructure.adapters.web.dto.LoginRequestDto;
import com.management.admin.infrastructure.adapters.web.dto.LoginResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
@Tag(name = "Authentication", description = "Authentication management endpoints")
public class AuthController {
    private final AuthenticateUserUseCase authenticateUserUseCase;

    public AuthController(AuthenticateUserUseCase authenticateUserUseCase) {
        this.authenticateUserUseCase = authenticateUserUseCase;
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate user", description = "Authenticate user with username and password")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Authentication successful",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = LoginResponseDto.class))),
        @ApiResponse(responseCode = "400", description = "Invalid credentials",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDto loginRequest) {
        AuthenticateUserUseCase.AuthenticationResult result = 
            authenticateUserUseCase.execute(loginRequest.getUsername(), loginRequest.getPassword());

        if (result.isSuccess()) {
            LoginResponseDto response = new LoginResponseDto(
                result.getToken(),
                result.getUser().getUsername(),
                result.getUser().getEmail(),
                result.getUser().getFullName(),
                result.getUser().getRole().getName()
            );
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(new ErrorResponse(result.getMessage()));
        }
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
}