package com.example.thanden.dto;

import java.time.LocalDateTime;

public record WishHistory(
        Long id,
        LocalDateTime time,
        String endpoint,
        String wishType,
        String result,
        String message,
        String requestSummary
) {
}