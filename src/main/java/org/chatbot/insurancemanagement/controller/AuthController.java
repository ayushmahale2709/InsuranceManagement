package org.chatbot.insurancemanagement.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.chatbot.insurancemanagement.dto.auth.AuthResponse;
import org.chatbot.insurancemanagement.dto.auth.LoginRequest;
import org.chatbot.insurancemanagement.dto.auth.RegisterRequest;
import org.chatbot.insurancemanagement.dto.auth.RegisterResponse;
import org.chatbot.insurancemanagement.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        authService.register(request);

        RegisterResponse response = new RegisterResponse(
                "User registered successfully",
                request.getEmail()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse response = authService.login(request);

        return ResponseEntity.ok(response);
    }
}