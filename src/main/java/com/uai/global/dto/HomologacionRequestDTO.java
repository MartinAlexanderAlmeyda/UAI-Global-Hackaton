package com.uai.global.dto;

import com.uai.global.model.Modalidad;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record HomologacionRequestDTO(
        @NotNull Long convenioId,
        Long postulacionId,
        @NotNull Modalidad modalidad,
        @NotBlank String carreraUai,
        @NotBlank String programaDestino,
        @NotNull @Min(1) Integer totalCursosUai,
        @NotNull @Min(0) Integer cursosEquivalentes,
        String detalleEquivalenciasJson
) {
}
