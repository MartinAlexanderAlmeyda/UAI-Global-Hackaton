package com.uai.global.controller.api;

import com.uai.global.dto.ChatRequestDTO;
import com.uai.global.dto.ChatResponseDTO;
import com.uai.global.service.AuditoriaService;
import com.uai.global.service.ChatbotService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * M14 - Endpoint REST del Chatbot de orientacion academica con registro de auditoria M15.
 * El servicio de negocio (ChatbotService) permanece estrictamente en solo lectura.
 */
@RestController
@RequestMapping("/api/chat")
public class ChatbotApiController {

    private final ChatbotService chatbotService;
    private final AuditoriaService auditoriaService;

    public ChatbotApiController(ChatbotService chatbotService,
                                AuditoriaService auditoriaService) {
        this.chatbotService = chatbotService;
        this.auditoriaService = auditoriaService;
    }

    @PostMapping
    public ChatResponseDTO chat(@Valid @RequestBody ChatRequestDTO request,
                                Authentication auth,
                                HttpServletRequest httpRequest) {
        ChatResponseDTO response = chatbotService.procesarConsulta(request);
        String usuario = (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName()))
                ? auth.getName()
                : (request.contextoUsuarioEmail() != null && !request.contextoUsuarioEmail().isBlank()
                ? request.contextoUsuarioEmail() : "visitante@uai.edu.pe");
        String rol = (auth != null && auth.getAuthorities() != null && !auth.getAuthorities().isEmpty())
                ? auth.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "")
                : "VISITANTE";
        String ip = httpRequest != null ? httpRequest.getRemoteAddr() : "127.0.0.1";

        auditoriaService.registrarEvento(
                usuario,
                rol,
                "CONSULTA_CHATBOT",
                "CHATBOT",
                response.intencionDetectada(),
                "Derivado=" + response.derivadoAContacto() + " | Consulta: " + recortar(request.mensaje()),
                ip
        );
        return response;
    }

    private String recortar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.length() <= 180 ? texto : texto.substring(0, 180) + "...";
    }
}
