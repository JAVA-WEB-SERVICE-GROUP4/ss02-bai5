package com.example.thanden.dto;

public record MagicItem(
        Long id,
        String name,
        String type,
        String description,
        String status
) {
}