package com.uai.global.controller.api;

import com.uai.global.dto.CalculoPresupuestoRequestDTO;
import com.uai.global.dto.CalculoPresupuestoResponseDTO;
import com.uai.global.dto.ComparacionDestinoDTO;
import com.uai.global.dto.DesglosePresupuestoDTO;
import com.uai.global.model.EstimacionPresupuesto;
import com.uai.global.service.CalculadoraService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * M06 - Endpoints REST de la Calculadora integral de movilidad, desglose porcentual y comparador.
 */
@RestController
@RequestMapping("/api/calculadora")
public class CalculadoraApiController {

    private final CalculadoraService calculadoraService;

    public CalculadoraApiController(CalculadoraService calculadoraService) {
        this.calculadoraService = calculadoraService;
    }

    @PostMapping({"", "/calcular"})
    public CalculoPresupuestoResponseDTO calcular(@Valid @RequestBody CalculoPresupuestoRequestDTO request) {
        return calculadoraService.calcularPresupuesto(request);
    }

    @PostMapping("/desglose")
    public DesglosePresupuestoDTO calcularConDesglose(@Valid @RequestBody CalculoPresupuestoRequestDTO request) {
        return calculadoraService.calcularConDesglosePorcentual(request);
    }

    @PostMapping("/guardar")
    public EstimacionPresupuesto guardar(@Valid @RequestBody CalculoPresupuestoRequestDTO request,
                                         Authentication auth) {
        String email = auth != null ? auth.getName() : null;
        return calculadoraService.guardarEstimacion(email, request);
    }

    @GetMapping("/mis-estimaciones")
    public List<EstimacionPresupuesto> misEstimaciones(Authentication auth) {
        if (auth == null) {
            return List.of();
        }
        return calculadoraService.listarEstimacionesUsuario(auth.getName());
    }

    @GetMapping("/comparar")
    public List<ComparacionDestinoDTO> comparar(@RequestParam(required = false) List<Long> destinoIds) {
        return calculadoraService.compararDestinos(destinoIds);
    }
}
