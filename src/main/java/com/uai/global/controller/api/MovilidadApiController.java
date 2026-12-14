package com.uai.global.controller.api;

import com.uai.global.dto.EstadisticasInstitucionalesDTO;
import com.uai.global.dto.FiltroConvenioDTO;
import com.uai.global.dto.FiltroConvocatoriaDTO;
import com.uai.global.dto.FormatoExpedienteDTO;
import com.uai.global.dto.HomologacionRequestDTO;
import com.uai.global.dto.HomologacionResultadoDTO;
import com.uai.global.dto.PortalResumenDTO;
import com.uai.global.dto.PostulacionRequestDTO;
import com.uai.global.dto.ResumenTasaAprobacionDTO;
import com.uai.global.dto.RevisionPostulacionDTO;
import com.uai.global.model.AuditoriaLog;
import com.uai.global.model.Convenio;
import com.uai.global.model.Convocatoria;
import com.uai.global.model.DestinoPrograma;
import com.uai.global.model.DocumentoExpediente;
import com.uai.global.model.EstadoDocumento;
import com.uai.global.model.Modalidad;
import com.uai.global.model.Notificacion;
import com.uai.global.model.ParametroSistema;
import com.uai.global.model.Postulacion;
import com.uai.global.model.SolicitudHomologacion;
import com.uai.global.service.AuditoriaService;
import com.uai.global.service.ConvenioService;
import com.uai.global.service.ConvocatoriaService;
import com.uai.global.service.DestinoService;
import com.uai.global.service.EstadisticaService;
import com.uai.global.service.ExpedienteService;
import com.uai.global.service.HomologacionService;
import com.uai.global.service.NotificacionService;
import com.uai.global.service.PortalService;
import com.uai.global.service.PostulacionService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * Endpoints REST completos para M01, M03, M04, M05, M08, M09, M10, M11, M12, M13 y M15.
 */
@RestController
@RequestMapping("/api")
public class MovilidadApiController {

    private final PortalService portalService;
    private final ConvenioService convenioService;
    private final ConvocatoriaService convocatoriaService;
    private final DestinoService destinoService;
    private final EstadisticaService estadisticaService;
    private final PostulacionService postulacionService;
    private final ExpedienteService expedienteService;
    private final HomologacionService homologacionService;
    private final NotificacionService notificacionService;
    private final AuditoriaService auditoriaService;

    public MovilidadApiController(PortalService portalService,
                                  ConvenioService convenioService,
                                  ConvocatoriaService convocatoriaService,
                                  DestinoService destinoService,
                                  EstadisticaService estadisticaService,
                                  PostulacionService postulacionService,
                                  ExpedienteService expedienteService,
                                  HomologacionService homologacionService,
                                  NotificacionService notificacionService,
                                  AuditoriaService auditoriaService) {
        this.portalService = portalService;
        this.convenioService = convenioService;
        this.convocatoriaService = convocatoriaService;
        this.destinoService = destinoService;
        this.estadisticaService = estadisticaService;
        this.postulacionService = postulacionService;
        this.expedienteService = expedienteService;
        this.homologacionService = homologacionService;
        this.notificacionService = notificacionService;
        this.auditoriaService = auditoriaService;
    }

    // ================= M01 / M03 / M04 / M11 (Publicos) =================

    @GetMapping("/convenios")
    public List<Convenio> listarConvenios(FiltroConvenioDTO filtro) {
        return convenioService.filtrarConvenios(filtro);
    }

    @GetMapping("/convenios/{id}")
    public Convenio obtenerConvenio(@PathVariable Long id) {
        return convenioService.obtenerPorId(id);
    }

    @GetMapping("/convenios/paises")
    public List<String> listarPaises() {
        return convenioService.listarPaisesDisponibles();
    }

    @GetMapping("/convenios/resumen-portal")
    public PortalResumenDTO obtenerResumenPortal() {
        return portalService.obtenerResumenPortal();
    }

    @GetMapping("/convocatorias")
    public List<Convocatoria> listarConvocatorias(FiltroConvocatoriaDTO filtro) {
        return convocatoriaService.filtrarConvocatorias(filtro);
    }

    @GetMapping("/convocatorias/proximas-vencer")
    public List<Convocatoria> listarProximasAVencer(@RequestParam(defaultValue = "15") int dias) {
        return convocatoriaService.obtenerProximasAVencer(dias);
    }

