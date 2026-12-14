package com.uai.global.dto;

import com.uai.global.model.EstadoConvocatoria;
import com.uai.global.model.Modalidad;
import com.uai.global.model.PeriodoSemestral;

public record FiltroConvocatoriaDTO(
        String pais,
        String carrera,
        Modalidad modalidad,
        PeriodoSemestral periodo,
        EstadoConvocatoria estado
) {
}
