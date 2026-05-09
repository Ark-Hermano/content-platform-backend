package com.content.platform.dtos;

import java.time.LocalDateTime;

public class ApiResponse {

    private String message;
    private int status;
    private LocalDateTime timestamp;

    public ApiResponse(String message, int status, LocalDateTime timestamp) {
        this.message = message;
        this.status = status;
        this.timestamp = timestamp;
    }

    public static ApiResponse success(String message) {
        return new ApiResponse(message, 200, LocalDateTime.now());
    }

    public static ApiResponse error(String message, int status) {
        return new ApiResponse(message, status, LocalDateTime.now());
    }

    public String getMessage() {
        return message;
    }

    public int getStatus() {
        return status;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}