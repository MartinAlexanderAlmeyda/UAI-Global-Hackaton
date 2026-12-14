package com.uai.global.controller.web;

import com.uai.global.dto.FiltroConvenioDTO;
import com.uai.global.dto.RegistroUsuarioDTO;
import com.uai.global.model.AlcanceConvenio;
import com.uai.global.model.EstadoConvenio;
import com.uai.global.model.NivelIngles;
import com.uai.global.model.Sede;
import com.uai.global.model.Usuario;
import com.uai.global.service.ConvenioService;
import com.uai.global.service.PortalService;
import com.uai.global.service.UsuarioService;
import java.math.BigDecimal;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * M01 / M02 - Portal institucional, autenticacion, registro y gestion de perfil academico.
 */
@Controller
public class PortalWebController {

    private final PortalService portalService;
    private final UsuarioService usuarioService;
    private final ConvenioService convenioService;

    public PortalWebController(PortalService portalService,
                               UsuarioService usuarioService,
                               ConvenioService convenioService) {
        this.portalService = portalService;
        this.usuarioService = usuarioService;
        this.convenioService = convenioService;
    }

    @GetMapping({"/", "/index"})
    public String inicio(Model model) {
        model.addAttribute("resumen", portalService.obtenerResumenPortal());
        model.addAttribute("destacadas", portalService.obtenerConvocatoriasDestacadas());
        model.addAttribute("fechasProximas", portalService.obtenerFechasProximas());
        model.addAttribute("conveniosInternacionales", convenioService.filtrarConvenios(
                new FiltroConvenioDTO(null, null, AlcanceConvenio.INTERNACIONAL, EstadoConvenio.ACTIVO, null, null, null)));
        model.addAttribute("conveniosNacionales", convenioService.filtrarConvenios(
                new FiltroConvenioDTO(null, null, AlcanceConvenio.NACIONAL, EstadoConvenio.ACTIVO, null, null, null)));
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/registro")
    public String registroForm(Model model) {
        model.addAttribute("sedes", Sede.values());
        model.addAttribute("nivelesIngles", NivelIngles.values());
        return "registro";
    }

    @PostMapping("/registro")
    public String registrarEstudiante(@RequestParam(required = false) String codigoEstudiante,
                                      @RequestParam String nombres,
                                      @RequestParam String apellidos,
                                      @RequestParam String email,
                                      @RequestParam String password,
                                      @RequestParam Sede sede,
                                      @RequestParam(required = false) String facultad,
                                      @RequestParam(required = false) String carrera,
                                      @RequestParam(required = false) Integer cicloActual,
                                      @RequestParam(required = false) BigDecimal promedioPonderado,
                                      @RequestParam(required = false) Integer creditosAprobados,
                                      @RequestParam(required = false) NivelIngles nivelIngles,
                                      @RequestParam(required = false) String telefono,
                                      RedirectAttributes redirectAttributes) {
        try {
            String codigoLimpio = (codigoEstudiante != null && !codigoEstudiante.isBlank())
                    ? codigoEstudiante.trim() : null;
            RegistroUsuarioDTO dto = new RegistroUsuarioDTO(
                    codigoLimpio, nombres.trim(), apellidos.trim(), email.trim(), password,
                    sede, facultad, carrera, cicloActual, promedioPonderado,
                    creditosAprobados, nivelIngles != null ? nivelIngles : NivelIngles.NINGUNO, telefono
            );
            usuarioService.registrarEstudiante(dto);
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Cuenta registrada exitosamente. Ahora puedes iniciar sesion con tu correo institucional.");
            return "redirect:/login";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/registro";
        }
    }

    @GetMapping("/perfil")
    public String perfil(Authentication auth, Model model) {
        usuarioService.buscarPorEmail(auth.getName()).ifPresent(u -> model.addAttribute("usuario", u));
        model.addAttribute("sedes", Sede.values());
        model.addAttribute("nivelesIngles", NivelIngles.values());
        return "perfil";
    }

    @PostMapping("/perfil")
    public String actualizarPerfil(Authentication auth,
                                   @RequestParam String nombres,
                                   @RequestParam String apellidos,
                                   @RequestParam Sede sede,
                                   @RequestParam(required = false) String facultad,
                                   @RequestParam(required = false) String carrera,
                                   @RequestParam(required = false) Integer cicloActual,
                                   @RequestParam(required = false) BigDecimal promedioPonderado,
                                   @RequestParam(required = false) Integer creditosAprobados,
                                   @RequestParam(required = false) NivelIngles nivelIngles,
                                   @RequestParam(required = false) String telefono,
                                   RedirectAttributes redirectAttributes) {
        try {
            Usuario datos = new Usuario();
            datos.setNombres(nombres.trim());
            datos.setApellidos(apellidos.trim());
            datos.setSede(sede);
            datos.setFacultad(facultad);
            datos.setCarrera(carrera);
            datos.setCicloActual(cicloActual);
            datos.setPromedioPonderado(promedioPonderado);
            datos.setCreditosAprobados(creditosAprobados);
            datos.setNivelIngles(nivelIngles != null ? nivelIngles : NivelIngles.NINGUNO);
            datos.setTelefono(telefono);
            usuarioService.actualizarPerfil(auth.getName(), datos);
            redirectAttributes.addFlashAttribute("mensajeExito", "Tu perfil academico fue actualizado correctamente.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/perfil";
    }
}
