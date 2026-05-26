package com.example.thanden.dto;

import jakarta.validation.constraints.NotBlank;

public record CareerAdviceRequest(
        @NotBlank(message = "Mục tiêu nghề nghiệp không được để trống")
        String goal,

        String currentSkill
) {
}