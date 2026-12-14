# Diagrama de Clases UML — UAI Global (*Movilidad a un Clic*)

> **Coherencia verificada 100% contra el código real del repositorio** (`com.uai.global.*`) tras Merge #1.  
> **Stack:** Java 21 LTS · Spring Boot 3.4.3 · Spring Data JPA · Spring Security 6 · Thymeleaf + Bootstrap 5 + Chart.js.

---

## 1. Diagrama de Clases Completo (Arquitectura en Capas)

```mermaid
classDiagram
    direction TB

    %% ================= ENUMERACIONES (com.uai.global.model) =================
    class Rol {
        <<enumeration>>
        ESTUDIANTE
        COORDINADOR
        ADMIN
    }
    class Sede {
        <<enumeration>>
        CHINCHA
        ICA
        HUACHO
    }
    class AlcanceConvenio {
        <<enumeration>>
        NACIONAL
        INTERNACIONAL
    }
    class EstadoConvenio {
        <<enumeration>>
        ACTIVO
        INACTIVO
        VENCIDO
    }
    class Modalidad {
        <<enumeration>>
        PRESENCIAL
        COIL
        POSGRADO
        DOBLE_TITULACION
    }
    class PeriodoSemestral {
        <<enumeration>>
        MARZO
        JUNIO
    }
    class EstadoConvocatoria {
        <<enumeration>>
        ABIERTA
        PROXIMA_A_VENCER
        CERRADA
    }
    class EstadoPostulacion {
        <<enumeration>>
        BORRADOR
        ENVIADA
        EN_REVISION
        OBSERVADA
        SUBSANADA
        APROBADA
        RECHAZADA
    }
    class EstadoDocumento {
        <<enumeration>>
        PENDIENTE
        VALIDADO
        OBSERVADO
    }
    class NivelIngles {
        <<enumeration>>
        NINGUNO
        A1
        A2
        B1
        B2
        C1
        -int nivelOrden
        +getNivelOrden() int
        +cumpleMinimo(NivelIngles minimo) boolean
    }

    %% ================= ENTIDADES JPA (com.uai.global.model) =================
    class Usuario {
        -Long id
        -String codigoEstudiante
        -String nombres
        -String apellidos
        -String email
        -String passwordHash
        -Rol rol
        -Sede sede
        -String facultad
        -String carrera
        -Integer cicloActual
        -BigDecimal promedioPonderado
        -Integer creditosAprobados
        -NivelIngles nivelIngles
        -String telefono
        -Boolean activo
        -LocalDateTime fechaRegistro
        +getNombreCompleto() String
    }

    class Convenio {
        -Long id
        -String codigo
        -String universidadSocia
        -String pais
        -String ciudad
        -AlcanceConvenio alcance
        -EstadoConvenio estado
        -String carrerasAplicables
        -String modalidadesPermitidas
        -Boolean permiteDobleTitulacion
        -Boolean permiteCoil
        -LocalDate fechaInicio
        -LocalDate fechaFin
        -String beneficios
        -String descripcion
        -String sitioWeb
        -String contactoInstitucional
        -LocalDateTime creadoEn
    }

    class DestinoPrograma {
        -Long id
        -Convenio convenio
        -String nombrePrograma
        -String pais
        -String ciudad
        -Modalidad modalidad
        -Integer duracionMeses
        -String idiomaRequerido
        -NivelIngles nivelInglesMinimo
        -BigDecimal pensionUaiMensual
        -BigDecimal pensionDestinoMensual
        -BigDecimal costoPasajesRef
        -BigDecimal costoAlojamientoMensualRef
        -BigDecimal costoAlimentacionMensualRef
        -BigDecimal costoTransporteMensualRef
        -BigDecimal costoSeguroRef
        -BigDecimal costoVisaRef
        -BigDecimal costoOtrosRef
        -String tipoAlojamiento
        -String descripcionAcademica
        -Boolean activo
    }

    class Convocatoria {
        -Long id
        -String codigo
        -String titulo
        -Convenio convenio
        -DestinoPrograma destinoPrograma
        -Modalidad modalidad
        -PeriodoSemestral periodoSemestral
        -Integer anio
        -String carrerasElegibles
        -Integer cicloMinimo
        -BigDecimal promedioMinimo
        -Integer creditosMinimos
        -NivelIngles nivelInglesMinimo
        -BigDecimal porcentajeHomologacionMinimo
        -Integer vacantesTotales
        -Integer vacantesDisponibles
        -LocalDate fechaApertura
        -LocalDate fechaCierre
        -EstadoConvocatoria estado
        -String requisitosTexto
        -String documentosRequeridos
        -Boolean destacada
        -LocalDateTime creadoEn
    }

    class EstimacionPresupuesto {
        -Long id
        -Usuario usuario
        -DestinoPrograma destinoPrograma
        -String pais
        -String ciudad
        -Modalidad modalidad
        -Integer meses
        -BigDecimal pasajes
        -BigDecimal alojamientoMensual
        -BigDecimal alimentacionMensual
        -BigDecimal transporteLocalMensual
        -BigDecimal seguroInternacional
        -BigDecimal visa
        -BigDecimal otrosGastos
        -BigDecimal pensionUaiMensual
        -BigDecimal pensionDestinoMensual
        -BigDecimal costoTotalViaje
        -BigDecimal ahorroAcademicoConvenio
        -LocalDateTime fechaCalculo
    }

    class Postulacion {
        -Long id
        -String codigoPostulacion
        -Usuario estudiante
        -Convocatoria convocatoria
        -EstadoPostulacion estado
        -BigDecimal promedioAlPostular
        -Integer cicloAlPostular
        -BigDecimal porcentajeHomologacionEstimado
        -String cartaMotivacion
        -String observacionesCoordinador
        -String respuestaSubsanacion
        -Usuario evaluador
        -LocalDateTime fechaCreacion
        -LocalDateTime fechaEnvio
        -LocalDateTime fechaActualizacion
    }

    class DocumentoExpediente {
        -Long id
        -Postulacion postulacion
        -Usuario estudiante
        -String tipoDocumento
        -String nombreArchivo
        -String rutaArchivo
        -String tipoMime
        -Long tamanoBytes
        -EstadoDocumento estado
        -String observacionValidacion
        -LocalDateTime fechaSubida
        -LocalDateTime fechaValidacion
    }

    class SolicitudHomologacion {
        -Long id
        -String codigoSolicitud
        -Usuario estudiante
        -Convenio convenio
        -Postulacion postulacion
        -Modalidad modalidad
        -String carreraUai
        -String programaDestino
        -Integer totalCursosUai
        -Integer cursosEquivalentes
        -BigDecimal porcentajeHomologacion
        -Boolean cumpleMinimo70
        -String detalleEquivalenciasJson
        -EstadoPostulacion estado
        -String observacionAcademica
        -LocalDateTime fechaSolicitud
        -LocalDateTime fechaEvaluacion
    }

    class Notificacion {
        -Long id
        -Usuario usuario
        -String titulo
        -String mensaje
        -String tipo
        -String enlaceDestino
        -Boolean leida
        -LocalDateTime fechaCreacion
    }

    class AuditoriaLog {
        -Long id
        -String usuarioEmail
        -String rolUsuario
        -String accion
        -String entidad
        -String entidadId
        -String detalle
        -String ipOrigen
        -LocalDateTime fechaEvento
    }

    class ParametroSistema {
        -Long id
        -String clave
        -String valor
        -String descripcion
        -String categoria
        -LocalDateTime actualizadoEn
    }

    %% ================= REPOSITORIES (com.uai.global.repository) =================
    class UsuarioRepository {
        <<interface>>
        +findByEmailIgnoreCase(String email) Optional~Usuario~
        +existsByEmailIgnoreCase(String email) boolean
        +findByRol(Rol rol) List~Usuario~
        +findBySede(Sede sede) List~Usuario~
    }
    class ConvenioRepository {
        <<interface>>
        +findByEstado(EstadoConvenio estado) List~Convenio~
        +findByAlcance(AlcanceConvenio alcance) List~Convenio~
        +findByPaisIgnoreCase(String pais) List~Convenio~
        +countByEstado(EstadoConvenio estado) long
        +countByEstadoAndAlcance(EstadoConvenio estado, AlcanceConvenio alcance) long
        +contarPorPaisAgrupado(EstadoConvenio estado) List~Object[]~
    }
    class DestinoProgramaRepository {
        <<interface>>
        +findByActivoTrue() List~DestinoPrograma~
        +findByConvenioId(Long convenioId) List~DestinoPrograma~
        +findByModalidadAndActivoTrue(Modalidad modalidad) List~DestinoPrograma~
        +findByPaisIgnoreCaseAndActivoTrue(String pais) List~DestinoPrograma~
    }
    class ConvocatoriaRepository {
        <<interface>>
        +findByEstadoIn(Collection~EstadoConvocatoria~ estados) List~Convocatoria~
        +findByDestacadaTrueOrderByFechaCierreAsc() List~Convocatoria~
        +findByPeriodoSemestralAndAnio(PeriodoSemestral periodo, Integer anio) List~Convocatoria~
        +countByEstado(EstadoConvocatoria estado) long
        +findProximasAVencer(Collection~EstadoConvocatoria~ estados, LocalDate hoy, LocalDate limite) List~Convocatoria~
    }
    class EstimacionPresupuestoRepository {
        <<interface>>
        +findByUsuarioIdOrderByFechaCalculoDesc(Long usuarioId) List~EstimacionPresupuesto~
    }
    class PostulacionRepository {
        <<interface>>
        +findByEstudianteIdOrderByFechaCreacionDesc(Long estudianteId) List~Postulacion~
        +findByConvocatoriaId(Long convocatoriaId) List~Postulacion~
        +findByEstado(EstadoPostulacion estado) List~Postulacion~
        +findByCodigoPostulacion(String codigo) Optional~Postulacion~
        +existsByEstudianteIdAndConvocatoriaId(Long estudianteId, Long convocatoriaId) boolean
        +countByEstado(EstadoPostulacion estado) long
        +contarPorEstadoAgrupado() List~Object[]~
        +contarPorSedeAgrupado() List~Object[]~
        +contarPorCarreraAgrupado() List~Object[]~
        +findRankingMeritoByConvocatoriaId(Long convocatoriaId) List~Postulacion~
    }
    class DocumentoExpedienteRepository {
        <<interface>>
        +findByPostulacionIdOrderByFechaSubidaDesc(Long postulacionId) List~DocumentoExpediente~
        +findByEstudianteIdOrderByFechaSubidaDesc(Long estudianteId) List~DocumentoExpediente~
        +countByPostulacionIdAndEstado(Long postulacionId, EstadoDocumento estado) long
    }
    class SolicitudHomologacionRepository {
        <<interface>>
        +findByEstudianteIdOrderByFechaSolicitudDesc(Long estudianteId) List~SolicitudHomologacion~
        +findByConvenioId(Long convenioId) List~SolicitudHomologacion~
    }
    class NotificacionRepository {
        <<interface>>
        +findByUsuarioIdOrderByFechaCreacionDesc(Long usuarioId) List~Notificacion~
        +findByUsuarioIdAndLeidaFalseOrderByFechaCreacionDesc(Long usuarioId) List~Notificacion~
        +countByUsuarioIdAndLeidaFalse(Long usuarioId) long
    }
    class AuditoriaLogRepository {
        <<interface>>
        +findTop100ByOrderByFechaEventoDesc() List~AuditoriaLog~
        +findByUsuarioEmailIgnoreCaseOrderByFechaEventoDesc(String email) List~AuditoriaLog~
    }
    class ParametroSistemaRepository {
        <<interface>>
        +findByClave(String clave) Optional~ParametroSistema~
        +findByCategoria(String categoria) List~ParametroSistema~
    }

    %% ================= VALIDATOR Y CONFIG =================
    class MovilidadValidator {
        +CICLO_MINIMO_PREGRADO int
        +CICLO_MAXIMO_PREGRADO int
        +HOMOLOGACION_MINIMA BigDecimal
        +HOMOLOGACION_MAXIMA BigDecimal
        +TAMANO_MAXIMO_ARCHIVO_BYTES long
        +esCicloElegiblePregrado(Integer ciclo) boolean
        +cumpleHomologacionMinima(BigDecimal porcentaje) boolean
        +validarPorcentajeHomologacion(BigDecimal porcentaje) void
        +esTransicionEstadoValida(EstadoPostulacion actual, EstadoPostulacion destino) boolean
        +validarRequisitosPostulacion(Usuario estudiante, Convocatoria convocatoria) List~String~
        +validarPostulacionNoDuplicada(boolean yaPostulo) void
        +validarDatosCalculadora(CalculoPresupuestoRequestDTO request) void
        +validarArchivoExpediente(String nombreArchivo, String tipoMime, long tamanoBytes) void
    }
    class SecurityConfig {
        +passwordEncoder() PasswordEncoder
        +userDetailsService(UsuarioRepository repo) UserDetailsService
        +securityFilterChain(HttpSecurity http) SecurityFilterChain
    }

    %% ================= SERVICES (com.uai.global.service) =================
    class PortalService {
        +obtenerResumenPortal() PortalResumenDTO
        +obtenerConvocatoriasDestacadas() List~Convocatoria~
        +obtenerFechasProximas() List~Convocatoria~
        +obtenerAlertasProximasAVencer(int diasMargen) List~Convocatoria~
        +obtenerPreguntasFrecuentes() Map~String,String~
    }
    class UsuarioService {
        +registrarEstudiante(RegistroUsuarioDTO dto) Usuario
        +buscarPorEmail(String email) Optional~Usuario~
        +obtenerPorId(Long id) Usuario
        +actualizarPerfil(String email, Usuario datosActualizados) Usuario
        +cambiarRol(Long usuarioId, Rol nuevoRol, String actorEmail) Usuario
        +listarTodos() List~Usuario~
    }
    class ConvenioService {
        +listarTodos() List~Convenio~
        +listarActivos() List~Convenio~
        +filtrarConvenios(FiltroConvenioDTO filtro) List~Convenio~
        +listarVigentesAFecha(LocalDate fechaReferencia) List~Convenio~
        +agruparActivosPorPais() Map~String,List~Convenio~~
        +obtenerPorId(Long id) Convenio
        +guardarConvenio(Convenio convenio, String actorEmail) Convenio
        +cambiarEstado(Long id, EstadoConvenio nuevoEstado, String actorEmail) Convenio
        +listarPaisesDisponibles() List~String~
    }
    class ConvocatoriaService {
        +DIAS_UMBRAL_PROXIMA_A_VENCER int
        +listarTodas() List~Convocatoria~
        +listarVigentes() List~Convocatoria~
        +filtrarConvocatorias(FiltroConvocatoriaDTO filtro) List~Convocatoria~
        +obtenerProximasAVencer(int diasMargen) List~Convocatoria~
        +esAlertaProximaAVencer(Convocatoria convocatoria) boolean
        +contarDiasRestantes(Convocatoria convocatoria) long
        +listarPorPeriodoYAnio(PeriodoSemestral periodo, Integer anio) List~Convocatoria~
        +obtenerPorId(Long id) Convocatoria
        +guardarConvocatoria(Convocatoria convocatoria, String actorEmail) Convocatoria
    }
    class NotificacionService {
        +listarPorUsuario(String email) List~Notificacion~
        +contarNoLeidas(String email) long
        +crearNotificacion(Usuario usuario, String titulo, String mensaje, String tipo, String enlace) Notificacion
        +marcarComoLeida(Long notificacionId, String email) void
        +marcarTodasComoLeidas(String email) void
        +generarAlertasFechasLimite() int
    }
    class CalculadoraService {
        +calcularPresupuesto(CalculoPresupuestoRequestDTO request) CalculoPresupuestoResponseDTO
        +calcularConDesglosePorcentual(CalculoPresupuestoRequestDTO request) DesglosePresupuestoDTO
        +guardarEstimacion(String emailUsuario, CalculoPresupuestoRequestDTO request) EstimacionPresupuesto
        +listarEstimacionesUsuario(String emailUsuario) List~EstimacionPresupuesto~
        +compararDestinos(List~Long~ destinoIds) List~ComparacionDestinoDTO~
    }
    class ElegibilidadService {
        +evaluarPerfil(EvaluacionElegibilidadRequestDTO request) EvaluacionElegibilidadResponseDTO
        +evaluarUsuarioAutenticado(String emailUsuario, BigDecimal presupuestoUsd) EvaluacionElegibilidadResponseDTO
    }
    class PostulacionService {
        +crearPostulacion(String emailEstudiante, PostulacionRequestDTO request) Postulacion
        +enviarPostulacion(Long postulacionId, String emailEstudiante) Postulacion
        +subsanarPostulacion(Long postulacionId, String emailEstudiante, String respuesta) Postulacion
        +revisarPostulacion(Long postulacionId, String emailEvaluador, RevisionPostulacionDTO revision) Postulacion
        +listarPorEstudiante(String emailEstudiante) List~Postulacion~
        +buscarPorCodigo(String codigoPostulacion) Optional~Postulacion~
        +listarTodas() List~Postulacion~
        +ordenarPorMeritoDesempate(Long convocatoriaId) List~Postulacion~
    }
    class ExpedienteService {
        +subirDocumento(Long postulacionId, String emailEstudiante, String tipoDocumento, MultipartFile archivo) DocumentoExpediente
        +obtenerBytesDocumento(Long documentoId, String emailSolicitante) byte[]
        +obtenerDocumentoConPermiso(Long documentoId, String emailSolicitante) DocumentoExpediente
        +listarFormatosInstitucionales() List~FormatoExpedienteDTO~
        +descargarFormatoPlantilla(String codigoFormato) byte[]
        +obtenerMetadatosFormato(String codigoFormato) FormatoExpedienteDTO
        +listarDocumentosPorPostulacion(Long postulacionId, String emailSolicitante) List~DocumentoExpediente~
        +listarDocumentosPorEstudiante(String emailEstudiante) List~DocumentoExpediente~
        +validarDocumento(Long documentoId, EstadoDocumento nuevoEstado, String observacion, String emailEvaluador) DocumentoExpediente
    }
    class HomologacionService {
        +evaluarPorcentaje(int totalCursosUai, int cursosEquivalentes) HomologacionResultadoDTO
        +crearSolicitud(String emailEstudiante, HomologacionRequestDTO request) SolicitudHomologacion
        +revisarSolicitud(Long solicitudId, EstadoPostulacion nuevoEstado, String observacion, String emailEvaluador) SolicitudHomologacion
        +listarPorEstudiante(String emailEstudiante) List~SolicitudHomologacion~
        +listarTodas() List~SolicitudHomologacion~
        +listarProgramasDobleTitulacion() List~DestinoPrograma~
        +listarProgramasPosgrado() List~DestinoPrograma~
    }
    class DestinoService {
        +listarDestinosActivos() List~DestinoPrograma~
        +filtrarDestinos(String pais, Modalidad modalidad) List~DestinoPrograma~
        +buscarDestinos(String pais, String universidad, Modalidad modalidad, Integer duracionMaxMeses) List~DestinoPrograma~
        +agruparDestinosPorPais() Map~String,List~DestinoPrograma~~
        +obtenerPorId(Long id) DestinoPrograma
        +guardarDestino(DestinoPrograma destino, String actorEmail) DestinoPrograma
    }
    class EstadisticaService {
        +obtenerEstadisticasInstitucionales() EstadisticasInstitucionalesDTO
        +obtenerEstadisticasConTasas() ResumenTasaAprobacionDTO
        +exportarResumenCsv() String
    }
    class ChatbotAiProvider {
        <<interface>>
        +estaDisponible() boolean
        +generarRespuestaContextual(String promptSistema, String consultaUsuario) Optional~String~
    }
    class NoOpChatbotAiProvider {
        +estaDisponible() boolean
        +generarRespuestaContextual(String promptSistema, String consultaUsuario) Optional~String~
    }
    class ChatbotService {
        +procesarConsulta(ChatRequestDTO request) ChatResponseDTO
    }
    class AuditoriaService {
        +registrarEvento(String email, String rol, String accion, String entidad, String entidadId, String detalle, String ip) AuditoriaLog
        +listarUltimosEventos() List~AuditoriaLog~
        +listarPorUsuario(String email) List~AuditoriaLog~
        +obtenerParametro(String clave, String valorPorDefecto) String
        +listarParametros() List~ParametroSistema~
        +listarParametrosPorCategoria(String categoria) List~ParametroSistema~
        +actualizarParametro(String clave, String valor, String actorEmail) ParametroSistema
    }

    %% ================= CONTROLLERS (controller.web / controller.api) =================
    class GlobalModelAdvice {
        +resumenPortal() PortalResumenDTO
        +usuarioActual(Authentication auth) Usuario
        +notificacionesNoLeidas(Authentication auth) long
        +manejarErrorWeb(RuntimeException ex, Model model) String
    }
    class ApiExceptionHandler {
        +handleBadRequest(IllegalArgumentException ex) ResponseEntity~Map~
        +handleConflict(IllegalStateException ex) ResponseEntity~Map~
        +handleForbidden(RuntimeException ex) ResponseEntity~Map~
    }
    class PortalWebController {
        +inicio(Model model) String
        +login() String
        +registroForm(Model model) String
        +registrarEstudiante(...) String
        +perfil(Authentication auth, Model model) String
        +actualizarPerfil(...) String
    }
    class MovilidadWebController {
        +convenios(...) String
        +convocatorias(...) String
        +destinos(...) String
        +calculadora(...) String
        +calcularPresupuesto(...) String
        +elegibilidad(...) String
        +evaluarElegibilidad(...) String
        +evaluarMiPerfil(...) String
        +postulaciones(...) String
        +crearPostulacion(...) String
        +enviarPostulacion(...) String
        +subsanarPostulacion(...) String
        +expediente(...) String
        +subirDocumento(...) String
        +validarDocumento(...) String
        +descargarFormatoInstitucional(String tipo) ResponseEntity~byte[]~
        +homologacion(...) String
        +simularHomologacion(...) String
        +crearSolicitudHomologacion(...) String
        +notificaciones(...) String
        +marcarNotificacionLeida(...) String
        +marcarTodasLeidas(...) String
        +admin(...) String
        +revisarPostulacion(...) String
        +revisarHomologacion(...) String
        +guardarConvenio(...) String
        +cambiarEstadoConvenio(...) String
        +guardarConvocatoria(...) String
        +cambiarEstadoConvocatoria(...) String
        +guardarDestino(...) String
        +cambiarRolUsuario(...) String
        +generarAlertasFechasLimite(...) String
        +estadisticas(Model model) String
        +auditoria(Model model) String
        +actualizarParametro(...) String
    }
    class HealthApiController {
        +health() HealthStatusDTO
    }
    class ChatbotApiController {
        +chat(ChatRequestDTO request, Authentication auth) ChatResponseDTO
    }
    class CalculadoraApiController {
        +calcular(CalculoPresupuestoRequestDTO request) CalculoPresupuestoResponseDTO
        +calcularConDesglose(CalculoPresupuestoRequestDTO request) DesglosePresupuestoDTO
        +guardar(CalculoPresupuestoRequestDTO request, Authentication auth) EstimacionPresupuesto
        +misEstimaciones(Authentication auth) List~EstimacionPresupuesto~
        +comparar(List~Long~ destinoIds) List~ComparacionDestinoDTO~
    }
    class ElegibilidadApiController {
        +evaluar(EvaluacionElegibilidadRequestDTO request) EvaluacionElegibilidadResponseDTO
        +evaluarAutenticado(BigDecimal presupuestoUsd, Authentication auth) EvaluacionElegibilidadResponseDTO
    }
    class MovilidadApiController {
        +listarConvenios(FiltroConvenioDTO filtro) List~Convenio~
        +obtenerConvenio(Long id) Convenio
        +listarPaises() List~String~
        +obtenerResumenPortal() PortalResumenDTO
        +listarConvocatorias(FiltroConvocatoriaDTO filtro) List~Convocatoria~
        +listarProximasAVencer(int dias) List~Convocatoria~
        +listarDestinos(...) List~DestinoPrograma~
        +obtenerDestino(Long id) DestinoPrograma
        +obtenerEstadisticas() EstadisticasInstitucionalesDTO
        +obtenerEstadisticasConTasas() ResumenTasaAprobacionDTO
        +exportarCsv(Authentication auth) ResponseEntity~String~
        +crearPostulacion(...) Postulacion
        +misPostulaciones(Authentication auth) List~Postulacion~
        +enviarPostulacion(Long id, Authentication auth) Postulacion
        +subsanarPostulacion(...) Postulacion
        +listarFormatos() List~FormatoExpedienteDTO~
        +descargarFormato(String codigo) ResponseEntity~byte[]~
        +listarDocumentosPostulacion(Long postulacionId, Authentication auth) List~DocumentoExpediente~
        +subirDocumento(...) DocumentoExpediente
        +descargarDocumento(Long documentoId, Authentication auth) ResponseEntity~byte[]~
        +evaluarHomologacion(int totalCursos, int equivalentes) HomologacionResultadoDTO
        +crearSolicitudHomologacion(...) SolicitudHomologacion
        +misHomologaciones(Authentication auth) List~SolicitudHomologacion~
        +listarDobleTitulacion() List~DestinoPrograma~
        +misNotificaciones(Authentication auth) List~Notificacion~
        +contarNoLeidas(Authentication auth) Map~String,Long~
        +marcarLeida(Long id, Authentication auth) ResponseEntity~Void~
        +marcarTodasLeidas(Authentication auth) ResponseEntity~Void~
        +revisarPostulacion(...) Postulacion
        +ordenMeritoDesempate(Long convocatoriaId) List~Postulacion~
        +validarDocumento(...) DocumentoExpediente
        +guardarConvenio(...) Convenio
        +guardarConvocatoria(...) Convocatoria
        +generarAlertas() Map~String,Integer~
        +ultimosEventosAuditoria() List~AuditoriaLog~
        +listarParametros() List~ParametroSistema~
    }

    %% ================= RELACIONES DE DOMINIO =================
    Usuario --> Rol
    Usuario --> Sede
    Usuario --> NivelIngles
    Convenio --> AlcanceConvenio
    Convenio --> EstadoConvenio
    Convenio "1" --> "0..*" DestinoPrograma : ofrece
    Convenio "1" --> "0..*" Convocatoria : respalda
    DestinoPrograma "0..1" <-- "0..*" Convocatoria : referencia
    DestinoPrograma --> Modalidad
    DestinoPrograma --> NivelIngles
    Convocatoria --> Modalidad
    Convocatoria --> PeriodoSemestral
    Convocatoria --> EstadoConvocatoria
    Usuario "1" --> "0..*" Postulacion : registra
    Convocatoria "1" --> "0..*" Postulacion : recibe
    Postulacion --> EstadoPostulacion
    Postulacion "1" --> "0..*" DocumentoExpediente : adjunta
    DocumentoExpediente --> EstadoDocumento
    Usuario "1" --> "0..*" EstimacionPresupuesto : guarda
    DestinoPrograma "0..1" <-- "0..*" EstimacionPresupuesto : estima
    Usuario "1" --> "0..*" SolicitudHomologacion : solicita
    Convenio "1" --> "0..*" SolicitudHomologacion : evaluaEn
    Postulacion "0..1" <-- "0..*" SolicitudHomologacion : vinculadaA
    Usuario "1" --> "0..*" Notificacion : recibe

    %% ================= DEPENDENCIAS ENTRE CAPAS =================
    ChatbotAiProvider <|.. NoOpChatbotAiProvider
    SecurityConfig ..> UsuarioRepository
    GlobalModelAdvice ..> PortalService
    GlobalModelAdvice ..> UsuarioService
    GlobalModelAdvice ..> NotificacionService
    PortalWebController ..> PortalService
    PortalWebController ..> UsuarioService
    PortalWebController ..> ConvenioService
    MovilidadWebController ..> ConvenioService
    MovilidadWebController ..> ConvocatoriaService
    MovilidadWebController ..> DestinoService
    MovilidadWebController ..> CalculadoraService
    MovilidadWebController ..> ElegibilidadService
    MovilidadWebController ..> PostulacionService
    MovilidadWebController ..> ExpedienteService
    MovilidadWebController ..> HomologacionService
    MovilidadWebController ..> NotificacionService
    MovilidadWebController ..> EstadisticaService
    MovilidadWebController ..> AuditoriaService
    MovilidadWebController ..> UsuarioService
    ChatbotApiController ..> ChatbotService
    ChatbotService ..> ChatbotAiProvider
    CalculadoraApiController ..> CalculadoraService
    ElegibilidadApiController ..> ElegibilidadService
    MovilidadApiController ..> ConvenioService
    MovilidadApiController ..> ConvocatoriaService
    MovilidadApiController ..> DestinoService
    MovilidadApiController ..> EstadisticaService
    MovilidadApiController ..> PostulacionService
    MovilidadApiController ..> HomologacionService
    PostulacionService ..> MovilidadValidator
    ElegibilidadService ..> MovilidadValidator
    CalculadoraService ..> MovilidadValidator
    ExpedienteService ..> MovilidadValidator
    HomologacionService ..> MovilidadValidator
```

