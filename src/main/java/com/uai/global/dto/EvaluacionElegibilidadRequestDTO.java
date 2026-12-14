package com.uai.global.dto;

import com.uai.global.model.Modalidad;
import com.uai.global.model.NivelIngles;
import java.math.BigDecimal;

public record EvaluacionElegibilidadRequestDTO(
        String carrera,
        Integer cicloActual,
        BigDecimal promedioPonderado,
        Integer creditosAprobados,
        NivelIngles nivelIngles,
        BigDecimal presupuestoDisponibleUsd,
        Modalidad modalidadPreferida
) {
}
