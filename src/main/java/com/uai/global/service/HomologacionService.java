package com.uai.global.service;

import com.uai.global.dto.HomologacionRequestDTO;
import com.uai.global.dto.HomologacionResultadoDTO;
import com.uai.global.model.Convenio;
import com.uai.global.model.DestinoPrograma;
import com.uai.global.model.EstadoPostulacion;
import com.uai.global.model.Modalidad;
import com.uai.global.model.Postulacion;
import com.uai.global.model.SolicitudHomologacion;
import com.uai.global.model.Usuario;
import com.uai.global.repository.ConvenioRepository;
import com.uai.global.repository.DestinoProgramaRepository;
import com.uai.global.repository.PostulacionRepository;
import com.uai.global.repository.SolicitudHomologacionRepository;
import com.uai.global.repository.UsuarioRepository;
import com.uai.global.validator.MovilidadValidator;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * M10 - Doble titulacion, posgrado y evaluacion orientativa de homologacion academica (regla estricta >= 70%).
 */
@Service
public class HomologacionService {

    private final SolicitudHomologacionRepository homologacionRepository;
    private final UsuarioRepository usuarioRepository;
    private final ConvenioRepository convenioRepository;
    private final PostulacionRepository postulacionRepository;
    private final DestinoProgramaRepository destinoProgramaRepository;
    private final MovilidadValidator validator;
    private final NotificacionService notificacionService;
    private final AuditoriaService auditoriaService;

    public HomologacionService(SolicitudHomologacionRepository homologacionRepository,
                               UsuarioRepository usuarioRepository,
                               ConvenioRepository convenioRepository,
                               PostulacionRepository postulacionRepository,
                               DestinoProgramaRepository destinoProgramaRepository,
                               MovilidadValidator validator,
                               NotificacionService notificacionService,
                               AuditoriaService auditoriaService) {
        this.homologacionRepository = homologacionRepository;
        this.usuarioRepository = usuarioRepository;
        this.convenioRepository = convenioRepository;
        this.postulacionRepository = postulacionRepository;
        this.destinoProgramaRepository = destinoProgramaRepository;
        this.validator = validator;
        this.notificacionService = notificacionService;
        this.auditoriaService = auditoriaService;
    }