---

## 2. Catálogo de DTOs (`com.uai.global.dto` — Java Records)

| Record DTO | Módulo | Propósito |
|---|---|---|
| `PortalResumenDTO` | M01 | KPIs en vivo del portal, anuncio institucional y contacto oficial. |
| `RegistroUsuarioDTO` | M02 | Registro validado de nuevos estudiantes (Bean Validation + sede). |
| `FiltroConvenioDTO` | M03 | Criterios combinables de búsqueda de convenios. |
| `FiltroConvocatoriaDTO` | M04 | Filtros por país, carrera, modalidad, periodo (Marzo/Junio) y estado. |
| `CalculoPresupuestoRequestDTO` | M06 | Rubros de viaje, manutención mensual y pensiones UAI/destino. |
| `CalculoPresupuestoResponseDTO` | M06 | Costo total, ahorro por convenio UAI, nota orientativa y bandera COIL. |
| `DesglosePresupuestoDTO` | M06 | Resumen del cálculo junto a montos en USD y porcentajes exactos de los 7 rubros. |
| `ComparacionDestinoDTO` | M06 / M11 | Resumen financiero lado a lado ordenado por menor costo y mayor ahorro. |
| `EvaluacionElegibilidadRequestDTO` | M07 | Perfil académico y presupuesto disponible del postulante. |
| `OportunidadRankeadaDTO` | M07 | Resultado individual por convocatoria (puntaje, cumplidos, pendientes). |
| `EvaluacionElegibilidadResponseDTO` | M07 | Diagnóstico global, bandera COIL y lista ordenada `O(n log n)`. |
| `PostulacionRequestDTO` | M08 | Creación de postulación con `%` de homologación y carta de motivación. |
| `RevisionPostulacionDTO` | M08 / M12 | Cambio de estado y observaciones del coordinador/admin. |
| `FormatoExpedienteDTO` | M09 | Metadatos de formatos institucionales oficiales descargables del expediente. |
| `HomologacionRequestDTO` | M10 | Solicitud formal de homologación académica y detalle de cursos. |
| `HomologacionResultadoDTO` | M10 | Porcentaje calculado, bandera `cumpleMinimo70` y diagnóstico. |
| `EstadisticasInstitucionalesDTO` | M13 | Indicadores y mapas reales agrupados por país, estado, carrera, sede y destinos. |
| `ResumenTasaAprobacionDTO` | M13 | Enriquecimiento real de M13 con `tasaAprobacionPorcentaje`, `tasaRechazoPorcentaje` y pendientes. |
| `ChatRequestDTO` / `ChatResponseDTO` | M14 | Consulta del usuario y respuesta orientativa con salvaguarda de solo lectura. |
| `HealthStatusDTO` | M15 | Estado de salud de la aplicación y base de datos (`GET /api/health`). |
