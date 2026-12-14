package com.uai.global.dto;

import com.uai.global.model.Modalidad;
import java.math.BigDecimal;

public record CalculoPresupuestoResponseDTO(
        String pais,
        String ciudad,
        Modalidad modalidad,
        Integer meses,
        BigDecimal costosFijos,
        BigDecimal costosMensualesTotal,
        BigDecimal costoTotalViaje,
        BigDecimal inversionUaiTotal,
        BigDecimal costoSinConvenioDestino,
        BigDecimal ahorroAcademicoConvenio,
        String notaOrientativa,
        boolean recomiendaCoil
) {
}
