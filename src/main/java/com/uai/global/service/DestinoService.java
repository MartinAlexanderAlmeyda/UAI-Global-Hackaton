package com.uai.global.service;

import com.uai.global.model.DestinoPrograma;
import com.uai.global.model.Modalidad;
import com.uai.global.repository.DestinoProgramaRepository;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * M11 - Gestion de programas y destinos academicos con busqueda combinada y agrupacion.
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
     * Complejidad O(d log d) donde d es el total de destinos activos:
     * filtrado lineal O(d) por pais y modalidad + ordenamiento alfabetico por pais/ciudad O(d log d).
     */
    @Transactional(readOnly = true)
    public List<DestinoPrograma> filtrarDestinos(String pais, Modalidad modalidad) {
        return buscarDestinos(pais, null, modalidad, null);
    }

    /**
     * Complejidad O(d log d): filtro enriquecido por pais, universidad socia, modalidad y duracion maxima.
     */
    @Transactional(readOnly = true)
    public List<DestinoPrograma> buscarDestinos(String pais, String universidad,
                                                Modalidad modalidad, Integer duracionMaxMeses) {
        String paisNorm = normalizar(pais);
        String univNorm = normalizar(universidad);

        return destinoProgramaRepository.findByActivoTrue().stream()
                .filter(d -> paisNorm.isEmpty() || normalizar(d.getPais()).equals(paisNorm))
                .filter(d -> univNorm.isEmpty()
                        || (d.getConvenio() != null && normalizar(d.getConvenio().getUniversidadSocia()).contains(univNorm))
                        || normalizar(d.getNombrePrograma()).contains(univNorm))
                .filter(d -> modalidad == null || d.getModalidad() == modalidad)
                .filter(d -> duracionMaxMeses == null || (d.getDuracionMeses() != null && d.getDuracionMeses() <= duracionMaxMeses))
                .sorted(Comparator.comparing(DestinoPrograma::getPais)
                        .thenComparing(DestinoPrograma::getCiudad)
                        .thenComparing(DestinoPrograma::getNombrePrograma))
                .toList();
    }

    /**
     * Complejidad O(d log d): agrupa destinos activos por pais usando LinkedHashMap para mantener orden deterministico.
     */
    @Transactional(readOnly = true)
    public Map<String, List<DestinoPrograma>> agruparDestinosPorPais() {
        return destinoProgramaRepository.findByActivoTrue().stream()
                .sorted(Comparator.comparing(DestinoPrograma::getPais).thenComparing(DestinoPrograma::getCiudad))
                .collect(Collectors.groupingBy(
                        DestinoPrograma::getPais,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));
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

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toLowerCase(Locale.ROOT);
    }
}
