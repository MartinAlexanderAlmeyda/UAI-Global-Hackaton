package com.uai.global.dto;

import java.util.List;

public record EvaluacionElegibilidadResponseDTO(
        boolean cumpleReglaBasePregrado,
        boolean recomiendaCoilPorPresupuesto,
        String resumenDiagnostico,
        List<OportunidadRankeadaDTO> oportunidadesRankeadas
) {
}
