package com.uai.global.dto;

import java.util.List;

public record ChatResponseDTO(
        String respuesta,
        String intencionDetectada,
        boolean derivadoAContacto,
        String contactoInstitucional,
        List<String> sugerenciasRapidas
) {
}
