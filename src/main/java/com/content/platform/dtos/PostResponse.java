package com.content.platform.dtos;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record PostResponse(
        UUID id,
        String description,
        LocalDateTime createdAt,
        UUID userId,
        List<UUID> medias
) {}