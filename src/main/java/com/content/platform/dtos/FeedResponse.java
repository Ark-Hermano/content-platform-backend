package com.content.platform.dtos;

import java.time.LocalDateTime;
import java.util.List;

public record FeedResponse(
        List<PostResponse> data,
        LocalDateTime nextCursor
) {}