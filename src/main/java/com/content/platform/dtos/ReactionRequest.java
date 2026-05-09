package com.content.platform.dtos;

import com.content.platform.enums.ReactionType;
import jakarta.validation.constraints.NotNull;

public class ReactionRequest {

    @NotNull(message = "Type is required")
    private ReactionType type;

    public ReactionType getType() {
        return type;
    }

    public void setType(ReactionType type) {
        this.type = type;
    }
}