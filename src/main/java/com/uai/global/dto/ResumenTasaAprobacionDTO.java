package com.uai.global.dto;

import java.math.BigDecimal;

/**
 * DTO aditivo (M13) que enriquece las estadisticas base con tasas porcentuales reales.
 */
public record ResumenTasaAprobacionDTO(
        EstadisticasInstitucionalesDTO estadisticas,
        BigDecimal tasaAprobacionPorcentaje,
        BigDecimal tasaRechazoPorcentaje,
        long postulacionesPendientesRevision
) {
}
