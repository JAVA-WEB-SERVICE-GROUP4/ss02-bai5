package com.example.thanden.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateItemStatusRequest(
        @NotBlank(message = "Trạng thái không được để trống")
        String status
) {
}