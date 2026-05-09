package com.content.platform.dtos;

import java.time.LocalDateTime;

public record InternalServerError(
        LocalDateTime timestamp,
        int status,
        String error,
        String message
) {}