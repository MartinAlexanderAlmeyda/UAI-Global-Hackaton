package com.uai.global.dto;

import com.uai.global.model.Modalidad;
import java.math.BigDecimal;
import java.util.List;

public record OportunidadRankeadaDTO(
        Long convocatoriaId,
        String codigoConvocatoria,
        String titulo,
        String universidad,
        String pais,
        Modalidad modalidad,
        boolean elegible,
        double puntajeCompatibilidad,
        BigDecimal porcentajeHomologacionRef,
        BigDecimal costoEstimadoUsd,
        List<String> requisitosCumplidos,
        List<String> requisitosPendientes,
        String recomendacion
) {
}
