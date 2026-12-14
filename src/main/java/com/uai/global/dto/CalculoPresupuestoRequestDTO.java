package com.uai.global.dto;

import com.uai.global.model.Modalidad;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CalculoPresupuestoRequestDTO(
        Long destinoProgramaId,
        String pais,
        String ciudad,
        @NotNull Modalidad modalidad,
        @NotNull @Min(1) Integer meses,
        BigDecimal pasajes,
        BigDecimal alojamientoMensual,
        BigDecimal alimentacionMensual,
        BigDecimal transporteLocalMensual,
        BigDecimal seguroInternacional,
        BigDecimal visa,
        BigDecimal otrosGastos,
        BigDecimal pensionUaiMensual,
        BigDecimal pensionDestinoMensual
) {
}
