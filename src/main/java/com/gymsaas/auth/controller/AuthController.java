package com.gymsaas.auth.controller;

import com.gymsaas.auth.dto.AuthResponse;
import com.gymsaas.auth.dto.LoginRequest;
import com.gymsaas.auth.dto.RefreshTokenRequest;
import com.gymsaas.auth.dto.RegisterGymRequest;
import com.gymsaas.auth.service.AuthService;
import com.gymsaas.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Authentication controller.
 * All endpoints are public (no JWT required).
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Auth endpoints: login, register gym, refresh token")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register-gym")
    @Operation(summary = "Register a new gym with an admin user account")
    public ResponseEntity<ApiResponse<AuthResponse>> registerGym(
            @Valid @RequestBody RegisterGymRequest request) {
        AuthResponse response = authService.registerGym(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Gym registered successfully", response));
    }

    @PostMapping("/login")
    @Operation(summary = "Login with email, password, and gym slug")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    @PostMapping("/refresh-token")
    @Operation(summary = "Refresh access token using a valid refresh token")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(
            @Valid @RequestBody RefreshTokenRequest request) {
        AuthResponse response = authService.refreshToken(request);
        return ResponseEntity.ok(ApiResponse.success("Token refreshed", response));
    }
}
