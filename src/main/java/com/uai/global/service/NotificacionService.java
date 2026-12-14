package com.uai.global.service;

import com.uai.global.model.Convocatoria;
import com.uai.global.model.Notificacion;
import com.uai.global.model.Rol;
import com.uai.global.model.Usuario;
import com.uai.global.repository.NotificacionRepository;
import com.uai.global.repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * M05 - Notificaciones y alertas automaticas sin duplicados (fechas limite, documentos y estados).
 */
@Service
public class NotificacionService {

    private final NotificacionRepository notificacionRepository;
    private final UsuarioRepository usuarioRepository;
    private final ConvocatoriaService convocatoriaService;

    public NotificacionService(NotificacionRepository notificacionRepository,
                               UsuarioRepository usuarioRepository,
                               ConvocatoriaService convocatoriaService) {
        this.notificacionRepository = notificacionRepository;
        this.usuarioRepository = usuarioRepository;
        this.convocatoriaService = convocatoriaService;
    }

    @Transactional(readOnly = true)
    public List<Notificacion> listarPorUsuario(String email) {
        return usuarioRepository.findByEmailIgnoreCase(email)
                .map(u -> notificacionRepository.findByUsuarioIdOrderByFechaCreacionDesc(u.getId()))
                .orElse(List.of());
    }

    @Transactional(readOnly = true)
    public long contarNoLeidas(String email) {
        return usuarioRepository.findByEmailIgnoreCase(email)
                .map(u -> notificacionRepository.countByUsuarioIdAndLeidaFalse(u.getId()))
                .orElse(0L);
    }

    @Transactional
    public Notificacion crearNotificacion(Usuario usuario, String titulo, String mensaje,
                                          String tipo, String enlace) {
        Notificacion notificacion = new Notificacion();
        notificacion.setUsuario(usuario);
        notificacion.setTitulo(titulo);
        notificacion.setMensaje(mensaje);
        notificacion.setTipo(tipo);
        notificacion.setEnlaceDestino(enlace);
        notificacion.setLeida(Boolean.FALSE);
        notificacion.setFechaCreacion(LocalDateTime.now());
        return notificacionRepository.save(notificacion);
    }

    @Transactional
    public void marcarComoLeida(Long notificacionId, String email) {
        Notificacion notificacion = notificacionRepository.findById(notificacionId)
                .orElseThrow(() -> new IllegalArgumentException("Notificacion no encontrada: " + notificacionId));
        if (!notificacion.getUsuario().getEmail().equalsIgnoreCase(email)) {
            throw new SecurityException("No tiene permiso para modificar esta notificacion.");
        }
        notificacion.setLeida(Boolean.TRUE);
        notificacionRepository.save(notificacion);
    }

    @Transactional
    public void marcarTodasComoLeidas(String email) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + email));
        List<Notificacion> pendientes = notificacionRepository
                .findByUsuarioIdAndLeidaFalseOrderByFechaCreacionDesc(usuario.getId());
        pendientes.forEach(n -> n.setLeida(Boolean.TRUE));
        notificacionRepository.saveAll(pendientes);
    }

    /**
     * Complejidad O(e * (c + m)) donde e son estudiantes, c convocatorias por vencer (<= 15 dias)
     * y m notificaciones existentes del estudiante. Usa HashSet por estudiante para evitar
     * alertas duplicadas en O(1) amortizado por consulta.
     */
    @Transactional
    public int generarAlertasFechasLimite() {
        List<Convocatoria> proximas = convocatoriaService.obtenerProximasAVencer(
                ConvocatoriaService.DIAS_UMBRAL_PROXIMA_A_VENCER);
        List<Usuario> estudiantes = usuarioRepository.findByRol(Rol.ESTUDIANTE);
        int generadas = 0;

        for (Usuario est : estudiantes) {
            Set<String> titulosExistentes = notificacionRepository
                    .findByUsuarioIdOrderByFechaCreacionDesc(est.getId())
                    .stream()
                    .map(Notificacion::getTitulo)
                    .collect(Collectors.toCollection(HashSet::new));

            for (Convocatoria conv : proximas) {
                String titulo = "Cierre proximo: " + conv.getTitulo();
                if (!titulosExistentes.contains(titulo)) {
                    long dias = convocatoriaService.contarDiasRestantes(conv);
                    crearNotificacion(
                            est,
                            titulo,
                            "La convocatoria " + conv.getCodigo() + " cierra el " + conv.getFechaCierre()
                                    + (dias >= 0 ? " (faltan " + dias + " dias)." : "."),
                            "FECHA_LIMITE",
                            "/convocatorias"
                    );
                    titulosExistentes.add(titulo);
                    generadas++;
                }
            }
        }
        return generadas;
    }
}
