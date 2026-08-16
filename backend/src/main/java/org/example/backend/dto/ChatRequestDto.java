package org.example.backend.dto;


import jakarta.validation.constraints.NotBlank;

public record ChatRequestDto(
        @NotBlank String message
) {
}
