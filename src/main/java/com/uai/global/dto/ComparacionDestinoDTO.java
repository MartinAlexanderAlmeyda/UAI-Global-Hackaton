package com.uai.global.dto;

import com.uai.global.model.Modalidad;
import com.uai.global.model.NivelIngles;
import java.math.BigDecimal;

public record ComparacionDestinoDTO(
        Long destinoId,
        String universidad,
        String pais,
        String ciudad,
        Modalidad modalidad,
        Integer duracionMeses,
        BigDecimal costoTotalViajeEstimado,
        BigDecimal ahorroAcademicoEstimado,
        NivelIngles nivelInglesMinimo,
        String tipoAlojamiento
) {
}
