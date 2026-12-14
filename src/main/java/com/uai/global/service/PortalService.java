package com.uai.global.service;

import com.uai.global.dto.PortalResumenDTO;
import com.uai.global.model.Convocatoria;
import com.uai.global.model.EstadoConvenio;
import com.uai.global.model.EstadoConvocatoria;
import com.uai.global.repository.ConvenioRepository;
import com.uai.global.repository.ConvocatoriaRepository;
import com.uai.global.repository.PostulacionRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * M01 - Portal institucional: resumen en vivo desde BD, destacadas y fechas proximas.
 */
@Service
public class PortalService {

    private final ConvenioRepository convenioRepository;
    private final ConvocatoriaRepository convocatoriaRepository;
    private final PostulacionRepository postulacionRepository;
    private final AuditoriaService auditoriaService;

    public PortalService(ConvenioRepository convenioRepository,
                         ConvocatoriaRepository convocatoriaRepository,
                         PostulacionRepository postulacionRepository,
                         AuditoriaService auditoriaService) {
        this.convenioRepository = convenioRepository;
        this.convocatoriaRepository = convocatoriaRepository;
        this.postulacionRepository = postulacionRepository;
        this.auditoriaService = auditoriaService;
    }

    /**
     * Complejidad O(c) sobre convenios activos para calcular paises unicos + conteos en BD.
     */
    @Transactional(readOnly = true)
    public PortalResumenDTO obtenerResumenPortal() {
        var activos = convenioRepository.findByEstado(EstadoConvenio.ACTIVO);
        long paisesUnicos = activos.stream()
                .map(c -> c.getPais().trim().toUpperCase())
                .distinct()
                .count();
        long abiertas = convocatoriaRepository.countByEstado(EstadoConvocatoria.ABIERTA)
                + convocatoriaRepository.countByEstado(EstadoConvocatoria.PROXIMA_A_VENCER);
        long totalPostulaciones = postulacionRepository.count();

        String anuncio = auditoriaService.obtenerParametro(
                "ANUNCIO_PORTAL",
                "Convocatorias de Movilidad Academica UAI 2026 abiertas."
        );
        String correo = auditoriaService.obtenerParametro(
                "CORREO_VINCULACION",
                "vinculacion@autonomadeica.edu.pe"
        );
        String telefono = auditoriaService.obtenerParametro(
                "TELEFONO_VINCULACION",
                "+51 (056) 261-234"
        );

        return new PortalResumenDTO(
                activos.size(),
                paisesUnicos,
                abiertas,
                totalPostulaciones,
                anuncio,
                correo,
                telefono
        );
    }

    @Transactional(readOnly = true)
    public List<Convocatoria> obtenerConvocatoriasDestacadas() {
        return convocatoriaRepository.findByDestacadaTrueOrderByFechaCierreAsc();
    }

    /**
     * Complejidad O(n log n) para ordenar las convocatorias vigentes por fecha de cierre ascendente.
     */
    @Transactional(readOnly = true)
    public List<Convocatoria> obtenerFechasProximas() {
        return convocatoriaRepository.findByEstadoIn(
                        Set.of(EstadoConvocatoria.ABIERTA, EstadoConvocatoria.PROXIMA_A_VENCER))
                .stream()
                .sorted(Comparator.comparing(Convocatoria::getFechaCierre))
                .limit(6)
                .toList();
    }
}
