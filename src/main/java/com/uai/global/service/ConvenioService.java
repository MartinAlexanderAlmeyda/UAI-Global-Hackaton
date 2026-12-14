package com.uai.global.service;

import com.uai.global.dto.FiltroConvenioDTO;
import com.uai.global.model.Convenio;
import com.uai.global.model.EstadoConvenio;
import com.uai.global.repository.ConvenioRepository;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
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
     * Complejidad temporal O(n log n) y espacial O(n), donde n es el total de convenios:
     * aplica todos los predicados en una sola pasada de Stream O(n) y ordena con TimSort
     * multicriterio (activos primero -> pais -> universidad) en O(n log n).
     */
    @Transactional(readOnly = true)
    public List<Convenio> filtrarConvenios(FiltroConvenioDTO filtro) {
        List<Convenio> base = convenioRepository.findAll();
        if (filtro == null) {
            return base.stream()
                    .sorted(Comparator.comparing(Convenio::getPais)
                            .thenComparing(Convenio::getUniversidadSocia))
                    .toList();
        }
        String textoBuscado = normalizar(filtro.texto());
        String paisBuscado = normalizar(filtro.pais());
        String carreraBuscada = normalizar(filtro.carrera());

        return base.stream()
                .filter(c -> filtro.estado() == null || c.getEstado() == filtro.estado())
                .filter(c -> filtro.alcance() == null || c.getAlcance() == filtro.alcance())
                .filter(c -> paisBuscado.isEmpty() || normalizar(c.getPais()).equals(paisBuscado))
                .filter(c -> carreraBuscada.isEmpty()
                        || "todas".equals(normalizar(c.getCarrerasAplicables()))
                        || normalizar(c.getCarrerasAplicables()).contains(carreraBuscada))
                .filter(c -> !Boolean.TRUE.equals(filtro.soloCoil()) || Boolean.TRUE.equals(c.getPermiteCoil()))
                .filter(c -> !Boolean.TRUE.equals(filtro.soloDobleTitulacion())
                        || Boolean.TRUE.equals(c.getPermiteDobleTitulacion()))
                .filter(c -> textoBuscado.isEmpty()
                        || normalizar(c.getUniversidadSocia()).contains(textoBuscado)
                        || normalizar(c.getPais()).contains(textoBuscado)
                        || normalizar(c.getCiudad()).contains(textoBuscado)
                        || normalizar(c.getCodigo()).contains(textoBuscado))
                .sorted(Comparator.comparing((Convenio c) -> c.getEstado() != EstadoConvenio.ACTIVO)
                        .thenComparing(Convenio::getPais)
                        .thenComparing(Convenio::getUniversidadSocia))
                .toList();
    }

    /**
     * Complejidad O(n): valida vigencia documental del convenio respecto a la fecha dada.
     */
    @Transactional(readOnly = true)
    public List<Convenio> listarVigentesAFecha(LocalDate fechaReferencia) {
        LocalDate ref = fechaReferencia != null ? fechaReferencia : LocalDate.now();
        return convenioRepository.findByEstado(EstadoConvenio.ACTIVO).stream()
                .filter(c -> (c.getFechaInicio() == null || !ref.isBefore(c.getFechaInicio()))
                        && (c.getFechaFin() == null || !ref.isAfter(c.getFechaFin())))
                .toList();
    }

    /**
     * Complejidad O(n log p): agrupa convenios activos por pais usando groupingBy (HashMap O(1) amortizado)
     * y preserva el orden alfabetico en LinkedHashMap.
     */
    @Transactional(readOnly = true)
    public Map<String, List<Convenio>> agruparActivosPorPais() {
        return convenioRepository.findByEstado(EstadoConvenio.ACTIVO).stream()
                .sorted(Comparator.comparing(Convenio::getPais).thenComparing(Convenio::getUniversidadSocia))
                .collect(Collectors.groupingBy(
                        Convenio::getPais,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));
    }

    @Transactional(readOnly = true)
    public Convenio obtenerPorId(Long id) {
        return convenioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Convenio no encontrado: " + id));
    }

    @Transactional
    public Convenio guardarConvenio(Convenio convenio, String actorEmail) {
        if (convenio.getFechaInicio() != null && convenio.getFechaFin() != null
                && convenio.getFechaFin().isBefore(convenio.getFechaInicio())) {
            throw new IllegalArgumentException("La fecha de fin del convenio no puede ser anterior a la fecha de inicio.");
        }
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
        EstadoConvenio anterior = convenio.getEstado();
        convenio.setEstado(nuevoEstado);
        Convenio guardado = convenioRepository.save(convenio);
        auditoriaService.registrarEvento(actorEmail, "ADMIN", "CAMBIAR_ESTADO_CONVENIO", "CONVENIO",
                String.valueOf(id), "Cambio de estado de " + anterior + " a " + nuevoEstado, "127.0.0.1");
        return guardado;
    }

    /**
     * Complejidad O(n log n): extrae paises unicos mediante distinct() (HashSet interno O(1))
     * y los ordena alfabeticamente para poblar filtros de UI/API.
     */
    @Transactional(readOnly = true)
    public List<String> listarPaisesDisponibles() {
        return convenioRepository.findAll().stream()
                .map(Convenio::getPais)
                .filter(p -> p != null && !p.isBlank())
                .distinct()
                .sorted()
                .toList();
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toLowerCase(Locale.ROOT);
    }
}
