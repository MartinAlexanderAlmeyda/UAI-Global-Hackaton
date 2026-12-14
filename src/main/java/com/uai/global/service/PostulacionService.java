package com.uai.global.service;

import com.uai.global.dto.PostulacionRequestDTO;
import com.uai.global.dto.RevisionPostulacionDTO;
import com.uai.global.model.Convocatoria;
import com.uai.global.model.EstadoConvocatoria;
import com.uai.global.model.EstadoPostulacion;
import com.uai.global.model.Postulacion;
import com.uai.global.model.Usuario;
import com.uai.global.repository.ConvocatoriaRepository;
import com.uai.global.repository.PostulacionRepository;
import com.uai.global.repository.UsuarioRepository;
import com.uai.global.validator.MovilidadValidator;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * M08 / M12 - Gestion de postulaciones, maquina controlada de 7 estados,
 * generacion de codigo unico UAI-2026-XXXX y desempate de vacantes O(n log n).
 */
@Service
public class PostulacionService {

    private final PostulacionRepository postulacionRepository;
    private final UsuarioRepository usuarioRepository;
    private final ConvocatoriaRepository convocatoriaRepository;
    private final MovilidadValidator validator;
    private final NotificacionService notificacionService;
    private final AuditoriaService auditoriaService;

    public PostulacionService(PostulacionRepository postulacionRepository,
                              UsuarioRepository usuarioRepository,
                              ConvocatoriaRepository convocatoriaRepository,
                              MovilidadValidator validator,
                              NotificacionService notificacionService,
                              AuditoriaService auditoriaService) {
        this.postulacionRepository = postulacionRepository;
        this.usuarioRepository = usuarioRepository;
        this.convocatoriaRepository = convocatoriaRepository;
        this.validator = validator;
        this.notificacionService = notificacionService;
        this.auditoriaService = auditoriaService;
    }

    /**
     * Complejidad O(1) promedio: valida duplicados, vigencia de fechas/vacantes, regla >= 70%
     * de homologacion y requisitos academicos via MovilidadValidator antes de generar UAI-2026-XXXX.
     */
    @Transactional
    public Postulacion crearPostulacion(String emailEstudiante, PostulacionRequestDTO request) {
        Usuario estudiante = usuarioRepository.findByEmailIgnoreCase(emailEstudiante)
                .orElseThrow(() -> new IllegalArgumentException("Estudiante no encontrado: " + emailEstudiante));
        Convocatoria convocatoria = convocatoriaRepository.findById(request.convocatoriaId())
                .orElseThrow(() -> new IllegalArgumentException("Convocatoria no encontrada: " + request.convocatoriaId()));

        if (convocatoria.getEstado() == EstadoConvocatoria.CERRADA
                || (convocatoria.getFechaCierre() != null && convocatoria.getFechaCierre().isBefore(LocalDate.now()))) {
            throw new IllegalStateException("La convocatoria " + convocatoria.getCodigo() + " ya se encuentra cerrada.");
        }
        if (postulacionRepository.existsByEstudianteIdAndConvocatoriaId(estudiante.getId(), convocatoria.getId())) {
            throw new IllegalArgumentException("Ya existe una postulacion registrada para esta convocatoria.");
        }
        if (!validator.cumpleHomologacionMinima(request.porcentajeHomologacionEstimado())) {
            throw new IllegalArgumentException("La homologacion estimada debe ser al menos 70.0% para no perder el ciclo.");
        }
        List<String> incumplimientos = validator.validarRequisitosPostulacion(estudiante, convocatoria);
        if (!incumplimientos.isEmpty()) {
            throw new IllegalArgumentException("No cumple requisitos: " + String.join(" | ", incumplimientos));
        }

        Postulacion postulacion = new Postulacion();
        postulacion.setCodigoPostulacion(generarCodigoUnico());
        postulacion.setEstudiante(estudiante);
        postulacion.setConvocatoria(convocatoria);
        postulacion.setEstado(EstadoPostulacion.BORRADOR);
        postulacion.setPromedioAlPostular(estudiante.getPromedioPonderado() != null ? estudiante.getPromedioPonderado() : BigDecimal.ZERO);
        postulacion.setCicloAlPostular(estudiante.getCicloActual() != null ? estudiante.getCicloActual() : 6);
        postulacion.setPorcentajeHomologacionEstimado(request.porcentajeHomologacionEstimado());
        postulacion.setCartaMotivacion(request.cartaMotivacion());
        postulacion.setFechaCreacion(LocalDateTime.now());
        postulacion.setFechaActualizacion(LocalDateTime.now());

        Postulacion guardada = postulacionRepository.save(postulacion);
        notificacionService.crearNotificacion(
                estudiante,
                "Borrador creado: " + guardada.getCodigoPostulacion(),
                "Completa tu expediente digital y envia tu postulacion antes del " + convocatoria.getFechaCierre() + ".",
                "DOCUMENTO_PENDIENTE",
                "/expediente"
        );
        auditoriaService.registrarEvento(estudiante.getEmail(), estudiante.getRol().name(),
                "CREAR_POSTULACION", "POSTULACION", guardada.getCodigoPostulacion(),
                "Borrador creado para convocatoria " + convocatoria.getCodigo(), "127.0.0.1");
        return guardada;
    }

