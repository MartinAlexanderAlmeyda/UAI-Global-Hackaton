package com.uai.global.dto;

import java.math.BigDecimal;

public record HomologacionResultadoDTO(
        BigDecimal porcentajeHomologacion,
        boolean cumpleMinimo70,
        String diagnosticoOrientativo
) {
}
