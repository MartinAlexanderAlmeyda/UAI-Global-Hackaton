package com.uai.global.controller.web;

import com.uai.global.dto.PortalResumenDTO;
import com.uai.global.model.Usuario;
import com.uai.global.service.NotificacionService;
import com.uai.global.service.PortalService;
import com.uai.global.service.UsuarioService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Inyecta atributos globales en las vistas Thymeleaf (notificaciones M05, usuario actual y contacto)
 * y garantiza cero pantallas blancas Whitelabel Error Page ante excepciones de negocio.
 */
@ControllerAdvice(basePackages = "com.uai.global.controller.web")
public class GlobalModelAdvice {

    private final PortalService portalService;
    private final UsuarioService usuarioService;
    private final NotificacionService notificacionService;

    public GlobalModelAdvice(PortalService portalService,
                             UsuarioService usuarioService,
                             NotificacionService notificacionService) {
        this.portalService = portalService;
        this.usuarioService = usuarioService;
        this.notificacionService = notificacionService;
    }

    @ModelAttribute("resumenPortal")
    public PortalResumenDTO resumenPortal() {
        return portalService.obtenerResumenPortal();
    }

    @ModelAttribute("usuarioActual")
    public Usuario usuarioActual(Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            return null;
        }
        return usuarioService.buscarPorEmail(auth.getName()).orElse(null);
    }

    @ModelAttribute("notificacionesNoLeidas")
    public long notificacionesNoLeidas(Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            return 0L;
        }
        return notificacionService.contarNoLeidas(auth.getName());
    }

    @ExceptionHandler(RuntimeException.class)
    public String manejarErrorWeb(RuntimeException ex, Model model) {
        if (ex instanceof AccessDeniedException || ex instanceof AuthenticationException) {
            throw ex;
        }
        model.addAttribute("status", "Aviso");
        model.addAttribute("tituloError", "No se pudo completar la operacion");
        model.addAttribute("detalleError", ex.getMessage() != null
                ? ex.getMessage()
                : "Ocurrio un error inesperado. Intenta nuevamente o contacta a Vinculacion UAI.");
        return "error";
    }
}
