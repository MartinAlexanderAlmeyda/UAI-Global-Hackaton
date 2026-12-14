package com.uai.global.dto;

import com.uai.global.model.AlcanceConvenio;
import com.uai.global.model.EstadoConvenio;

public record FiltroConvenioDTO(
        String texto,
        String pais,
        AlcanceConvenio alcance,
        EstadoConvenio estado,
        String carrera,
        Boolean soloCoil,
        Boolean soloDobleTitulacion
) {
}
