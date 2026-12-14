package com.uai.global.service;

import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * Implementacion por defecto sin dependencia externa de API key.
 * El ChatbotService usa su motor deterministico conectado a los @Service reales.
 */
@Component
public class NoOpChatbotAiProvider implements ChatbotAiProvider {

    @Override
    public boolean estaDisponible() {
        return false;
    }

    @Override
    public Optional<String> generarRespuestaContextual(String promptSistema, String consultaUsuario) {
        return Optional.empty();
    }
}
