package com.uai.global.controller.api;

import com.uai.global.dto.CalculoPresupuestoRequestDTO;
import com.uai.global.dto.CalculoPresupuestoResponseDTO;
import com.uai.global.dto.ComparacionDestinoDTO;
import com.uai.global.service.CalculadoraService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * M06 - Endpoints REST de la Calculadora integral de movilidad y comparador.
 */
@RestController
@RequestMapping("/api/calculadora")
public class CalculadoraApiController {

    private final CalculadoraService calculadoraService;

    public CalculadoraApiController(CalculadoraService calculadoraService) {
        this.calculadoraService = calculadoraService;
    }

    @PostMapping("/calcular")
    public CalculoPresupuestoResponseDTO calcular(@Valid @RequestBody CalculoPresupuestoRequestDTO request) {
        return calculadoraService.calcularPresupuesto(request);
    }

    @GetMapping("/comparar")
    public List<ComparacionDestinoDTO> comparar(@RequestParam(required = false) List<Long> destinoIds) {
        return calculadoraService.compararDestinos(destinoIds);
    }
}
