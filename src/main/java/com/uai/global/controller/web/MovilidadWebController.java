package com.uai.global.controller.web;

import com.uai.global.dto.CalculoPresupuestoRequestDTO;
import com.uai.global.dto.CalculoPresupuestoResponseDTO;
import com.uai.global.dto.DesglosePresupuestoDTO;
import com.uai.global.dto.EvaluacionElegibilidadRequestDTO;
import com.uai.global.dto.EvaluacionElegibilidadResponseDTO;
import com.uai.global.dto.FiltroConvenioDTO;
import com.uai.global.dto.FiltroConvocatoriaDTO;
import com.uai.global.dto.HomologacionRequestDTO;
import com.uai.global.dto.HomologacionResultadoDTO;
import com.uai.global.dto.PostulacionRequestDTO;
import com.uai.global.dto.ResumenTasaAprobacionDTO;
import com.uai.global.dto.RevisionPostulacionDTO;
import com.uai.global.model.AlcanceConvenio;
import com.uai.global.model.Convenio;
import com.uai.global.model.Convocatoria;
import com.uai.global.model.DestinoPrograma;
import com.uai.global.model.EstadoConvenio;
import com.uai.global.model.EstadoConvocatoria;
import com.uai.global.model.EstadoDocumento;
import com.uai.global.model.EstadoPostulacion;
import com.uai.global.model.Modalidad;
import com.uai.global.model.NivelIngles;
import com.uai.global.model.PeriodoSemestral;
import com.uai.global.model.Rol;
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
import com.uai.global.service.PostulacionService;
import com.uai.global.service.UsuarioService;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controlador Web de los modulos M03 a M15 de UAI Global.
 * Delega el 100% de la logica de negocio a los @Service y muestra mensajes claros en Bootstrap 5.
 */
@Controller
public class MovilidadWebController {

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
    private final UsuarioService usuarioService;

    public MovilidadWebController(ConvenioService convenioService,
                                  ConvocatoriaService convocatoriaService,
                                  DestinoService destinoService,
                                  CalculadoraService calculadoraService,
                                  ElegibilidadService elegibilidadService,
                                  PostulacionService postulacionService,
                                  ExpedienteService expedienteService,
                                  HomologacionService homologacionService,
                                  NotificacionService notificacionService,
                                  EstadisticaService estadisticaService,
                                  AuditoriaService auditoriaService,
                                  UsuarioService usuarioService) {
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
        this.usuarioService = usuarioService;
    }

    // ==================== M03: CONVENIOS ====================
    @GetMapping("/convenios")
    public String convenios(@RequestParam(required = false) String texto,
                            @RequestParam(required = false) String pais,
                            @RequestParam(required = false) AlcanceConvenio alcance,
                            @RequestParam(required = false) EstadoConvenio estado,
                            @RequestParam(required = false) String carrera,
                            @RequestParam(required = false) Boolean soloCoil,
                            @RequestParam(required = false) Boolean soloDobleTitulacion,
                            Model model) {
        FiltroConvenioDTO filtro = new FiltroConvenioDTO(
                texto, pais, alcance, estado, carrera, soloCoil, soloDobleTitulacion);
        model.addAttribute("filtro", filtro);
        model.addAttribute("convenios", convenioService.filtrarConvenios(filtro));
        model.addAttribute("paises", convenioService.listarPaisesDisponibles());
        model.addAttribute("alcances", AlcanceConvenio.values());
        model.addAttribute("estados", EstadoConvenio.values());
        return "convenios";
    }

    // ==================== M04: CONVOCATORIAS ====================
    @GetMapping("/convocatorias")
    public String convocatorias(@RequestParam(required = false) String pais,
                                @RequestParam(required = false) String carrera,
                                @RequestParam(required = false) Modalidad modalidad,
                                @RequestParam(required = false) PeriodoSemestral periodo,
                                @RequestParam(required = false) EstadoConvocatoria estado,
                                Model model) {
        FiltroConvocatoriaDTO filtro = new FiltroConvocatoriaDTO(pais, carrera, modalidad, periodo, estado);
        model.addAttribute("filtro", filtro);
        model.addAttribute("convocatorias", convocatoriaService.filtrarConvocatorias(filtro));
        model.addAttribute("paises", convenioService.listarPaisesDisponibles());
        model.addAttribute("modalidades", Modalidad.values());
        model.addAttribute("periodos", PeriodoSemestral.values());
        model.addAttribute("estados", EstadoConvocatoria.values());
        return "convocatorias";
    }

    // ==================== M11: DESTINOS Y PROGRAMAS ====================
    @GetMapping("/destinos")
    public String destinos(@RequestParam(required = false) String pais,
                           @RequestParam(required = false) Modalidad modalidad,
                           @RequestParam(required = false) List<Long> compararIds,
                           Model model) {
        model.addAttribute("paisFiltro", pais);
        model.addAttribute("modalidadFiltro", modalidad);
        model.addAttribute("compararIds", compararIds != null ? compararIds : List.of());
        model.addAttribute("destinos", destinoService.filtrarDestinos(pais, modalidad));
        model.addAttribute("comparaciones", calculadoraService.compararDestinos(compararIds));
        model.addAttribute("paises", convenioService.listarPaisesDisponibles());
        model.addAttribute("modalidades", Modalidad.values());
        return "destinos";
    }

