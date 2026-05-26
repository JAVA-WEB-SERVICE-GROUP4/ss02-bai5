package com.example.thanden.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateItemRequest(
        @NotBlank(message = "Tên vật phẩm không được để trống")
        String name,

        @NotBlank(message = "Loại vật phẩm không được để trống")
        String type,

        String description
) {
}