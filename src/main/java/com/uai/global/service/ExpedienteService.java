package com.uai.global.service;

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
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * M09 - Expediente digital con almacenamiento multiplataforma (Path.of) y control de acceso.
 */
@Service
public class ExpedienteService {

    private final DocumentoExpedienteRepository documentoRepository;
    private final PostulacionRepository postulacionRepository;
    private final UsuarioRepository usuarioRepository;
    private final MovilidadValidator validator;
    private final AuditoriaService auditoriaService;
    private final Path uploadsRoot;

    public ExpedienteService(DocumentoExpedienteRepository documentoRepository,
                             PostulacionRepository postulacionRepository,
                             UsuarioRepository usuarioRepository,
                             MovilidadValidator validator,
                             AuditoriaService auditoriaService,
                             @Value("${uai.global.uploads.dir:uploads/expedientes}") String uploadsDir) {
        this.documentoRepository = documentoRepository;
        this.postulacionRepository = postulacionRepository;
        this.usuarioRepository = usuarioRepository;
        this.validator = validator;
        this.auditoriaService = auditoriaService;
        this.uploadsRoot = Path.of(uploadsDir);
    }

    /**
     * Complejidad O(s) donde s es el tamano del archivo; usa Path.of(...) compatible Windows + macOS.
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

    @Transactional
    public DocumentoExpediente validarDocumento(Long documentoId, EstadoDocumento nuevoEstado,
                                                String observacion, String emailEvaluador) {
        DocumentoExpediente doc = documentoRepository.findById(documentoId)
                .orElseThrow(() -> new IllegalArgumentException("Documento no encontrado: " + documentoId));
        doc.setEstado(nuevoEstado);
        doc.setObservacionValidacion(observacion);
        doc.setFechaValidacion(LocalDateTime.now());
        DocumentoExpediente guardado = documentoRepository.save(doc);
        auditoriaService.registrarEvento(emailEvaluador, "COORDINADOR", "VALIDAR_DOCUMENTO",
                "DOCUMENTO_EXPEDIENTE", String.valueOf(documentoId),
                "Documento marcado como " + nuevoEstado, "127.0.0.1");
        return guardado;
    }
}
