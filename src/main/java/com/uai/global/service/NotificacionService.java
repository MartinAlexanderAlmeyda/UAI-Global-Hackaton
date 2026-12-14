package com.uai.global.service;

import com.uai.global.model.Convocatoria;
import com.uai.global.model.Notificacion;
import com.uai.global.model.Rol;
import com.uai.global.model.Usuario;
import com.uai.global.repository.NotificacionRepository;
import com.uai.global.repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * M05 - Notificaciones y alertas automaticas de movilidad academica.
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
     * Complejidad O(e * c) donde e es el total de estudiantes activos y c las convocatorias proximas a vencer.
     */
    @Transactional
    public int generarAlertasFechasLimite() {
        List<Convocatoria> proximas = convocatoriaService.obtenerProximasAVencer(15);
        List<Usuario> estudiantes = usuarioRepository.findByRol(Rol.ESTUDIANTE);
        int generadas = 0;
        for (Usuario est : estudiantes) {
            for (Convocatoria conv : proximas) {
                crearNotificacion(
                        est,
                        "Cierre proximo: " + conv.getTitulo(),
                        "La convocatoria " + conv.getCodigo() + " cierra el " + conv.getFechaCierre() + ".",
                        "FECHA_LIMITE",
                        "/convocatorias"
                );
                generadas++;
            }
        }
        return generadas;
    }
}
