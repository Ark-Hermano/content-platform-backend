package com.content.platform.test;


import com.content.platform.dtos.AuthResponse;
import com.content.platform.dtos.LoginRequest;
import com.content.platform.dtos.SignupRequest;
import com.content.platform.entity.User;
import com.content.platform.repository.UserRepository;
import com.content.platform.services.AuthService;
import com.content.platform.services.PasswordService;
import com.content.platform.services.TokenService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordService passwordService;

    @Mock
    private TokenService tokenService;

    @InjectMocks
    private AuthService authService;

    @Test
    void shouldSignupSuccessfully() {

        SignupRequest request = new SignupRequest(
                "test@email.com",
                "123456",
                "Hermano"
        );

        when(userRepository.findByEmail(request.email()))
                .thenReturn(Optional.empty());

        when(passwordService.hash(request.password()))
                .thenReturn("hashed-password");

        when(tokenService.generate(any(User.class)))
                .thenReturn("token");

        when(userRepository.save(any(User.class)))
                .thenAnswer(i -> {
                    User u = i.getArgument(0);
                    u.setId(UUID.randomUUID());
                    return u;
                });

        // when
        AuthResponse response = authService.signup(request);

        // then
        assertEquals("token", response.token());
        assertEquals(request.email(), response.email());

        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldThrowWhenUserAlreadyExists() {

        SignupRequest request = new SignupRequest(
                "test@email.com",
                "123456",
                "Hermano"
        );

        when(userRepository.findByEmail(request.email()))
                .thenReturn(Optional.of(new User()));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> authService.signup(request));

        assertEquals("User already exists", ex.getMessage());
    }

    @Test
    void shouldLoginSuccessfully() {

        LoginRequest request = new LoginRequest(
                "test@email.com",
                "123456"
        );

        User user = new User();
        user.setEmail(request.email());
        user.setPasswordHash("hashed");

        when(userRepository.findByEmail(request.email()))
                .thenReturn(Optional.of(user));

        when(passwordService.matches(request.password(), "hashed"))
                .thenReturn(true);

        when(tokenService.generate(user))
                .thenReturn("token");

        when(userRepository.save(any(User.class)))
                .thenReturn(user);

        // when
        AuthResponse response = authService.login(request);

        // then
        assertEquals("token", response.token());
        assertEquals(request.email(), response.email());

        verify(userRepository).save(user);
    }

    @Test
    void shouldThrowWhenUserNotFound() {

        LoginRequest request = new LoginRequest("email", "123");

        when(userRepository.findByEmail(request.email()))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> authService.login(request));
    }

    @Test
    void shouldThrowWhenPasswordIsInvalid() {

        LoginRequest request = new LoginRequest("email", "123");

        User user = new User();
        user.setPasswordHash("hashed");

        when(userRepository.findByEmail(request.email()))
                .thenReturn(Optional.of(user));

        when(passwordService.matches(request.password(), "hashed"))
                .thenReturn(false);

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> authService.login(request));

        assertEquals("Invalid credentials", ex.getMessage());
    }
}