    @GetMapping("/destinos")
    public List<DestinoPrograma> listarDestinos(@RequestParam(required = false) String pais,
                                                @RequestParam(required = false) String universidad,
                                                @RequestParam(required = false) Modalidad modalidad,
                                                @RequestParam(required = false) Integer duracionMaxMeses) {
        return destinoService.buscarDestinos(pais, universidad, modalidad, duracionMaxMeses);
    }

    @GetMapping("/destinos/{id}")
    public DestinoPrograma obtenerDestino(@PathVariable Long id) {
        return destinoService.obtenerPorId(id);
    }

    // ================= M13 Estadisticas (COORDINADOR / ADMIN) =================

    @GetMapping("/estadisticas")
    public EstadisticasInstitucionalesDTO obtenerEstadisticas() {
        return estadisticaService.obtenerEstadisticasInstitucionales();
    }

    @GetMapping("/estadisticas/resumen")
    public ResumenTasaAprobacionDTO obtenerEstadisticasConTasas() {
        return estadisticaService.obtenerEstadisticasConTasas();
    }

    @GetMapping({"/estadisticas/export.csv", "/estadisticas/exportar-csv"})
    public ResponseEntity<String> exportarCsv(Authentication auth) {
        String csv = estadisticaService.exportarResumenCsv();
        if (auth != null) {
            auditoriaService.registrarEvento(auth.getName(), "COORDINADOR", "EXPORTAR_CSV",
                    "ESTADISTICAS", "RESUMEN", "Exportacion CSV de indicadores reales UAI Global", "127.0.0.1");
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=uai-global-estadisticas.csv")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csv);
    }

    // ================= M08 Postulaciones (Autenticados) =================

    @PostMapping("/postulaciones")
    public Postulacion crearPostulacion(@Valid @RequestBody PostulacionRequestDTO request,
                                        Authentication auth) {
        return postulacionService.crearPostulacion(auth.getName(), request);
    }

    @GetMapping("/postulaciones/mias")
    public List<Postulacion> misPostulaciones(Authentication auth) {
        return postulacionService.listarPorEstudiante(auth.getName());
    }

    @PostMapping("/postulaciones/{id}/enviar")
    public Postulacion enviarPostulacion(@PathVariable Long id, Authentication auth) {
        return postulacionService.enviarPostulacion(id, auth.getName());
    }

    @PostMapping("/postulaciones/{id}/subsanar")
    public Postulacion subsanarPostulacion(@PathVariable Long id,
                                           @RequestBody Map<String, String> body,
                                           Authentication auth) {
        return postulacionService.subsanarPostulacion(id, auth.getName(), body.getOrDefault("respuesta", ""));
    }

    // ================= M09 Expediente Digital (Autenticados) =================

    @GetMapping("/expediente/formatos")
    public List<FormatoExpedienteDTO> listarFormatos() {
        return expedienteService.listarFormatosInstitucionales();
    }

    @GetMapping("/expediente/formatos/{codigo}")
    public ResponseEntity<byte[]> descargarFormato(@PathVariable String codigo) {
        FormatoExpedienteDTO meta = expedienteService.obtenerMetadatosFormato(codigo);
        byte[] bytes = expedienteService.descargarFormatoPlantilla(codigo);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + meta.nombreArchivoDescarga())
                .contentType(MediaType.TEXT_PLAIN)
                .body(bytes);
    }

    @GetMapping("/expediente/postulacion/{postulacionId}")
    public List<DocumentoExpediente> listarDocumentosPostulacion(@PathVariable Long postulacionId,
                                                                 Authentication auth) {
        return expedienteService.listarDocumentosPorPostulacion(postulacionId, auth.getName());
    }

    @PostMapping("/expediente/postulacion/{postulacionId}")
    public DocumentoExpediente subirDocumento(@PathVariable Long postulacionId,
                                              @RequestParam String tipoDocumento,
                                              @RequestParam("archivo") MultipartFile archivo,
                                              Authentication auth) {
        return expedienteService.subirDocumento(postulacionId, auth.getName(), tipoDocumento, archivo);
    }

