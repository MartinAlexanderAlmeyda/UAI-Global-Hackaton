package com.uai.global.dto;

import jakarta.validation.constraints.NotBlank;

public record ChatRequestDTO(
        @NotBlank String mensaje,
        String contextoUsuarioEmail
) {
}
