package com.uai.global.controller.web;

import com.uai.global.dto.FiltroConvenioDTO;
import com.uai.global.dto.FiltroConvocatoriaDTO;
import com.uai.global.model.Modalidad;
import com.uai.global.service.AuditoriaService;
import com.uai.global.service.CalculadoraService;
import com.uai.global.service.ConvenioService;
import com.uai.global.service.ConvocatoriaService;
import com.uai.global.service.DestinoService;
import com.uai.global.service.ElegibilidadService;
import com.uai.global.service.EstadisticaService;
import com.uai.global.service.ExpedienteService;
import com.uai.global.service.HomologacionService;
import com.uai.global.service.NotificacionService;
import com.uai.global.service.PortalService;
import com.uai.global.service.PostulacionService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controlador Web base para los modulos M03-M15 (Territorio Luciana tras Fase 0).
 * Todas las rutas renderizan datos reales desde los @Service sobre la vista base hasta que Luciana
 * agregue las plantillas dedicadas por modulo.
 */
@Controller
public class MovilidadWebController {

    private final PortalService portalService;
    private final ConvenioService convenioService;
    private final ConvocatoriaService convocatoriaService;
    private final DestinoService destinoService;
    private final CalculadoraService calculadoraService;
    private final ElegibilidadService elegibilidadService;
    private final PostulacionService postulacionService;
    private final ExpedienteService expedienteService;
    private final HomologacionService homologacionService;
    private final NotificacionService notificacionService;
    private final EstadisticaService estadisticaService;
    private final AuditoriaService auditoriaService;

    public MovilidadWebController(PortalService portalService,
                                  ConvenioService convenioService,
                                  ConvocatoriaService convocatoriaService,
                                  DestinoService destinoService,
                                  CalculadoraService calculadoraService,
                                  ElegibilidadService elegibilidadService,
                                  PostulacionService postulacionService,
                                  ExpedienteService expedienteService,
                                  HomologacionService homologacionService,
                                  NotificacionService notificacionService,
                                  EstadisticaService estadisticaService,
                                  AuditoriaService auditoriaService) {
        this.portalService = portalService;
        this.convenioService = convenioService;
        this.convocatoriaService = convocatoriaService;
        this.destinoService = destinoService;
        this.calculadoraService = calculadoraService;
        this.elegibilidadService = elegibilidadService;
        this.postulacionService = postulacionService;
        this.expedienteService = expedienteService;
        this.homologacionService = homologacionService;
        this.notificacionService = notificacionService;
        this.estadisticaService = estadisticaService;
        this.auditoriaService = auditoriaService;
    }

    @GetMapping("/convenios")
    public String convenios(FiltroConvenioDTO filtro, Model model) {
        cargarBase(model, "Convenios Academicos (M03)");
        model.addAttribute("convenios", convenioService.filtrarConvenios(filtro));
        return "index";
    }

    @GetMapping("/convocatorias")
    public String convocatorias(FiltroConvocatoriaDTO filtro, Model model) {
        cargarBase(model, "Convocatorias y Oportunidades (M04)");
        model.addAttribute("convocatorias", convocatoriaService.filtrarConvocatorias(filtro));
        return "index";
    }

    @GetMapping("/destinos")
    public String destinos(@RequestParam(required = false) String pais,
                           @RequestParam(required = false) Modalidad modalidad,
                           Model model) {
        cargarBase(model, "Programas y Destinos (M11)");
        model.addAttribute("destinos", destinoService.filtrarDestinos(pais, modalidad));
        return "index";
    }

    @GetMapping("/calculadora")
    public String calculadora(Model model) {
        cargarBase(model, "Calculadora Integral de Movilidad (M06)");
        model.addAttribute("comparaciones", calculadoraService.compararDestinos(null));
        return "index";
    }

    @GetMapping("/elegibilidad")
    public String elegibilidad(Model model) {
        cargarBase(model, "Evaluacion de Elegibilidad (M07)");
        model.addAttribute("vigentes", convocatoriaService.listarVigentes());
        return "index";
    }

    @GetMapping("/postulaciones")
    public String postulaciones(Authentication auth, Model model) {
        cargarBase(model, "Mis Postulaciones (M08)");
        model.addAttribute("postulaciones", postulacionService.listarPorEstudiante(auth.getName()));
        return "index";
    }

    @GetMapping("/expediente")
    public String expediente(Authentication auth, Model model) {
        cargarBase(model, "Expediente Digital (M09)");
        model.addAttribute("documentos", expedienteService.listarDocumentosPorEstudiante(auth.getName()));
        return "index";
    }

    @GetMapping("/homologacion")
    public String homologacion(Authentication auth, Model model) {
        cargarBase(model, "Doble Titulacion y Homologacion >= 70% (M10)");
        model.addAttribute("solicitudesHomologacion", homologacionService.listarPorEstudiante(auth.getName()));
        model.addAttribute("dobleTitulacion", homologacionService.listarProgramasDobleTitulacion());
        return "index";
    }

    @GetMapping("/notificaciones")
    public String notificaciones(Authentication auth, Model model) {
        cargarBase(model, "Notificaciones y Alertas (M05)");
        model.addAttribute("notificaciones", notificacionService.listarPorUsuario(auth.getName()));
        return "index";
    }

    @GetMapping("/admin")
    public String admin(Model model) {
        cargarBase(model, "Panel Administrativo Institucional (M12)");
        model.addAttribute("estadisticas", estadisticaService.obtenerEstadisticasInstitucionales());
        model.addAttribute("postulaciones", postulacionService.listarTodas());
        return "index";
    }

    @GetMapping("/estadisticas")
    public String estadisticas(Model model) {
        cargarBase(model, "Estadisticas e Indicadores Reales (M13)");
        model.addAttribute("estadisticas", estadisticaService.obtenerEstadisticasInstitucionales());
        return "index";
    }

    @GetMapping("/auditoria")
    public String auditoria(Model model) {
        cargarBase(model, "Configuracion y Auditoria (M15)");
        model.addAttribute("eventosAuditoria", auditoriaService.listarUltimosEventos());
        model.addAttribute("parametros", auditoriaService.listarParametros());
        return "index";
    }

    private void cargarBase(Model model, String seccionActiva) {
        model.addAttribute("seccionActiva", seccionActiva);
        model.addAttribute("resumen", portalService.obtenerResumenPortal());
        model.addAttribute("destacadas", portalService.obtenerConvocatoriasDestacadas());
        model.addAttribute("fechasProximas", portalService.obtenerFechasProximas());
    }
}
