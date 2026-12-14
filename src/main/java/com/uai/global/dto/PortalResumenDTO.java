package com.uai.global.dto;

public record PortalResumenDTO(
        long totalConveniosActivos,
        long totalPaises,
        long convocatoriasAbiertas,
        long totalPostulaciones,
        String anuncioInstitucional,
        String correoContacto,
        String telefonoContacto
) {
}
