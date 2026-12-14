package com.uai.global.dto;

/**
 * DTO aditivo (M09) para catalogo de formatos institucionales descargables del expediente digital.
 */
public record FormatoExpedienteDTO(
        String codigo,
        String nombre,
        String descripcion,
        String nombreArchivoDescarga
) {
}
