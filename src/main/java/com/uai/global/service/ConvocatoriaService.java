package com.uai.global.service;

import com.uai.global.dto.FiltroConvocatoriaDTO;
import com.uai.global.model.Convocatoria;
import com.uai.global.model.EstadoConvocatoria;
import com.uai.global.repository.ConvocatoriaRepository;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * M04 / M12 - Gestion de convocatorias y oportunidades de movilidad (Marzo y Junio).
 */
@Service
public class ConvocatoriaService {

    private final ConvocatoriaRepository convocatoriaRepository;
    private final AuditoriaService auditoriaService;

    public ConvocatoriaService(ConvocatoriaRepository convocatoriaRepository,
                               AuditoriaService auditoriaService) {
        this.convocatoriaRepository = convocatoriaRepository;
        this.auditoriaService = auditoriaService;
    }

    @Transactional(readOnly = true)
    public List<Convocatoria> listarTodas() {
        return convocatoriaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Convocatoria> listarVigentes() {
        return convocatoriaRepository.findByEstadoIn(
                Set.of(EstadoConvocatoria.ABIERTA, EstadoConvocatoria.PROXIMA_A_VENCER));
    }

    /**
     * Complejidad O(n log n): filtrado lineal O(n) por criterios multiples + orden por fecha de cierre O(n log n).
     */
    @Transactional(readOnly = true)
    public List<Convocatoria> filtrarConvocatorias(FiltroConvocatoriaDTO filtro) {
        List<Convocatoria> base = convocatoriaRepository.findAll();
        if (filtro == null) {
            return base;
        }
        return base.stream()
                .filter(c -> filtro.estado() == null || c.getEstado() == filtro.estado())
                .filter(c -> filtro.modalidad() == null || c.getModalidad() == filtro.modalidad())
                .filter(c -> filtro.periodo() == null || c.getPeriodoSemestral() == filtro.periodo())
                .filter(c -> filtro.pais() == null || filtro.pais().isBlank()
                        || c.getConvenio().getPais().equalsIgnoreCase(filtro.pais().trim()))
                .filter(c -> filtro.carrera() == null || filtro.carrera().isBlank()
                        || c.getCarrerasElegibles().equalsIgnoreCase("TODAS")
                        || c.getCarrerasElegibles().toLowerCase(Locale.ROOT)
                                .contains(filtro.carrera().trim().toLowerCase(Locale.ROOT)))
                .sorted(Comparator.comparing(Convocatoria::getFechaCierre))
                .toList();
    }

    /**
     * Complejidad O(n): detecta convocatorias vigentes que cierran dentro de los proximos diasMargen dias.
     */
    @Transactional(readOnly = true)
    public List<Convocatoria> obtenerProximasAVencer(int diasMargen) {
        LocalDate hoy = LocalDate.now();
        LocalDate limite = hoy.plusDays(Math.max(diasMargen, 1));
        return listarVigentes().stream()
                .filter(c -> c.getEstado() == EstadoConvocatoria.PROXIMA_A_VENCER
                        || (!c.getFechaCierre().isBefore(hoy) && !c.getFechaCierre().isAfter(limite)))
                .sorted(Comparator.comparing(Convocatoria::getFechaCierre))
                .toList();
    }

    @Transactional(readOnly = true)
    public Convocatoria obtenerPorId(Long id) {
        return convocatoriaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Convocatoria no encontrada: " + id));
    }

    @Transactional
    public Convocatoria guardarConvocatoria(Convocatoria convocatoria, String actorEmail) {
        Convocatoria guardada = convocatoriaRepository.save(convocatoria);
        auditoriaService.registrarEvento(actorEmail, "ADMIN", "GUARDAR_CONVOCATORIA", "CONVOCATORIA",
                String.valueOf(guardada.getId()), guardada.getCodigo() + " - " + guardada.getTitulo(),
                "127.0.0.1");
        return guardada;
    }
}