    @GetMapping("/expediente/{documentoId}/descargar")
    public ResponseEntity<byte[]> descargarDocumento(@PathVariable Long documentoId, Authentication auth) {
        DocumentoExpediente doc = expedienteService.obtenerDocumentoConPermiso(documentoId, auth.getName());
        byte[] contenido = expedienteService.obtenerBytesDocumento(documentoId, auth.getName());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + doc.getNombreArchivo())
                .contentType(MediaType.parseMediaType(doc.getTipoMime()))
                .body(contenido);
    }

    // ================= M10 Homologacion y Doble Titulacion =================

    @PostMapping("/homologacion/evaluar")
    public HomologacionResultadoDTO evaluarHomologacion(@RequestParam int totalCursos,
                                                        @RequestParam int equivalentes) {
        return homologacionService.evaluarPorcentaje(totalCursos, equivalentes);
    }

    @PostMapping("/homologacion/solicitudes")
    public SolicitudHomologacion crearSolicitudHomologacion(@Valid @RequestBody HomologacionRequestDTO request,
                                                            Authentication auth) {
        return homologacionService.crearSolicitud(auth.getName(), request);
    }

    @GetMapping("/homologacion/mias")
    public List<SolicitudHomologacion> misHomologaciones(Authentication auth) {
        return homologacionService.listarPorEstudiante(auth.getName());
    }

    @GetMapping("/homologacion/doble-titulacion")
    public List<DestinoPrograma> listarDobleTitulacion() {
        return homologacionService.listarProgramasDobleTitulacion();
    }

    // ================= M05 Notificaciones =================

    @GetMapping("/notificaciones")
    public List<Notificacion> misNotificaciones(Authentication auth) {
        return notificacionService.listarPorUsuario(auth.getName());
    }

    @GetMapping("/notificaciones/no-leidas")
    public Map<String, Long> contarNoLeidas(Authentication auth) {
        return Map.of("noLeidas", notificacionService.contarNoLeidas(auth.getName()));
    }

    @PostMapping("/notificaciones/{id}/leer")
    public ResponseEntity<Void> marcarLeida(@PathVariable Long id, Authentication auth) {
        notificacionService.marcarComoLeida(id, auth.getName());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/notificaciones/leer-todas")
    public ResponseEntity<Void> marcarTodasLeidas(Authentication auth) {
        notificacionService.marcarTodasComoLeidas(auth.getName());
        return ResponseEntity.noContent().build();
    }

    // ================= M12 Panel Admin / Coordinacion =================

    @PostMapping("/admin/postulaciones/{id}/revisar")
    public Postulacion revisarPostulacion(@PathVariable Long id,
                                          @Valid @RequestBody RevisionPostulacionDTO revision,
                                          Authentication auth) {
        return postulacionService.revisarPostulacion(id, auth.getName(), revision);
    }

    @GetMapping("/admin/convocatorias/{convocatoriaId}/merito")
    public List<Postulacion> ordenMeritoDesempate(@PathVariable Long convocatoriaId) {
        return postulacionService.ordenarPorMeritoDesempate(convocatoriaId);
    }

    @PostMapping("/admin/documentos/{documentoId}/validar")
    public DocumentoExpediente validarDocumento(@PathVariable Long documentoId,
                                                @RequestParam EstadoDocumento estado,
                                                @RequestParam(required = false) String observacion,
                                                Authentication auth) {
        return expedienteService.validarDocumento(documentoId, estado, observacion, auth.getName());
    }

    @PostMapping("/admin/convenios")
    public Convenio guardarConvenio(@RequestBody Convenio convenio, Authentication auth) {
        return convenioService.guardarConvenio(convenio, auth.getName());
    }

    @PostMapping("/admin/convocatorias")
    public Convocatoria guardarConvocatoria(@RequestBody Convocatoria convocatoria, Authentication auth) {
        return convocatoriaService.guardarConvocatoria(convocatoria, auth.getName());
    }

    @PostMapping("/admin/notificaciones/generar-alertas")
    public Map<String, Integer> generarAlertas() {
        return Map.of("alertasGeneradas", notificacionService.generarAlertasFechasLimite());
    }

    // ================= M15 Auditoria y Parametros (ADMIN) =================

    @GetMapping("/auditoria/eventos")
    public List<AuditoriaLog> ultimosEventosAuditoria() {
        return auditoriaService.listarUltimosEventos();
    }

    @GetMapping("/auditoria/parametros")
    public List<ParametroSistema> listarParametros() {
        return auditoriaService.listarParametros();
    }
}
