package com.content.platform.dtos;

import java.time.LocalDateTime;

public record NotFoundErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message
) {}