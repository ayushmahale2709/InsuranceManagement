package org.chatbot.insurancemanagement.service;


import lombok.RequiredArgsConstructor;
import org.chatbot.insurancemanagement.dto.auth.AuthResponse;
import org.chatbot.insurancemanagement.dto.auth.LoginRequest;
import org.chatbot.insurancemanagement.dto.auth.RegisterRequest;
import org.chatbot.insurancemanagement.entity.Role;
import org.chatbot.insurancemanagement.entity.User;
import org.chatbot.insurancemanagement.repository.RoleRepository;
import org.chatbot.insurancemanagement.repository.UserRepository;
import org.chatbot.insurancemanagement.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    private final JwtService jwtService;

    @Value("${security.jwt.expiration}")
    private long expiration;

    @Transactional
    public void register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException(
                    "Email is already registered"
            );
        }

        Role userRole = roleRepository.findByName("USER")
                .orElseThrow(() ->
                        new IllegalStateException("USER role not found")
                );

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .enabled(true)
                .roles(Set.of(userRole))
                .build();

        userRepository.save(user);
    }

    public AuthResponse login(LoginRequest request) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.getEmail(),
                                request.getPassword()
                        )
                );

        User user = userRepository.findByEmail(
                authentication.getName()
        ).orElseThrow(() ->
                new IllegalStateException("Authenticated user not found")
        );

        String token = jwtService.generateToken(user);

        List<String> roles = user.getRoles()
                .stream()
                .map(Role::getName)
                .collect(Collectors.toList());

        return new AuthResponse(
                token,
                "Bearer",
                expiration,
                user.getEmail(),
                roles
        );
    }
}
