package com.uai.global.service;

import com.uai.global.dto.FormatoExpedienteDTO;
import com.uai.global.model.DocumentoExpediente;
import com.uai.global.model.EstadoDocumento;
import com.uai.global.model.Postulacion;
import com.uai.global.model.Rol;
import com.uai.global.model.Usuario;
import com.uai.global.repository.DocumentoExpedienteRepository;
import com.uai.global.repository.PostulacionRepository;
import com.uai.global.repository.UsuarioRepository;
import com.uai.global.validator.MovilidadValidator;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * M09 - Expediente digital: carga segura multiplataforma (Path.of), descarga de formatos
 * institucionales, validacion documental e historial con aislamiento RBAC.
 */
@Service
public class ExpedienteService {

    private static final Map<String, FormatoExpedienteDTO> FORMATOS_OFICIALES = new LinkedHashMap<>();

    static {
        FORMATOS_OFICIALES.put("CARTA_MOTIVACION", new FormatoExpedienteDTO(
                "CARTA_MOTIVACION",
                "Formato de Carta de Motivacion UAI",
                "Plantilla oficial para sustentar objetivos academicos y plan de intercambio.",
                "UAI_Formato_Carta_Motivacion_2026.txt"
        ));
        FORMATOS_OFICIALES.put("MALLA_HOMOLOGACION", new FormatoExpedienteDTO(
                "MALLA_HOMOLOGACION",
                "Formato de Propuesta de Homologacion (>= 70%)",
                "Cuadro comparativo de cursos UAI vs. universidad socia para validacion de Escuela.",
                "UAI_Formato_Homologacion_70_2026.txt"
        ));
        FORMATOS_OFICIALES.put("COMPROMISO_COIL", new FormatoExpedienteDTO(
                "COMPROMISO_COIL",
                "Carta de Compromiso Modalidad COIL",
                "Compromiso de participacion virtual colaborativa internacional (costo viaje USD 0).",
                "UAI_Formato_Compromiso_COIL_2026.txt"
        ));
    }

    private final DocumentoExpedienteRepository documentoRepository;
    private final PostulacionRepository postulacionRepository;
    private final UsuarioRepository usuarioRepository;
    private final MovilidadValidator validator;
    private final NotificacionService notificacionService;
    private final AuditoriaService auditoriaService;
    private final Path uploadsRoot;

    public ExpedienteService(DocumentoExpedienteRepository documentoRepository,
                             PostulacionRepository postulacionRepository,
                             UsuarioRepository usuarioRepository,
                             MovilidadValidator validator,
                             NotificacionService notificacionService,
                             AuditoriaService auditoriaService,
                             @Value("${uai.global.uploads.dir:uploads/expedientes}") String uploadsDir) {
        this.documentoRepository = documentoRepository;
        this.postulacionRepository = postulacionRepository;
        this.usuarioRepository = usuarioRepository;
        this.validator = validator;
        this.notificacionService = notificacionService;
        this.auditoriaService = auditoriaService;
        this.uploadsRoot = Path.of(uploadsDir);
    }