    /**
     * Complejidad O(1): transicion controlada BORRADOR -> ENVIADA mediante mapa de estados validos.
     */
    @Transactional
    public Postulacion enviarPostulacion(Long postulacionId, String emailEstudiante) {
        Postulacion postulacion = postulacionRepository.findById(postulacionId)
                .orElseThrow(() -> new IllegalArgumentException("Postulacion no encontrada: " + postulacionId));
        if (!postulacion.getEstudiante().getEmail().equalsIgnoreCase(emailEstudiante)) {
            throw new SecurityException("Solo el estudiante propietario puede enviar esta postulacion.");
        }
        if (!validator.esTransicionEstadoValida(postulacion.getEstado(), EstadoPostulacion.ENVIADA)) {
            throw new IllegalStateException("Transicion invalida desde " + postulacion.getEstado() + " hacia ENVIADA.");
        }
        postulacion.setEstado(EstadoPostulacion.ENVIADA);
        postulacion.setFechaEnvio(LocalDateTime.now());
        postulacion.setFechaActualizacion(LocalDateTime.now());
        Postulacion guardada = postulacionRepository.save(postulacion);

        notificacionService.crearNotificacion(
                postulacion.getEstudiante(),
                "Postulacion " + guardada.getCodigoPostulacion() + " enviada",
                "Tu solicitud fue enviada correctamente y espera revision de la Direccion de Vinculacion UAI.",
                "CAMBIO_ESTADO",
                "/postulaciones"
        );
        auditoriaService.registrarEvento(emailEstudiante, "ESTUDIANTE", "ENVIAR_POSTULACION",
                "POSTULACION", guardada.getCodigoPostulacion(), "Estado BORRADOR -> ENVIADA", "127.0.0.1");
        return guardada;
    }

    /**
     * Complejidad O(1): transicion controlada OBSERVADA -> SUBSANADA con respuesta del estudiante.
     */
    @Transactional
    public Postulacion subsanarPostulacion(Long postulacionId, String emailEstudiante, String respuesta) {
        Postulacion postulacion = postulacionRepository.findById(postulacionId)
                .orElseThrow(() -> new IllegalArgumentException("Postulacion no encontrada: " + postulacionId));
        if (!postulacion.getEstudiante().getEmail().equalsIgnoreCase(emailEstudiante)) {
            throw new SecurityException("Solo el estudiante propietario puede subsanar esta postulacion.");
        }
        if (!validator.esTransicionEstadoValida(postulacion.getEstado(), EstadoPostulacion.SUBSANADA)) {
            throw new IllegalStateException("Solo se puede subsanar una postulacion en estado OBSERVADA.");
        }
        postulacion.setRespuestaSubsanacion(respuesta);
        postulacion.setEstado(EstadoPostulacion.SUBSANADA);
        postulacion.setFechaActualizacion(LocalDateTime.now());
        Postulacion guardada = postulacionRepository.save(postulacion);

        notificacionService.crearNotificacion(
                postulacion.getEstudiante(),
                "Subsanacion registrada: " + guardada.getCodigoPostulacion(),
                "Tu respuesta de subsanacion fue enviada al coordinador para nueva revision.",
                "CAMBIO_ESTADO",
                "/postulaciones"
        );
        auditoriaService.registrarEvento(emailEstudiante, "ESTUDIANTE", "SUBSANAR_POSTULACION",
                "POSTULACION", guardada.getCodigoPostulacion(), "Estado OBSERVADA -> SUBSANADA", "127.0.0.1");
        return guardada;
    }

