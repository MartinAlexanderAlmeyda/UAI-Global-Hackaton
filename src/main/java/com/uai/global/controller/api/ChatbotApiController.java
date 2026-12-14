package com.uai.global.controller.api;

import com.uai.global.dto.ChatRequestDTO;
import com.uai.global.dto.ChatResponseDTO;
import com.uai.global.service.ChatbotService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * M14 - Endpoint REST del Chatbot de orientacion academica.
 */
@RestController
@RequestMapping("/api/chat")
public class ChatbotApiController {

    private final ChatbotService chatbotService;

    public ChatbotApiController(ChatbotService chatbotService) {
        this.chatbotService = chatbotService;
    }

    @PostMapping
    public ChatResponseDTO chat(@Valid @RequestBody ChatRequestDTO request) {
        return chatbotService.procesarConsulta(request);
    }
}
