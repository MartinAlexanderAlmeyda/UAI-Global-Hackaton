package com.uai.global.service;

import com.uai.global.model.DestinoPrograma;
import com.uai.global.model.Modalidad;
import com.uai.global.repository.DestinoProgramaRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * M11 - Gestion de programas y destinos academicos.
 */
@Service
public class DestinoService {

    private final DestinoProgramaRepository destinoProgramaRepository;
    private final AuditoriaService auditoriaService;

    public DestinoService(DestinoProgramaRepository destinoProgramaRepository,
                          AuditoriaService auditoriaService) {
        this.destinoProgramaRepository = destinoProgramaRepository;
        this.auditoriaService = auditoriaService;
    }

    @Transactional(readOnly = true)
    public List<DestinoPrograma> listarDestinosActivos() {
        return destinoProgramaRepository.findByActivoTrue();
    }

    /**
     * Complejidad O(d) sobre destinos activos aplicando filtros combinables de pais y modalidad.
     */
    @Transactional(readOnly = true)
    public List<DestinoPrograma> filtrarDestinos(String pais, Modalidad modalidad) {
        return destinoProgramaRepository.findByActivoTrue().stream()
                .filter(d -> pais == null || pais.isBlank() || d.getPais().equalsIgnoreCase(pais.trim()))
                .filter(d -> modalidad == null || d.getModalidad() == modalidad)
                .toList();
    }

    @Transactional(readOnly = true)
    public DestinoPrograma obtenerPorId(Long id) {
        return destinoProgramaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Destino no encontrado: " + id));
    }

    @Transactional
    public DestinoPrograma guardarDestino(DestinoPrograma destino, String actorEmail) {
        DestinoPrograma guardado = destinoProgramaRepository.save(destino);
        auditoriaService.registrarEvento(actorEmail, "ADMIN", "GUARDAR_DESTINO", "DESTINO_PROGRAMA",
                String.valueOf(guardado.getId()), guardado.getNombrePrograma(), "127.0.0.1");
        return guardado;
    }
}