    /**
     * Complejidad O(1): evalua la regla obligatoria UAI de >= 70.0% de homologacion curricular
     * usando aritmetica exacta BigDecimal con redondeo HALF_UP.
     */
    public HomologacionResultadoDTO evaluarPorcentaje(int totalCursosUai, int cursosEquivalentes) {
        if (totalCursosUai <= 0 || cursosEquivalentes < 0 || cursosEquivalentes > totalCursosUai) {
            throw new IllegalArgumentException("Cantidad de cursos invalida para evaluar homologacion.");
        }
        BigDecimal porcentaje = BigDecimal.valueOf(cursosEquivalentes)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(totalCursosUai), 2, RoundingMode.HALF_UP);
        boolean cumple = validator.cumpleHomologacionMinima(porcentaje);
        String diagnostico = cumple
                ? "Evaluacion orientativa FAVORABLE (" + porcentaje + "% >= 70.0%): cumple el minimo para no perder el ciclo academico."
                : "Evaluacion orientativa INSUFICIENTE (" + porcentaje + "% < 70.0%): existe riesgo de perder el ciclo; revise asignaturas electivas o modalidad COIL.";
        return new HomologacionResultadoDTO(porcentaje, cumple, diagnostico);
    }

    @Transactional
    public SolicitudHomologacion crearSolicitud(String emailEstudiante, HomologacionRequestDTO request) {
        Usuario estudiante = usuarioRepository.findByEmailIgnoreCase(emailEstudiante)
                .orElseThrow(() -> new IllegalArgumentException("Estudiante no encontrado: " + emailEstudiante));
        Convenio convenio = convenioRepository.findById(request.convenioId())
                .orElseThrow(() -> new IllegalArgumentException("Convenio no encontrado: " + request.convenioId()));
        Postulacion postulacion = request.postulacionId() != null
                ? postulacionRepository.findById(request.postulacionId()).orElse(null)
                : null;

        HomologacionResultadoDTO resultado = evaluarPorcentaje(request.totalCursosUai(), request.cursosEquivalentes());

        SolicitudHomologacion sol = new SolicitudHomologacion();
        sol.setCodigoSolicitud("HOM-2026-" + UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase());
        sol.setEstudiante(estudiante);
        sol.setConvenio(convenio);
        sol.setPostulacion(postulacion);
        sol.setModalidad(request.modalidad());
        sol.setCarreraUai(request.carreraUai());
        sol.setProgramaDestino(request.programaDestino());
        sol.setTotalCursosUai(request.totalCursosUai());
        sol.setCursosEquivalentes(request.cursosEquivalentes());
        sol.setPorcentajeHomologacion(resultado.porcentajeHomologacion());
        sol.setCumpleMinimo70(resultado.cumpleMinimo70());
        sol.setDetalleEquivalenciasJson(request.detalleEquivalenciasJson());
        sol.setEstado(EstadoPostulacion.ENVIADA);
        sol.setObservacionAcademica(resultado.diagnosticoOrientativo());
        sol.setFechaSolicitud(LocalDateTime.now());

        SolicitudHomologacion guardada = homologacionRepository.save(sol);
        auditoriaService.registrarEvento(emailEstudiante, "ESTUDIANTE", "CREAR_SOLICITUD_HOMOLOGACION",
                "SOLICITUD_HOMOLOGACION", guardada.getCodigoSolicitud(),
                "Porcentaje calculado: " + resultado.porcentajeHomologacion() + "% (cumple70=" + resultado.cumpleMinimo70() + ")",
                "127.0.0.1");
        return guardada;
    }

    @Transactional
    public SolicitudHomologacion revisarSolicitud(Long solicitudId, EstadoPostulacion nuevoEstado,
                                                  String observacion, String emailEvaluador) {
        SolicitudHomologacion sol = homologacionRepository.findById(solicitudId)
                .orElseThrow(() -> new IllegalArgumentException("Solicitud de homologacion no encontrada: " + solicitudId));
        sol.setEstado(nuevoEstado);
        sol.setObservacionAcademica(observacion);
        sol.setFechaEvaluacion(LocalDateTime.now());
        SolicitudHomologacion guardada = homologacionRepository.save(sol);

        notificacionService.crearNotificacion(
                sol.getEstudiante(),
                "Homologacion " + guardada.getCodigoSolicitud() + " -> " + nuevoEstado,
                observacion != null && !observacion.isBlank() ? observacion : "Estado academico actualizado.",
                "CAMBIO_ESTADO",
                "/homologacion"
        );
        auditoriaService.registrarEvento(emailEvaluador, "COORDINADOR", "REVISAR_HOMOLOGACION",
                "SOLICITUD_HOMOLOGACION", guardada.getCodigoSolicitud(),
                "Estado actualizado a " + nuevoEstado, "127.0.0.1");
        return guardada;
    }

    @Transactional(readOnly = true)
    public List<SolicitudHomologacion> listarPorEstudiante(String emailEstudiante) {
        return usuarioRepository.findByEmailIgnoreCase(emailEstudiante)
                .map(u -> homologacionRepository.findByEstudianteIdOrderByFechaSolicitudDesc(u.getId()))
                .orElse(List.of());
    }

    @Transactional(readOnly = true)
    public List<SolicitudHomologacion> listarTodas() {
        return homologacionRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<DestinoPrograma> listarProgramasDobleTitulacion() {
        return destinoProgramaRepository.findByModalidadAndActivoTrue(Modalidad.DOBLE_TITULACION);
    }

    @Transactional(readOnly = true)
    public List<DestinoPrograma> listarProgramasPosgrado() {
        return destinoProgramaRepository.findByModalidadAndActivoTrue(Modalidad.POSGRADO);
    }
}
