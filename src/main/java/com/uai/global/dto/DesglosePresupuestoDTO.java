package com.uai.global.dto;

import java.math.BigDecimal;
import java.util.Map;

/**
 * DTO aditivo (M06) que expone el calculo base junto con el desglose
 * monetario y porcentual por rubro del viaje.
 */
public record DesglosePresupuestoDTO(
        CalculoPresupuestoResponseDTO resumen,
        Map<String, BigDecimal> montosPorRubroUsd,
        Map<String, BigDecimal> porcentajesPorRubro
) {
}
