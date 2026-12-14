package com.uai.global.controller.web;

import com.uai.global.service.PortalService;
import com.uai.global.service.UsuarioService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * M01 / M02 - Controlador Web base (Territorio Luciana tras Fase 0).
 */
@Controller
public class PortalWebController {

    private final PortalService portalService;
    private final UsuarioService usuarioService;

    public PortalWebController(PortalService portalService, UsuarioService usuarioService) {
        this.portalService = portalService;
        this.usuarioService = usuarioService;
    }

    @GetMapping({"/", "/index"})
    public String inicio(Model model) {
        model.addAttribute("resumen", portalService.obtenerResumenPortal());
        model.addAttribute("destacadas", portalService.obtenerConvocatoriasDestacadas());
        model.addAttribute("fechasProximas", portalService.obtenerFechasProximas());
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/registro")
    public String registroForm(Model model) {
        model.addAttribute("resumen", portalService.obtenerResumenPortal());
        return "login";
    }

    @GetMapping("/perfil")
    public String perfil(Authentication auth, Model model) {
        usuarioService.buscarPorEmail(auth.getName()).ifPresent(u -> model.addAttribute("usuario", u));
        model.addAttribute("resumen", portalService.obtenerResumenPortal());
        return "index";
    }
}
