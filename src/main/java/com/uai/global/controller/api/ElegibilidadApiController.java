package com.uai.global.controller.api;

import com.uai.global.dto.EvaluacionElegibilidadRequestDTO;
import com.uai.global.dto.EvaluacionElegibilidadResponseDTO;
import com.uai.global.service.ElegibilidadService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * M07 - Endpoint REST de evaluacion de elegibilidad y ranking multicriterio O(n log n).
 */
@RestController
@RequestMapping("/api/elegibilidad")
public class ElegibilidadApiController {

    private final ElegibilidadService elegibilidadService;

    public ElegibilidadApiController(ElegibilidadService elegibilidadService) {
        this.elegibilidadService = elegibilidadService;
    }

    @PostMapping("/evaluar")
    public EvaluacionElegibilidadResponseDTO evaluar(@RequestBody EvaluacionElegibilidadRequestDTO request) {
        return elegibilidadService.evaluarPerfil(request);
    }
}
