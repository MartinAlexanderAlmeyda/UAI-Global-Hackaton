package com.uai.global.dto;

import com.uai.global.model.EstadoPostulacion;
import jakarta.validation.constraints.NotNull;

public record RevisionPostulacionDTO(
        @NotNull EstadoPostulacion nuevoEstado,
        String observaciones
) {
}