    // ==================== M06: CALCULADORA INTEGRAL DE MOVILIDAD ====================
    @GetMapping("/calculadora")
    public String calculadora(@RequestParam(required = false) Long destinoId,
                              Authentication auth,
                              Model model) {
        cargarModeloCalculadora(model, auth);
        if (destinoId != null) {
            try {
                DestinoPrograma d = destinoService.obtenerPorId(destinoId);
                CalculoPresupuestoRequestDTO req = new CalculoPresupuestoRequestDTO(
                        d.getId(), d.getPais(), d.getCiudad(), d.getModalidad(), d.getDuracionMeses(),
                        d.getCostoPasajesRef(), d.getCostoAlojamientoMensualRef(),
                        d.getCostoAlimentacionMensualRef(), d.getCostoTransporteMensualRef(),
                        d.getCostoSeguroRef(), d.getCostoVisaRef(), d.getCostoOtrosRef(),
                        d.getPensionUaiMensual(), d.getPensionDestinoMensual()
                );
                model.addAttribute("formulario", req);
                DesglosePresupuestoDTO desglose = calculadoraService.calcularConDesglosePorcentual(req);
                model.addAttribute("desglose", desglose);
                model.addAttribute("resultado", desglose.resumen());
            } catch (IllegalArgumentException ex) {
                model.addAttribute("mensajeError", ex.getMessage());
            }
        }
        return "calculadora";
    }

