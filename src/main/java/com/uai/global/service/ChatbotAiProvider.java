package com.uai.global.service;

import java.util.Optional;

/**
 * M14 - Interfaz desacoplada para integracion opcional con Spring AI / LLM.
 * Permite conectar un proveedor de IA mediante variable de entorno sin bloquear
 * la compilacion ni ejecucion local/offline cuando no exista API key.
 */
public interface ChatbotAiProvider {

    boolean estaDisponible();

    Optional<String> generarRespuestaContextual(String promptSistema, String consultaUsuario);
}
