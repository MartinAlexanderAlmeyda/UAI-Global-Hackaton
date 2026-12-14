package com.uai.global.service;

import com.uai.global.dto.FiltroConvenioDTO;
import com.uai.global.model.Convenio;
import com.uai.global.model.EstadoConvenio;
import com.uai.global.repository.ConvenioRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * M03 / M12 - Gestion de convenios academicos nacionales e internacionales.
 */
@Service
public class ConvenioService {

    private final ConvenioRepository convenioRepository;
    private final AuditoriaService auditoriaService;

    public ConvenioService(ConvenioRepository convenioRepository,
                           AuditoriaService auditoriaService) {
        this.convenioRepository = convenioRepository;
        this.auditoriaService = auditoriaService;
    }

    @Transactional(readOnly = true)
    public List<Convenio> listarTodos() {
        return convenioRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Convenio> listarActivos() {
        return convenioRepository.findByEstado(EstadoConvenio.ACTIVO);
    }

    /**
     * Complejidad O(n log n) donde n es el total de convenios:
     * filtrado lineal en una sola pasada O(n) + ordenamiento alfabetico por pais/universidad O(n log n).
     */
    @Transactional(readOnly = true)
    public List<Convenio> filtrarConvenios(FiltroConvenioDTO filtro) {
        List<Convenio> base = convenioRepository.findAll();
        if (filtro == null) {
            return base;
        }
        return base.stream()
                .filter(c -> filtro.estado() == null || c.getEstado() == filtro.estado())
                .filter(c -> filtro.alcance() == null || c.getAlcance() == filtro.alcance())
                .filter(c -> filtro.pais() == null || filtro.pais().isBlank()
                        || c.getPais().equalsIgnoreCase(filtro.pais().trim()))
                .filter(c -> filtro.carrera() == null || filtro.carrera().isBlank()
                        || c.getCarrerasAplicables().equalsIgnoreCase("TODAS")
                        || c.getCarrerasAplicables().toLowerCase(Locale.ROOT)
                                .contains(filtro.carrera().trim().toLowerCase(Locale.ROOT)))
                .filter(c -> !Boolean.TRUE.equals(filtro.soloCoil()) || Boolean.TRUE.equals(c.getPermiteCoil()))
                .filter(c -> !Boolean.TRUE.equals(filtro.soloDobleTitulacion()) || Boolean.TRUE.equals(c.getPermiteDobleTitulacion()))
                .filter(c -> filtro.texto() == null || filtro.texto().isBlank()
                        || c.getUniversidadSocia().toLowerCase(Locale.ROOT).contains(filtro.texto().trim().toLowerCase(Locale.ROOT))
                        || c.getPais().toLowerCase(Locale.ROOT).contains(filtro.texto().trim().toLowerCase(Locale.ROOT))
                        || c.getCiudad().toLowerCase(Locale.ROOT).contains(filtro.texto().trim().toLowerCase(Locale.ROOT)))
                .sorted(Comparator.comparing(Convenio::getPais).thenComparing(Convenio::getUniversidadSocia))
                .toList();
    }

    @Transactional(readOnly = true)
    public Convenio obtenerPorId(Long id) {
        return convenioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Convenio no encontrado: " + id));
    }

    @Transactional
    public Convenio guardarConvenio(Convenio convenio, String actorEmail) {
        Convenio guardado = convenioRepository.save(convenio);
        auditoriaService.registrarEvento(actorEmail, "ADMIN", "GUARDAR_CONVENIO", "CONVENIO",
                String.valueOf(guardado.getId()),
                "Convenio guardado: " + guardado.getCodigo() + " - " + guardado.getUniversidadSocia(),
                "127.0.0.1");
        return guardado;
    }

    @Transactional
    public Convenio cambiarEstado(Long id, EstadoConvenio nuevoEstado, String actorEmail) {
        Convenio convenio = obtenerPorId(id);
        convenio.setEstado(nuevoEstado);
        Convenio guardado = convenioRepository.save(convenio);
        auditoriaService.registrarEvento(actorEmail, "ADMIN", "CAMBIAR_ESTADO_CONVENIO", "CONVENIO",
                String.valueOf(id), "Nuevo estado: " + nuevoEstado, "127.0.0.1");
        return guardado;
    }

    /**
     * Complejidad O(n log n): extrae paises unicos y los ordena alfabeticamente.
     */
    @Transactional(readOnly = true)
    public List<String> listarPaisesDisponibles() {
        return convenioRepository.findAll().stream()
                .map(Convenio::getPais)
                .distinct()
                .sorted()
                .toList();
    }
}
