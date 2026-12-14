package com.uai.global.dto;

import java.util.Map;

public record EstadisticasInstitucionalesDTO(
        long conveniosActivos,
        long conveniosInternacionales,
        long conveniosNacionales,
        long convocatoriasAbiertas,
        long convocatoriasProximasAVencer,
        long totalPostulaciones,
        long postulacionesAprobadas,
        long postulacionesRechazadas,
        long postulacionesEnProceso,
        Map<String, Long> conveniosPorPais,
        Map<String, Long> postulacionesPorEstado,
        Map<String, Long> participacionPorCarrera,
        Map<String, Long> participacionPorSede,
        Map<String, Long> destinosTop
) {
}
