package com.content.platform.services;

import com.content.platform.dtos.AuthResponse;
import com.content.platform.dtos.LoginRequest;
import com.content.platform.dtos.SignupRequest;
import com.content.platform.entity.User;
import com.content.platform.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordService passwordService;
    private final TokenService tokenService;

    public AuthResponse signup(SignupRequest request) {

        userRepository.findByEmail(request.email())
                .ifPresent(u -> {
                    throw new RuntimeException("User already exists");
                });

        User user = new User();
        user.setEmail(request.email());
        user.setPasswordHash(passwordService.hash(request.password()));
        user.setDisplayName(request.displayName());
        user.setStatus("ACTIVE");
        user.setCreatedAt(LocalDateTime.now());

        userRepository.save(user);

        String token = tokenService.generate(user);

        return new AuthResponse(token, user.getEmail(), user.getId());
    }

    public AuthResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordService.matches(request.password(), user.getPasswordHash())) {
            throw new RuntimeException("Invalid credentials");
        }

        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        String token = tokenService.generate(user);

        return new AuthResponse(token, user.getEmail(), user.getId());
    }

    public User getAuthenticatedUser() {

        String userId = (String) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        return userRepository.findById(UUID.fromString(userId))
                .orElseThrow(() -> new NoSuchElementException("User not found"));
    }
}
