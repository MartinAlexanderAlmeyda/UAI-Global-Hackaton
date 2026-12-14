package com.uai.global.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record PostulacionRequestDTO(
        @NotNull Long convocatoriaId,
        @NotNull @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal porcentajeHomologacionEstimado,
        String cartaMotivacion
) {
}
