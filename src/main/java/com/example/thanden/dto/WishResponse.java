package com.example.thanden.dto;

public record WishResponse(
        String message,
        int wishesUsed,
        int wishesRemaining,
        Object data
) {
}