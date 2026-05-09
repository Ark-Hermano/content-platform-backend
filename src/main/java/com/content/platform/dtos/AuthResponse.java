package com.content.platform.dtos;

import java.util.UUID;

public record AuthResponse(
        String token,
        String email,
        UUID id
) {}