    @PostMapping("/calculadora/calcular")
    public String calcularPresupuesto(@RequestParam(required = false) Long destinoProgramaId,
                                      @RequestParam(required = false) String pais,
                                      @RequestParam(required = false) String ciudad,
                                      @RequestParam Modalidad modalidad,
                                      @RequestParam Integer meses,
                                      @RequestParam(required = false) BigDecimal pasajes,
                                      @RequestParam(required = false) BigDecimal alojamientoMensual,
                                      @RequestParam(required = false) BigDecimal alimentacionMensual,
                                      @RequestParam(required = false) BigDecimal transporteLocalMensual,
                                      @RequestParam(required = false) BigDecimal seguroInternacional,
                                      @RequestParam(required = false) BigDecimal visa,
                                      @RequestParam(required = false) BigDecimal otrosGastos,
                                      @RequestParam(required = false) BigDecimal pensionUaiMensual,
                                      @RequestParam(required = false) BigDecimal pensionDestinoMensual,
                                      @RequestParam(defaultValue = "false") boolean guardar,
                                      Authentication auth,
                                      Model model) {
        CalculoPresupuestoRequestDTO req = new CalculoPresupuestoRequestDTO(
                destinoProgramaId, pais, ciudad, modalidad, meses,
                pasajes, alojamientoMensual, alimentacionMensual, transporteLocalMensual,
                seguroInternacional, visa, otrosGastos, pensionUaiMensual, pensionDestinoMensual
        );
        model.addAttribute("formulario", req);
        try {
            DesglosePresupuestoDTO desglose = calculadoraService.calcularConDesglosePorcentual(req);
            CalculoPresupuestoResponseDTO res = desglose.resumen();
            model.addAttribute("desglose", desglose);
            model.addAttribute("resultado", res);
            if (guardar) {
                String email = (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName()))
                        ? auth.getName() : null;
                calculadoraService.guardarEstimacion(email, req);
                model.addAttribute("mensajeExito", email != null
                        ? "Estimacion guardada en tu historial de presupuesto."
                        : "Estimacion calculada y registrada. Inicia sesion para consultar tu historial personal.");
            }
        } catch (IllegalArgumentException ex) {
            model.addAttribute("mensajeError", ex.getMessage());
        }
        cargarModeloCalculadora(model, auth);
        return "calculadora";
    }

    private void cargarModeloCalculadora(Model model, Authentication auth) {
        model.addAttribute("destinos", destinoService.listarDestinosActivos());
        model.addAttribute("comparaciones", calculadoraService.compararDestinos(null));
        model.addAttribute("modalidades", Modalidad.values());
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
            model.addAttribute("historial", calculadoraService.listarEstimacionesUsuario(auth.getName()));
        } else {
            model.addAttribute("historial", List.of());
        }
    }

    // ==================== M07: ELEGIBILIDAD Y RANKING O(n log n) ====================
    @GetMapping("/elegibilidad")
    public String elegibilidad(Authentication auth, Model model) {
        model.addAttribute("nivelesIngles", NivelIngles.values());
        model.addAttribute("modalidades", Modalidad.values());
        model.addAttribute("vigentes", convocatoriaService.listarVigentes());

        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
            usuarioService.buscarPorEmail(auth.getName()).ifPresent(u -> {
                EvaluacionElegibilidadRequestDTO pref = new EvaluacionElegibilidadRequestDTO(
                        u.getCarrera(), u.getCicloActual(), u.getPromedioPonderado(),
                        u.getCreditosAprobados(), u.getNivelIngles(), new BigDecimal("2500.00"), null
                );
                model.addAttribute("formulario", pref);
            });
        }
        return "elegibilidad";
    }

    @PostMapping("/elegibilidad")
    public String evaluarElegibilidad(@RequestParam(required = false) String carrera,
                                      @RequestParam(required = false) Integer cicloActual,
                                      @RequestParam(required = false) BigDecimal promedioPonderado,
                                      @RequestParam(required = false) Integer creditosAprobados,
                                      @RequestParam(required = false) NivelIngles nivelIngles,
                                      @RequestParam(required = false) BigDecimal presupuestoDisponibleUsd,
                                      @RequestParam(required = false) Modalidad modalidadPreferida,
                                      Model model) {
        EvaluacionElegibilidadRequestDTO req = new EvaluacionElegibilidadRequestDTO(
                carrera, cicloActual, promedioPonderado, creditosAprobados,
                nivelIngles != null ? nivelIngles : NivelIngles.NINGUNO,
                presupuestoDisponibleUsd, modalidadPreferida
        );
        model.addAttribute("formulario", req);
        model.addAttribute("nivelesIngles", NivelIngles.values());
        model.addAttribute("modalidades", Modalidad.values());
        model.addAttribute("vigentes", convocatoriaService.listarVigentes());
        try {
            EvaluacionElegibilidadResponseDTO eval = elegibilidadService.evaluarPerfil(req);
            model.addAttribute("evaluacion", eval);
        } catch (IllegalArgumentException ex) {
            model.addAttribute("mensajeError", ex.getMessage());
        }
        return "elegibilidad";
    }

    @PostMapping("/elegibilidad/mi-perfil")
    public String evaluarMiPerfil(@RequestParam(required = false) BigDecimal presupuestoDisponibleUsd,
                                  Authentication auth,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            redirectAttributes.addFlashAttribute("mensajeInfo", "Inicia sesion para evaluar automaticamente tu perfil.");
            return "redirect:/login";
        }
        model.addAttribute("nivelesIngles", NivelIngles.values());
        model.addAttribute("modalidades", Modalidad.values());
        model.addAttribute("vigentes", convocatoriaService.listarVigentes());
        try {
            EvaluacionElegibilidadResponseDTO eval = elegibilidadService.evaluarUsuarioAutenticado(
                    auth.getName(), presupuestoDisponibleUsd);
            model.addAttribute("evaluacion", eval);
            usuarioService.buscarPorEmail(auth.getName()).ifPresent(u ->
                    model.addAttribute("formulario", new EvaluacionElegibilidadRequestDTO(
                            u.getCarrera(), u.getCicloActual(), u.getPromedioPonderado(),
                            u.getCreditosAprobados(), u.getNivelIngles(), presupuestoDisponibleUsd, null
                    )));
        } catch (IllegalArgumentException ex) {
            model.addAttribute("mensajeError", ex.getMessage());
        }
        return "elegibilidad";
    }

    // ==================== M08: POSTULACIONES Y SEGUIMIENTO (7 ESTADOS) ====================
    @GetMapping("/postulaciones")
    public String postulaciones(@RequestParam(required = false) Long convocatoriaId,
                                Authentication auth,
                                Model model) {
        model.addAttribute("postulaciones", postulacionService.listarPorEstudiante(auth.getName()));
        model.addAttribute("convocatoriasVigentes", convocatoriaService.listarVigentes());
        model.addAttribute("convocatoriaSeleccionada", convocatoriaId);
        model.addAttribute("estadosFlujo", EstadoPostulacion.values());
        return "postulaciones";
    }

    @PostMapping("/postulaciones/crear")
    public String crearPostulacion(@RequestParam Long convocatoriaId,
                                   @RequestParam BigDecimal porcentajeHomologacionEstimado,
                                   @RequestParam(required = false) String cartaMotivacion,
                                   Authentication auth,
                                   RedirectAttributes redirectAttributes) {
        try {
            var creada = postulacionService.crearPostulacion(auth.getName(),
                    new PostulacionRequestDTO(convocatoriaId, porcentajeHomologacionEstimado, cartaMotivacion));
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Postulacion " + creada.getCodigoPostulacion()
                            + " creada en estado BORRADOR. Sube tus documentos y haz clic en 'Enviar Postulacion'.");
        } catch (IllegalArgumentException | IllegalStateException | SecurityException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/postulaciones";
    }

    @PostMapping("/postulaciones/{id}/enviar")
    public String enviarPostulacion(@PathVariable Long id,
                                    Authentication auth,
                                    RedirectAttributes redirectAttributes) {
        try {
            var enviada = postulacionService.enviarPostulacion(id, auth.getName());
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Postulacion " + enviada.getCodigoPostulacion() + " enviada oficialmente a revision.");
        } catch (IllegalArgumentException | IllegalStateException | SecurityException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/postulaciones";
    }

    @PostMapping("/postulaciones/{id}/subsanar")
    public String subsanarPostulacion(@PathVariable Long id,
                                      @RequestParam String respuestaSubsanacion,
                                      Authentication auth,
                                      RedirectAttributes redirectAttributes) {
        try {
            var subsanada = postulacionService.subsanarPostulacion(id, auth.getName(), respuestaSubsanacion);
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Subsanacion registrada para " + subsanada.getCodigoPostulacion() + ".");
        } catch (IllegalArgumentException | IllegalStateException | SecurityException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/postulaciones";
    }

    // ==================== M09: EXPEDIENTE DIGITAL ====================
    @GetMapping("/expediente")
    public String expediente(@RequestParam(required = false) Long postulacionId,
                             Authentication auth,
                             Model model) {
        boolean esStaff = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_COORDINADOR".equals(a.getAuthority()) || "ROLE_ADMIN".equals(a.getAuthority()));
        model.addAttribute("esStaff", esStaff);
        model.addAttribute("misPostulaciones", postulacionService.listarPorEstudiante(auth.getName()));
        model.addAttribute("postulacionIdSeleccionada", postulacionId);
        model.addAttribute("estadosDocumento", EstadoDocumento.values());
        model.addAttribute("formatosOficiales", expedienteService.listarFormatosInstitucionales());

        if (esStaff) {
            model.addAttribute("todasPostulaciones", postulacionService.listarTodas());
        }

        try {
            if (postulacionId != null) {
                model.addAttribute("documentos",
                        expedienteService.listarDocumentosPorPostulacion(postulacionId, auth.getName()));
            } else {
                model.addAttribute("documentos",
                        expedienteService.listarDocumentosPorEstudiante(auth.getName()));
            }
        } catch (IllegalArgumentException | SecurityException ex) {
            model.addAttribute("mensajeError", ex.getMessage());
            model.addAttribute("documentos", List.of());
        }
        return "expediente";
    }

    @PostMapping("/expediente/subir")
    public String subirDocumento(@RequestParam Long postulacionId,
                                 @RequestParam String tipoDocumento,
                                 @RequestParam("archivo") MultipartFile archivo,
                                 Authentication auth,
                                 RedirectAttributes redirectAttributes) {
        try {
            var doc = expedienteService.subirDocumento(postulacionId, auth.getName(), tipoDocumento, archivo);
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Documento '" + doc.getNombreArchivo() + "' cargado correctamente al expediente digital.");
        } catch (IllegalArgumentException | IllegalStateException | SecurityException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/expediente?postulacionId=" + postulacionId;
    }

    @PostMapping("/expediente/{documentoId}/validar")
    public String validarDocumento(@PathVariable Long documentoId,
                                   @RequestParam EstadoDocumento nuevoEstado,
                                   @RequestParam(required = false) String observacion,
                                   @RequestParam(required = false) Long postulacionId,
                                   Authentication auth,
                                   RedirectAttributes redirectAttributes) {
        try {
            expedienteService.validarDocumento(documentoId, nuevoEstado, observacion, auth.getName());
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Documento actualizado a estado " + nuevoEstado + ".");
        } catch (IllegalArgumentException | SecurityException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return postulacionId != null ? "redirect:/expediente?postulacionId=" + postulacionId : "redirect:/expediente";
    }

    @GetMapping("/expediente/formato/{tipo}")
    public ResponseEntity<byte[]> descargarFormatoInstitucional(@PathVariable String tipo) {
        String nombreArchivo;
        String contenido;
        switch (tipo) {
            case "carta-motivacion" -> {
                nombreArchivo = "UAI-Global-Formato-Carta-Motivacion.txt";
                contenido = """
                        UNIVERSIDAD AUTONOMA DE ICA - DIRECCION DE VINCULACION UNIVERSIDAD-EMPRESA
                        FORMATO OFICIAL: CARTA DE MOTIVACION - MOVILIDAD ACADEMICA UAI GLOBAL 2026
                        ==========================================================================
                        Sede (Chincha / Ica / Huacho): ___________________________
                        Nombres y Apellidos: _____________________________________
                        Codigo de Estudiante: _______________  Ciclo actual: _____
                        Carrera Profesional: _____________________________________
                        Universidad de Destino / Modalidad: ______________________

                        1. Motivacion academica y profesional:
                        [Describe por que deseas participar en esta convocatoria de movilidad UAI]

                        2. Aporte esperado a tu formacion y a la UAI al retornar:
                        [Explica el impacto academico y compromiso de representacion estudiantil]

                        Firma del Estudiante: _____________________   Fecha: ____/____/2026
                        """;
            }
            case "plan-homologacion" -> {
                nombreArchivo = "UAI-Global-Formato-Plan-Homologacion-70.txt";
                contenido = """
                        UNIVERSIDAD AUTONOMA DE ICA - DIRECCION DE VINCULACION Y ESCUELAS PROFESIONALES
                        FORMATO OFICIAL: PROPUESTA DE HOMOLOGACION ACADEMICA (REGLA >= 70%)
                        ================================================================================
                        Estudiante: ____________________________  Codigo: _______________
                        Carrera UAI: ___________________________  Sede: _________________
                        Universidad de Destino: _________________________________________
                        Periodo Semestral (Marzo / Junio): ______________________________

                        CURSOS PROPUESTOS (Minimo obligatorio >= 70% de equivalencia):
                        1. Curso UAI: _____________________ <-> Curso Destino: _____________________
                        2. Curso UAI: _____________________ <-> Curso Destino: _____________________
                        3. Curso UAI: _____________________ <-> Curso Destino: _____________________
                        4. Curso UAI: _____________________ <-> Curso Destino: _____________________
                        5. Curso UAI: _____________________ <-> Curso Destino: _____________________

                        Total Cursos UAI: ___ | Cursos Equivalentes: ___ | % Homologacion: _____%
                        V.B. Director de Escuela: ___________________  Fecha: ____/____/2026
                        """;
            }
            default -> {
                nombreArchivo = "UAI-Global-Carta-Compromiso-Movilidad.txt";
                contenido = """
                        UNIVERSIDAD AUTONOMA DE ICA - UAI GLOBAL (MOVILIDAD A UN CLIC)
                        FORMATO OFICIAL: CARTA DE COMPROMISO DEL POSTULANTE (PREGRADO / COIL)
                        =====================================================================
                        Yo, ________________________________________, estudiante regular de la UAI
                        (Sede Chincha / Ica / Huacho), declaro conocer las condiciones del convenio:
                        1. Mantengo el pago regular de mi pension en la UAI durante el intercambio.
                        2. Asumo los gastos logisticos y de manutencion en modalidad presencial
                           (en modalidad COIL virtual el costo de viaje es USD 0.00).
                        3. Cumplo con cursar entre 6.o y 10.o ciclo y alcanzar >= 70% de homologacion.

                        Firma: ___________________________  DNI: ____________  Fecha: ____/____/2026
                        """;
            }
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + nombreArchivo)
                .contentType(new MediaType("text", "plain", StandardCharsets.UTF_8))
                .body(contenido.getBytes(StandardCharsets.UTF_8));
    }

    // ==================== M10: DOBLE TITULACION Y HOMOLOGACION >= 70% ====================
    @GetMapping("/homologacion")
    public String homologacion(Authentication auth, Model model) {
        cargarModeloHomologacion(auth, model);
        return "homologacion";
    }

    @PostMapping("/homologacion/simular")
    public String simularHomologacion(@RequestParam int totalCursosUai,
                                      @RequestParam int cursosEquivalentes,
                                      Authentication auth,
                                      Model model) {
        model.addAttribute("simTotal", totalCursosUai);
        model.addAttribute("simEquivalentes", cursosEquivalentes);
        try {
            HomologacionResultadoDTO resultado = homologacionService.evaluarPorcentaje(
                    totalCursosUai, cursosEquivalentes);
            model.addAttribute("resultadoSimulacion", resultado);
        } catch (IllegalArgumentException ex) {
            model.addAttribute("mensajeError", ex.getMessage());
        }
        cargarModeloHomologacion(auth, model);
        return "homologacion";
    }

    @PostMapping("/homologacion/solicitar")
    public String crearSolicitudHomologacion(@RequestParam Long convenioId,
                                             @RequestParam(required = false) Long postulacionId,
                                             @RequestParam Modalidad modalidad,
                                             @RequestParam String carreraUai,
                                             @RequestParam String programaDestino,
                                             @RequestParam Integer totalCursosUai,
                                             @RequestParam Integer cursosEquivalentes,
                                             @RequestParam(required = false) String detalleEquivalenciasJson,
                                             Authentication auth,
                                             RedirectAttributes redirectAttributes) {
        try {
            var sol = homologacionService.crearSolicitud(auth.getName(), new HomologacionRequestDTO(
                    convenioId, postulacionId, modalidad, carreraUai, programaDestino,
                    totalCursosUai, cursosEquivalentes, detalleEquivalenciasJson
            ));
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Solicitud " + sol.getCodigoSolicitud() + " registrada con "
                            + sol.getPorcentajeHomologacion() + "% de homologacion.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/homologacion";
    }

    private void cargarModeloHomologacion(Authentication auth, Model model) {
        model.addAttribute("solicitudes", homologacionService.listarPorEstudiante(auth.getName()));
        model.addAttribute("dobleTitulacion", homologacionService.listarProgramasDobleTitulacion());
        model.addAttribute("programasPosgrado", homologacionService.listarProgramasPosgrado());
        model.addAttribute("conveniosActivos", convenioService.listarActivos());
        model.addAttribute("misPostulaciones", postulacionService.listarPorEstudiante(auth.getName()));
        model.addAttribute("modalidades", Modalidad.values());
    }

    // ==================== M05: NOTIFICACIONES Y ALERTAS ====================
    @GetMapping("/notificaciones")
    public String notificaciones(Authentication auth, Model model) {
        model.addAttribute("notificaciones", notificacionService.listarPorUsuario(auth.getName()));
        model.addAttribute("totalNoLeidas", notificacionService.contarNoLeidas(auth.getName()));
        return "notificaciones";
    }

    @PostMapping("/notificaciones/{id}/leer")
    public String marcarNotificacionLeida(@PathVariable Long id,
                                          Authentication auth,
                                          RedirectAttributes redirectAttributes) {
        try {
            notificacionService.marcarComoLeida(id, auth.getName());
            redirectAttributes.addFlashAttribute("mensajeExito", "Notificacion marcada como leida.");
        } catch (IllegalArgumentException | SecurityException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/notificaciones";
    }

    @PostMapping("/notificaciones/leer-todas")
    public String marcarTodasLeidas(Authentication auth, RedirectAttributes redirectAttributes) {
        try {
            notificacionService.marcarTodasComoLeidas(auth.getName());
            redirectAttributes.addFlashAttribute("mensajeExito", "Todas las notificaciones fueron marcadas como leidas.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/notificaciones";
    }

    // ==================== M12: PANEL ADMINISTRATIVO ====================
    @GetMapping("/admin")
    public String admin(@RequestParam(required = false) Long convocatoriaDesempateId,
                        Authentication auth,
                        Model model) {
        model.addAttribute("estadisticas", estadisticaService.obtenerEstadisticasInstitucionales());
        model.addAttribute("postulaciones", postulacionService.listarTodas());
        model.addAttribute("solicitudesHomologacion", homologacionService.listarTodas());
        model.addAttribute("convenios", convenioService.listarTodos());
        model.addAttribute("convocatorias", convocatoriaService.listarTodas());
        model.addAttribute("destinos", destinoService.listarDestinosActivos());
        model.addAttribute("estadosPostulacion", EstadoPostulacion.values());
        model.addAttribute("estadosConvenio", EstadoConvenio.values());
        model.addAttribute("alcances", AlcanceConvenio.values());
        model.addAttribute("modalidades", Modalidad.values());
        model.addAttribute("periodos", PeriodoSemestral.values());
        model.addAttribute("estadosConvocatoria", EstadoConvocatoria.values());
        model.addAttribute("nivelesIngles", NivelIngles.values());
        model.addAttribute("roles", Rol.values());

        boolean esAdmin = auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        if (esAdmin) {
            model.addAttribute("usuarios", usuarioService.listarTodos());
        }

        if (convocatoriaDesempateId != null) {
            model.addAttribute("convocatoriaDesempateId", convocatoriaDesempateId);
            model.addAttribute("rankingDesempate",
                    postulacionService.ordenarPorMeritoDesempate(convocatoriaDesempateId));
        }
        return "admin";
    }

    @PostMapping("/admin/postulaciones/{id}/revisar")
    public String revisarPostulacion(@PathVariable Long id,
                                     @RequestParam EstadoPostulacion nuevoEstado,
                                     @RequestParam(required = false) String observaciones,
                                     Authentication auth,
                                     RedirectAttributes redirectAttributes) {
        try {
            var rev = postulacionService.revisarPostulacion(id, auth.getName(),
                    new RevisionPostulacionDTO(nuevoEstado, observaciones));
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Postulacion " + rev.getCodigoPostulacion() + " actualizada a estado " + rev.getEstado() + ".");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/convenios/guardar")
    public String guardarConvenio(@RequestParam String codigo,
                                  @RequestParam String universidadSocia,
                                  @RequestParam String pais,
                                  @RequestParam String ciudad,
                                  @RequestParam AlcanceConvenio alcance,
                                  @RequestParam EstadoConvenio estado,
                                  @RequestParam(defaultValue = "TODAS") String carrerasAplicables,
                                  @RequestParam(defaultValue = "PRESENCIAL,COIL") String modalidadesPermitidas,
                                  @RequestParam(defaultValue = "false") boolean permiteDobleTitulacion,
                                  @RequestParam(defaultValue = "true") boolean permiteCoil,
                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
                                  @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
                                  @RequestParam(required = false) String beneficios,
                                  @RequestParam(required = false) String descripcion,
                                  @RequestParam(required = false) String sitioWeb,
                                  @RequestParam(required = false) String contactoInstitucional,
                                  Authentication auth,
                                  RedirectAttributes redirectAttributes) {
        try {
            Convenio c = new Convenio();
            c.setCodigo(codigo.trim().toUpperCase());
            c.setUniversidadSocia(universidadSocia.trim());
            c.setPais(pais.trim());
            c.setCiudad(ciudad.trim());
            c.setAlcance(alcance);
            c.setEstado(estado);
            c.setCarrerasAplicables(carrerasAplicables);
            c.setModalidadesPermitidas(modalidadesPermitidas);
            c.setPermiteDobleTitulacion(permiteDobleTitulacion);
            c.setPermiteCoil(permiteCoil);
            c.setFechaInicio(fechaInicio);
            c.setFechaFin(fechaFin);
            c.setBeneficios(beneficios);
            c.setDescripcion(descripcion);
            c.setSitioWeb(sitioWeb);
            c.setContactoInstitucional(contactoInstitucional);
            convenioService.guardarConvenio(c, auth.getName());
            redirectAttributes.addFlashAttribute("mensajeExito", "Convenio " + c.getCodigo() + " guardado correctamente.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", "No se pudo guardar el convenio: " + ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/convenios/{id}/estado")
    public String cambiarEstadoConvenio(@PathVariable Long id,
                                        @RequestParam EstadoConvenio nuevoEstado,
                                        Authentication auth,
                                        RedirectAttributes redirectAttributes) {
        try {
            convenioService.cambiarEstado(id, nuevoEstado, auth.getName());
            redirectAttributes.addFlashAttribute("mensajeExito", "Estado del convenio actualizado a " + nuevoEstado + ".");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/convocatorias/guardar")
    public String guardarConvocatoria(@RequestParam String codigo,
                                      @RequestParam String titulo,
                                      @RequestParam Long convenioId,
                                      @RequestParam(required = false) Long destinoProgramaId,
                                      @RequestParam Modalidad modalidad,
                                      @RequestParam PeriodoSemestral periodoSemestral,
                                      @RequestParam Integer anio,
                                      @RequestParam(defaultValue = "TODAS") String carrerasElegibles,
                                      @RequestParam(defaultValue = "6") Integer cicloMinimo,
                                      @RequestParam(defaultValue = "13.50") BigDecimal promedioMinimo,
                                      @RequestParam(defaultValue = "100") Integer creditosMinimos,
                                      @RequestParam(defaultValue = "NINGUNO") NivelIngles nivelInglesMinimo,
                                      @RequestParam(defaultValue = "70.00") BigDecimal porcentajeHomologacionMinimo,
                                      @RequestParam(defaultValue = "5") Integer vacantesTotales,
                                      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaApertura,
                                      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaCierre,
                                      @RequestParam(defaultValue = "ABIERTA") EstadoConvocatoria estado,
                                      @RequestParam(required = false) String requisitosTexto,
                                      @RequestParam(required = false) String documentosRequeridos,
                                      @RequestParam(defaultValue = "false") boolean destacada,
                                      Authentication auth,
                                      RedirectAttributes redirectAttributes) {
        try {
            Convocatoria conv = new Convocatoria();
            conv.setCodigo(codigo.trim().toUpperCase());
            conv.setTitulo(titulo.trim());
            conv.setConvenio(convenioService.obtenerPorId(convenioId));
            if (destinoProgramaId != null) {
                conv.setDestinoPrograma(destinoService.obtenerPorId(destinoProgramaId));
            }
            conv.setModalidad(modalidad);
            conv.setPeriodoSemestral(periodoSemestral);
            conv.setAnio(anio);
            conv.setCarrerasElegibles(carrerasElegibles);
            conv.setCicloMinimo(cicloMinimo);
            conv.setPromedioMinimo(promedioMinimo);
            conv.setCreditosMinimos(creditosMinimos);
            conv.setNivelInglesMinimo(nivelInglesMinimo);
            conv.setPorcentajeHomologacionMinimo(porcentajeHomologacionMinimo);
            conv.setVacantesTotales(vacantesTotales);
            conv.setVacantesDisponibles(vacantesTotales);
            conv.setFechaApertura(fechaApertura);
            conv.setFechaCierre(fechaCierre);
            conv.setEstado(estado);
            conv.setRequisitosTexto(requisitosTexto);
            conv.setDocumentosRequeridos(documentosRequeridos);
            conv.setDestacada(destacada);
            convocatoriaService.guardarConvocatoria(conv, auth.getName());
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Convocatoria " + conv.getCodigo() + " publicada correctamente.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", "No se pudo guardar la convocatoria: " + ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/convocatorias/{id}/estado")
    public String cambiarEstadoConvocatoria(@PathVariable Long id,
                                            @RequestParam EstadoConvocatoria nuevoEstado,
                                            Authentication auth,
                                            RedirectAttributes redirectAttributes) {
        try {
            Convocatoria conv = convocatoriaService.obtenerPorId(id);
            conv.setEstado(nuevoEstado);
            convocatoriaService.guardarConvocatoria(conv, auth.getName());
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Convocatoria " + conv.getCodigo() + " actualizada a estado " + nuevoEstado + ".");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/destinos/guardar")
    public String guardarDestino(@RequestParam Long convenioId,
                                 @RequestParam String nombrePrograma,
                                 @RequestParam String pais,
                                 @RequestParam String ciudad,
                                 @RequestParam Modalidad modalidad,
                                 @RequestParam(defaultValue = "5") Integer duracionMeses,
                                 @RequestParam(defaultValue = "Espanol") String idiomaRequerido,
                                 @RequestParam(defaultValue = "NINGUNO") NivelIngles nivelInglesMinimo,
                                 @RequestParam(defaultValue = "200.00") BigDecimal pensionUaiMensual,
                                 @RequestParam(defaultValue = "1500.00") BigDecimal pensionDestinoMensual,
                                 @RequestParam(defaultValue = "0.00") BigDecimal costoPasajesRef,
                                 @RequestParam(defaultValue = "0.00") BigDecimal costoAlojamientoMensualRef,
                                 @RequestParam(defaultValue = "0.00") BigDecimal costoAlimentacionMensualRef,
                                 @RequestParam(defaultValue = "0.00") BigDecimal costoTransporteMensualRef,
                                 @RequestParam(defaultValue = "0.00") BigDecimal costoSeguroRef,
                                 @RequestParam(defaultValue = "0.00") BigDecimal costoVisaRef,
                                 @RequestParam(defaultValue = "0.00") BigDecimal costoOtrosRef,
                                 @RequestParam(required = false) String tipoAlojamiento,
                                 @RequestParam(required = false) String descripcionAcademica,
                                 Authentication auth,
                                 RedirectAttributes redirectAttributes) {
        try {
            DestinoPrograma d = new DestinoPrograma();
            d.setConvenio(convenioService.obtenerPorId(convenioId));
            d.setNombrePrograma(nombrePrograma.trim());
            d.setPais(pais.trim());
            d.setCiudad(ciudad.trim());
            d.setModalidad(modalidad);
            d.setDuracionMeses(duracionMeses);
            d.setIdiomaRequerido(idiomaRequerido);
            d.setNivelInglesMinimo(nivelInglesMinimo);
            d.setPensionUaiMensual(pensionUaiMensual);
            d.setPensionDestinoMensual(pensionDestinoMensual);
            d.setCostoPasajesRef(costoPasajesRef);
            d.setCostoAlojamientoMensualRef(costoAlojamientoMensualRef);
            d.setCostoAlimentacionMensualRef(costoAlimentacionMensualRef);
            d.setCostoTransporteMensualRef(costoTransporteMensualRef);
            d.setCostoSeguroRef(costoSeguroRef);
            d.setCostoVisaRef(costoVisaRef);
            d.setCostoOtrosRef(costoOtrosRef);
            d.setTipoAlojamiento(tipoAlojamiento);
            d.setDescripcionAcademica(descripcionAcademica);
            d.setActivo(Boolean.TRUE);
            destinoService.guardarDestino(d, auth.getName());
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Destino '" + d.getNombrePrograma() + "' guardado correctamente.");
        } catch (RuntimeException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", "No se pudo guardar el destino: " + ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/usuarios/{id}/rol")
    public String cambiarRolUsuario(@PathVariable Long id,
                                    @RequestParam Rol nuevoRol,
                                    Authentication auth,
                                    RedirectAttributes redirectAttributes) {
        try {
            usuarioService.cambiarRol(id, nuevoRol, auth.getName());
            redirectAttributes.addFlashAttribute("mensajeExito", "Rol actualizado correctamente a " + nuevoRol + ".");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/homologaciones/{id}/revisar")
    public String revisarHomologacion(@PathVariable Long id,
                                      @RequestParam EstadoPostulacion nuevoEstado,
                                      @RequestParam(required = false) String observacion,
                                      Authentication auth,
                                      RedirectAttributes redirectAttributes) {
        try {
            var sol = homologacionService.revisarSolicitud(id, nuevoEstado, observacion, auth.getName());
            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Solicitud de homologacion " + sol.getCodigoSolicitud() + " actualizada a " + sol.getEstado() + ".");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/alertas/generar")
    public String generarAlertasFechasLimite(RedirectAttributes redirectAttributes) {
        int generadas = notificacionService.generarAlertasFechasLimite();
        redirectAttributes.addFlashAttribute("mensajeExito",
                "Se generaron " + generadas + " alertas automaticas para convocatorias proximas a vencer.");
        return "redirect:/admin";
    }

    // ==================== M13: ESTADISTICAS E INDICADORES (CHART.JS) ====================
    @GetMapping("/estadisticas")
    public String estadisticas(Model model) {
        ResumenTasaAprobacionDTO resumenTasas = estadisticaService.obtenerEstadisticasConTasas();
        model.addAttribute("resumenTasas", resumenTasas);
        model.addAttribute("estadisticas", resumenTasas.estadisticas());
        return "estadisticas";
    }

    // ==================== M15: AUDITORIA Y PARAMETROS ====================
    @GetMapping("/auditoria")
    public String auditoria(Model model) {
        model.addAttribute("eventosAuditoria", auditoriaService.listarUltimosEventos());
        model.addAttribute("parametros", auditoriaService.listarParametros());
        return "auditoria";
    }

    @PostMapping("/auditoria/parametros")
    public String actualizarParametro(@RequestParam String clave,
                                      @RequestParam String valor,
                                      Authentication auth,
                                      RedirectAttributes redirectAttributes) {
        try {
            auditoriaService.actualizarParametro(clave, valor, auth.getName());
            redirectAttributes.addFlashAttribute("mensajeExito", "Parametro '" + clave + "' actualizado.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/auditoria";
    }
}
