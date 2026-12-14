package com.uai.global.service;

import com.uai.global.dto.FiltroConvocatoriaDTO;
import com.uai.global.model.Convocatoria;
import com.uai.global.model.EstadoConvocatoria;
import com.uai.global.model.PeriodoSemestral;
import com.uai.global.repository.ConvocatoriaRepository;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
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

    public static final int DIAS_UMBRAL_PROXIMA_A_VENCER = 15;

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
     * Complejidad O(n log n) donde n es el total de convocatorias:
     * filtrado combinable en una sola pasada O(n) + ordenamiento multicriterio O(n log n)
     * (vigentes primero -> fecha de cierre mas cercana -> mas vacantes disponibles).
     */
    @Transactional(readOnly = true)
    public List<Convocatoria> filtrarConvocatorias(FiltroConvocatoriaDTO filtro) {
        List<Convocatoria> base = convocatoriaRepository.findAll();
        if (filtro == null) {
            return base.stream()
                    .sorted(Comparator.comparing(Convocatoria::getFechaCierre))
                    .toList();
        }
        String pais = normalizar(filtro.pais());
        String carrera = normalizar(filtro.carrera());

        return base.stream()
                .filter(c -> filtro.estado() == null || c.getEstado() == filtro.estado())
                .filter(c -> filtro.modalidad() == null || c.getModalidad() == filtro.modalidad())
                .filter(c -> filtro.periodo() == null || c.getPeriodoSemestral() == filtro.periodo())
                .filter(c -> pais.isEmpty() || normalizar(c.getConvenio().getPais()).equals(pais))
                .filter(c -> carrera.isEmpty()
                        || "todas".equals(normalizar(c.getCarrerasElegibles()))
                        || normalizar(c.getCarrerasElegibles()).contains(carrera))
                .sorted(Comparator.comparing((Convocatoria c) -> c.getEstado() == EstadoConvocatoria.CERRADA)
                        .thenComparing(Convocatoria::getFechaCierre)
                        .thenComparing(Comparator.comparing(Convocatoria::getVacantesDisponibles).reversed()))
                .toList();
    }

    /**
     * Complejidad O(k log k) delegada al motor SQL/JPQL (indice idx_convocatorias_estado_cierre):
     * delega el filtro por ventana [hoy, hoy + diasMargen] y ordenamiento por fecha de cierre
     * directamente a ConvocatoriaRepository.findProximasAVencer(...).
     */
    @Transactional(readOnly = true)
    public List<Convocatoria> obtenerProximasAVencer(int diasMargen) {
        int margen = diasMargen > 0 ? diasMargen : DIAS_UMBRAL_PROXIMA_A_VENCER;
        LocalDate hoy = LocalDate.now();
        LocalDate limite = hoy.plusDays(margen);
        return convocatoriaRepository.findProximasAVencer(
                Set.of(EstadoConvocatoria.ABIERTA, EstadoConvocatoria.PROXIMA_A_VENCER),
                hoy,
                limite
        );
    }

    /**
     * Complejidad O(1): determina si la convocatoria dispara alerta de cierre (<= 15 dias).
     */
    public boolean esAlertaProximaAVencer(Convocatoria convocatoria) {
        if (convocatoria == null || convocatoria.getEstado() == EstadoConvocatoria.CERRADA) {
            return false;
        }
        if (convocatoria.getEstado() == EstadoConvocatoria.PROXIMA_A_VENCER) {
            return true;
        }
        long dias = contarDiasRestantes(convocatoria);
        return dias >= 0 && dias <= DIAS_UMBRAL_PROXIMA_A_VENCER;
    }

    /**
     * Complejidad O(1): calcula los dias restantes hasta la fecha limite de postulacion.
     */
    public long contarDiasRestantes(Convocatoria convocatoria) {
        if (convocatoria == null || convocatoria.getFechaCierre() == null) {
            return -1L;
        }
        return ChronoUnit.DAYS.between(LocalDate.now(), convocatoria.getFechaCierre());
    }

    @Transactional(readOnly = true)
    public List<Convocatoria> listarPorPeriodoYAnio(PeriodoSemestral periodo, Integer anio) {
        return convocatoriaRepository.findByPeriodoSemestralAndAnio(periodo, anio);
    }

    @Transactional(readOnly = true)
    public Convocatoria obtenerPorId(Long id) {
        return convocatoriaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Convocatoria no encontrada: " + id));
    }

    @Transactional
    public Convocatoria guardarConvocatoria(Convocatoria convocatoria, String actorEmail) {
        if (convocatoria.getFechaApertura() != null && convocatoria.getFechaCierre() != null
                && convocatoria.getFechaCierre().isBefore(convocatoria.getFechaApertura())) {
            throw new IllegalArgumentException("La fecha de cierre no puede ser anterior a la apertura.");
        }
        if (convocatoria.getVacantesDisponibles() != null && convocatoria.getVacantesTotales() != null
                && convocatoria.getVacantesDisponibles() > convocatoria.getVacantesTotales()) {
            throw new IllegalArgumentException("Las vacantes disponibles no pueden superar las vacantes totales.");
        }
        Convocatoria guardada = convocatoriaRepository.save(convocatoria);
        auditoriaService.registrarEvento(actorEmail, "ADMIN", "GUARDAR_CONVOCATORIA", "CONVOCATORIA",
                String.valueOf(guardada.getId()), guardada.getCodigo() + " - " + guardada.getTitulo(),
                "127.0.0.1");
        return guardada;
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toLowerCase(Locale.ROOT);
    }
}
