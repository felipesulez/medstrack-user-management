package com.medstrack.Medstrack.controller;

import com.medstrack.Medstrack.dto.LoginRequestDTO;
import com.medstrack.Medstrack.dto.LoginResponse;
import com.medstrack.Medstrack.response.ApiResponse;
import com.medstrack.Medstrack.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@RequestBody @Valid LoginRequestDTO dto) {
        return ResponseEntity.ok(ApiResponse.success("Login successful", authService.login(dto)));
    }
}