    /**
     * Complejidad O(s) donde s es el tamano del archivo en bytes.
     * Usa Path.of(...) y sanitizacion de nombre para portabilidad Windows + macOS y prevencion de Path Traversal.
     */
    @Transactional
    public DocumentoExpediente subirDocumento(Long postulacionId, String emailEstudiante,
                                              String tipoDocumento, MultipartFile archivo) {
        Postulacion postulacion = postulacionRepository.findById(postulacionId)
                .orElseThrow(() -> new IllegalArgumentException("Postulacion no encontrada: " + postulacionId));
        if (!postulacion.getEstudiante().getEmail().equalsIgnoreCase(emailEstudiante)) {
            throw new SecurityException("No tiene permiso para subir documentos a esta postulacion.");
        }
        String nombreOriginal = archivo.getOriginalFilename() != null ? archivo.getOriginalFilename() : "documento.pdf";
        String nombreLimpio = Path.of(nombreOriginal).getFileName().toString().replaceAll("[^a-zA-Z0-9._-]", "_");
        validator.validarArchivoExpediente(nombreLimpio, archivo.getContentType(), archivo.getSize());

        Path carpetaPostulacion = uploadsRoot.resolve("postulacion-" + postulacionId);
        Path destino = carpetaPostulacion.resolve(UUID.randomUUID() + "_" + nombreLimpio);
        try {
            Files.createDirectories(carpetaPostulacion);
            Files.copy(archivo.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo guardar el archivo del expediente.", ex);
        }

        DocumentoExpediente doc = new DocumentoExpediente();
        doc.setPostulacion(postulacion);
        doc.setEstudiante(postulacion.getEstudiante());
        doc.setTipoDocumento(tipoDocumento);
        doc.setNombreArchivo(nombreLimpio);
        doc.setRutaArchivo(destino.toString().replace("\\", "/"));
        doc.setTipoMime(archivo.getContentType());
        doc.setTamanoBytes(archivo.getSize());
        doc.setEstado(EstadoDocumento.PENDIENTE);
        doc.setFechaSubida(LocalDateTime.now());

        DocumentoExpediente guardado = documentoRepository.save(doc);
        auditoriaService.registrarEvento(emailEstudiante, "ESTUDIANTE", "SUBIR_DOCUMENTO",
                "DOCUMENTO_EXPEDIENTE", String.valueOf(guardado.getId()),
                "Documento " + tipoDocumento + " (" + nombreLimpio + ")", "127.0.0.1");
        return guardado;
    }

    /**
     * Complejidad O(s): lectura segura de bytes verificando acceso restringido (propietario o staff UAI).
     */
    @Transactional(readOnly = true)
    public byte[] obtenerBytesDocumento(Long documentoId, String emailSolicitante) {
        DocumentoExpediente doc = obtenerDocumentoConPermiso(documentoId, emailSolicitante);
        Path ruta = Path.of(doc.getRutaArchivo());
        try {
            return Files.readAllBytes(ruta);
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo leer el archivo fisico del expediente.", ex);
        }
    }

    @Transactional(readOnly = true)
    public DocumentoExpediente obtenerDocumentoConPermiso(Long documentoId, String emailSolicitante) {
        DocumentoExpediente doc = documentoRepository.findById(documentoId)
                .orElseThrow(() -> new IllegalArgumentException("Documento no encontrado: " + documentoId));
        Usuario solicitante = usuarioRepository.findByEmailIgnoreCase(emailSolicitante)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + emailSolicitante));
        boolean esPropietario = doc.getEstudiante().getId().equals(solicitante.getId());
        boolean esStaff = solicitante.getRol() == Rol.COORDINADOR || solicitante.getRol() == Rol.ADMIN;
        if (!esPropietario && !esStaff) {
            throw new SecurityException("Acceso restringido al documento del expediente digital.");
        }
        return doc;
    }

    /**
     * Complejidad O(1): devuelve el catalogo de formatos oficiales desde un LinkedHashMap estatico.
     */
    public List<FormatoExpedienteDTO> listarFormatosInstitucionales() {
        return List.copyOf(FORMATOS_OFICIALES.values());
    }

    /**
     * Complejidad O(1): genera en memoria UTF-8 la plantilla institucional solicitada para descarga.
     */
    public byte[] descargarFormatoPlantilla(String codigoFormato) {
        String clave = codigoFormato != null ? codigoFormato.trim().toUpperCase(Locale.ROOT) : "";
        FormatoExpedienteDTO formato = FORMATOS_OFICIALES.get(clave);
        if (formato == null) {
            throw new IllegalArgumentException("Formato institucional no encontrado: " + codigoFormato);
        }
        String contenido = "UNIVERSIDAD AUTONOMA DE ICA (UAI) — DIRECCION DE VINCULACION\n"
                + "=============================================================\n"
                + "DOCUMENTO: " + formato.nombre() + "\n"
                + "DESCRIPCION: " + formato.descripcion() + "\n"
                + "SEDES: Chincha / Ica / Huacho\n"
                + "-------------------------------------------------------------\n"
                + "Nombres y Apellidos: ________________________________________\n"
                + "Codigo de Estudiante: _______________  Ciclo (6-10): ________\n"
                + "Carrera Profesional: ________________________________________\n"
                + "Universidad Destino / Pais: _________________________________\n"
                + "Declaracion: Conozco que debo mantener >= 70% de homologacion\n"
                + "y continuar pagando mi pension regular en la UAI.\n"
                + "Firma del Estudiante: ______________________ Fecha: ___/___/2026\n";
        return contenido.getBytes(StandardCharsets.UTF_8);
    }

    public FormatoExpedienteDTO obtenerMetadatosFormato(String codigoFormato) {
        String clave = codigoFormato != null ? codigoFormato.trim().toUpperCase(Locale.ROOT) : "";
        FormatoExpedienteDTO formato = FORMATOS_OFICIALES.get(clave);
        if (formato == null) {
            throw new IllegalArgumentException("Formato institucional no encontrado: " + codigoFormato);
        }
        return formato;
    }

    @Transactional(readOnly = true)
    public List<DocumentoExpediente> listarDocumentosPorPostulacion(Long postulacionId, String emailSolicitante) {
        Postulacion postulacion = postulacionRepository.findById(postulacionId)
                .orElseThrow(() -> new IllegalArgumentException("Postulacion no encontrada: " + postulacionId));
        Usuario solicitante = usuarioRepository.findByEmailIgnoreCase(emailSolicitante)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + emailSolicitante));
        boolean esPropietario = postulacion.getEstudiante().getId().equals(solicitante.getId());
        boolean esStaff = solicitante.getRol() == Rol.COORDINADOR || solicitante.getRol() == Rol.ADMIN;
        if (!esPropietario && !esStaff) {
            throw new SecurityException("Acceso restringido al expediente digital.");
        }
        return documentoRepository.findByPostulacionIdOrderByFechaSubidaDesc(postulacionId);
    }

    @Transactional(readOnly = true)
    public List<DocumentoExpediente> listarDocumentosPorEstudiante(String emailEstudiante) {
        return usuarioRepository.findByEmailIgnoreCase(emailEstudiante)
                .map(u -> documentoRepository.findByEstudianteIdOrderByFechaSubidaDesc(u.getId()))
                .orElse(List.of());
    }

    /**
     * Complejidad O(1): defensa en profundidad RBAC verificando explicitamente en capa de servicio
     * que el evaluador tenga rol COORDINADOR o ADMIN antes de validar cualquier documento.
     */
    @Transactional
    public DocumentoExpediente validarDocumento(Long documentoId, EstadoDocumento nuevoEstado,
                                                String observacion, String emailEvaluador) {
        Usuario evaluador = usuarioRepository.findByEmailIgnoreCase(emailEvaluador)
                .orElseThrow(() -> new AccessDeniedException(
                        "Usuario evaluador no encontrado o no autorizado: " + emailEvaluador));
        if (evaluador.getRol() != Rol.COORDINADOR && evaluador.getRol() != Rol.ADMIN) {
            auditoriaService.registrarEvento(
                    evaluador.getEmail(), evaluador.getRol().name(),
                    "INTENTO_VALIDACION_NO_AUTORIZADO", "DOCUMENTO_EXPEDIENTE",
                    String.valueOf(documentoId),
                    "Intento bloqueado de validar documento sin rol COORDINADOR/ADMIN",
                    "127.0.0.1"
            );
            throw new AccessDeniedException(
                    "Acceso denegado: solo un COORDINADOR o ADMIN puede validar documentos del expediente digital.");
        }

        DocumentoExpediente doc = documentoRepository.findById(documentoId)
                .orElseThrow(() -> new IllegalArgumentException("Documento no encontrado: " + documentoId));
        doc.setEstado(nuevoEstado);
        doc.setObservacionValidacion(observacion);
        doc.setFechaValidacion(LocalDateTime.now());
        DocumentoExpediente guardado = documentoRepository.save(doc);

        notificacionService.crearNotificacion(
                doc.getEstudiante(),
                "Documento " + doc.getTipoDocumento() + " marcado como " + nuevoEstado,
                "Archivo: " + doc.getNombreArchivo()
                        + (observacion != null && !observacion.isBlank() ? ". Observacion: " + observacion : ""),
                nuevoEstado == EstadoDocumento.OBSERVADO ? "DOCUMENTO_PENDIENTE" : "CAMBIO_ESTADO",
                "/expediente"
        );
        auditoriaService.registrarEvento(evaluador.getEmail(), evaluador.getRol().name(), "VALIDAR_DOCUMENTO",
                "DOCUMENTO_EXPEDIENTE", String.valueOf(documentoId),
                "Documento marcado como " + nuevoEstado, "127.0.0.1");
        return guardado;
    }
}
