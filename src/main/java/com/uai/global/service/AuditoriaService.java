package com.uai.global.service;

import com.uai.global.model.AuditoriaLog;
import com.uai.global.model.ParametroSistema;
import com.uai.global.repository.AuditoriaLogRepository;
import com.uai.global.repository.ParametroSistemaRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * M15 - Configuracion institucional y auditoria de operaciones criticas.
 */
@Service
public class AuditoriaService {

    private final AuditoriaLogRepository auditoriaLogRepository;
    private final ParametroSistemaRepository parametroSistemaRepository;

    public AuditoriaService(AuditoriaLogRepository auditoriaLogRepository,
                            ParametroSistemaRepository parametroSistemaRepository) {
        this.auditoriaLogRepository = auditoriaLogRepository;
        this.parametroSistemaRepository = parametroSistemaRepository;
    }

    /**
     * Complejidad O(1): insercion directa del evento en la tabla de auditoria.
     */
    @Transactional
    public AuditoriaLog registrarEvento(String email, String rol, String accion,
                                        String entidad, String entidadId,
                                        String detalle, String ip) {
        AuditoriaLog log = new AuditoriaLog();
        log.setUsuarioEmail(email != null ? email : "sistema@uai.edu.pe");
        log.setRolUsuario(rol != null ? rol : "SISTEMA");
        log.setAccion(accion);
        log.setEntidad(entidad);
        log.setEntidadId(entidadId);
        log.setDetalle(detalle);
        log.setIpOrigen(ip != null ? ip : "127.0.0.1");
        log.setFechaEvento(LocalDateTime.now());
        return auditoriaLogRepository.save(log);
    }

    /**
     * Complejidad O(k) con k <= 100 usando indice por fecha_evento.
     */
    @Transactional(readOnly = true)
    public List<AuditoriaLog> listarUltimosEventos() {
        return auditoriaLogRepository.findTop100ByOrderByFechaEventoDesc();
    }

    /**
     * Complejidad O(1) promedio por indice unico en clave.
     */
    @Transactional(readOnly = true)
    public String obtenerParametro(String clave, String valorPorDefecto) {
        return parametroSistemaRepository.findByClave(clave)
                .map(ParametroSistema::getValor)
                .orElse(valorPorDefecto);
    }

    /**
     * Complejidad O(p) donde p es el numero reducido de parametros institucionales.
     */
    @Transactional(readOnly = true)
    public List<ParametroSistema> listarParametros() {
        return parametroSistemaRepository.findAll();
    }

    @Transactional
    public ParametroSistema actualizarParametro(String clave, String valor, String actorEmail) {
        ParametroSistema parametro = parametroSistemaRepository.findByClave(clave)
                .orElseThrow(() -> new IllegalArgumentException("Parametro no encontrado: " + clave));
        parametro.setValor(valor);
        parametro.setActualizadoEn(LocalDateTime.now());
        ParametroSistema guardado = parametroSistemaRepository.save(parametro);
        registrarEvento(actorEmail, "ADMIN", "ACTUALIZAR_PARAMETRO", "PARAMETRO_SISTEMA",
                clave, "Nuevo valor actualizado para " + clave, "127.0.0.1");
        return guardado;
    }
}