    /**
     * Complejidad O(1): ejecuta transicion administrativa validada en maquina de 7 estados,
     * descuenta vacante al aprobar, dispara notificacion automatica y registra auditoria.
     */
    @Transactional
    public Postulacion revisarPostulacion(Long postulacionId, String emailEvaluador, RevisionPostulacionDTO revision) {
        Postulacion postulacion = postulacionRepository.findById(postulacionId)
                .orElseThrow(() -> new IllegalArgumentException("Postulacion no encontrada: " + postulacionId));
        Usuario evaluador = usuarioRepository.findByEmailIgnoreCase(emailEvaluador)
                .orElseThrow(() -> new IllegalArgumentException("Evaluador no encontrado: " + emailEvaluador));

        if (!validator.esTransicionEstadoValida(postulacion.getEstado(), revision.nuevoEstado())) {
            throw new IllegalStateException("Transicion no permitida de "
                    + postulacion.getEstado() + " a " + revision.nuevoEstado());
        }

        EstadoPostulacion estadoAnterior = postulacion.getEstado();
        if (revision.nuevoEstado() == EstadoPostulacion.APROBADA && estadoAnterior != EstadoPostulacion.APROBADA) {
            Convocatoria conv = postulacion.getConvocatoria();
            if (conv.getVacantesDisponibles() == null || conv.getVacantesDisponibles() <= 0) {
                throw new IllegalStateException("No quedan vacantes disponibles para aprobar esta postulacion.");
            }
            conv.setVacantesDisponibles(conv.getVacantesDisponibles() - 1);
            convocatoriaRepository.save(conv);
        }

        postulacion.setEstado(revision.nuevoEstado());
        postulacion.setObservacionesCoordinador(revision.observaciones());
        postulacion.setEvaluador(evaluador);
        postulacion.setFechaActualizacion(LocalDateTime.now());

        Postulacion guardada = postulacionRepository.save(postulacion);
        notificacionService.crearNotificacion(
                postulacion.getEstudiante(),
                "Actualizacion de postulacion " + guardada.getCodigoPostulacion(),
                "Tu postulacion paso de " + estadoAnterior + " a " + revision.nuevoEstado()
                        + (revision.observaciones() != null && !revision.observaciones().isBlank()
                        ? ". Observacion: " + revision.observaciones() : ""),
                "CAMBIO_ESTADO",
                "/postulaciones"
        );
        auditoriaService.registrarEvento(evaluador.getEmail(), evaluador.getRol().name(),
                "REVISAR_POSTULACION", "POSTULACION", guardada.getCodigoPostulacion(),
                "Cambio de " + estadoAnterior + " a " + revision.nuevoEstado(), "127.0.0.1");
        return guardada;
    }

    @Transactional(readOnly = true)
    public List<Postulacion> listarPorEstudiante(String emailEstudiante) {
        return usuarioRepository.findByEmailIgnoreCase(emailEstudiante)
                .map(u -> postulacionRepository.findByEstudianteIdOrderByFechaCreacionDesc(u.getId()))
                .orElse(List.of());
    }

    @Transactional(readOnly = true)
    public Optional<Postulacion> buscarPorCodigo(String codigoPostulacion) {
        if (codigoPostulacion == null || codigoPostulacion.isBlank()) {
            return Optional.empty();
        }
        return postulacionRepository.findByCodigoPostulacion(codigoPostulacion.trim().toUpperCase());
    }

    @Transactional(readOnly = true)
    public List<Postulacion> listarTodas() {
        return postulacionRepository.findAll();
    }

    /**
     * Complejidad temporal O(n log n) delegada al motor SQL/JPQL (PostulacionRepository.findRankingMeritoByConvocatoriaId):
     * resuelve empates en vacantes con prioridad deterministica:
     * 1) Mayor % homologacion -> 2) Mayor promedio ponderado -> 3) Mayor ciclo -> 4) Menor fecha de envio.
     */
    @Transactional(readOnly = true)
    public List<Postulacion> ordenarPorMeritoDesempate(Long convocatoriaId) {
        return postulacionRepository.findRankingMeritoByConvocatoriaId(convocatoriaId);
    }

    private String generarCodigoUnico() {
        String codigo;
        do {
            String sufijo = UUID.randomUUID().toString().replace("-", "").substring(0, 4).toUpperCase();
            codigo = "UAI-2026-" + sufijo;
        } while (postulacionRepository.findByCodigoPostulacion(codigo).isPresent());
        return codigo;
    }
}
