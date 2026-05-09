package com.content.platform.test;


import com.content.platform.entity.User;
import com.content.platform.services.TokenService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
public class TokenServiceTest {

    private final String mockSecretKey = "12345678901234567890123456789012";


    @Test
    void shouldGenerateValidToken() {

        TokenService tokenService = new TokenService(mockSecretKey);

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setEmail("test@email.com");

        String token = tokenService.generate(user);

        assertNotNull(token);
    }

    @Test
    void shouldValidateGeneratedToken() {

        TokenService tokenService = new TokenService(mockSecretKey);

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setEmail("test@email.com");

        String token = tokenService.generate(user);

        boolean isValid = tokenService.isValid(token);

        assertTrue(isValid);
    }

    @Test
    void shouldExtractUserIdFromToken() {

        TokenService tokenService = new TokenService(mockSecretKey);

        UUID userId = UUID.randomUUID();

        User user = new User();
        user.setId(userId);
        user.setEmail("test@email.com");

        String token = tokenService.generate(user);

        String extracted = tokenService.getUserId(token);

        assertEquals(userId.toString(), extracted);
    }

    @Test
    void shouldReturnFalseForInvalidToken() {

        TokenService tokenService = new TokenService(mockSecretKey);

        boolean result = tokenService.isValid("invalid.token.here");

        assertFalse(result);
    }

    @Test
    void shouldReturnFalseForCorruptedToken() {

        TokenService tokenService = new TokenService(mockSecretKey);

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setEmail("test@email.com");

        String token = tokenService.generate(user);

        String corrupted = token + "abc";

        assertFalse(tokenService.isValid(corrupted));
    }

}
