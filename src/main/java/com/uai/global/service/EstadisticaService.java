package com.uai.global.service;

import com.uai.global.dto.EstadisticasInstitucionalesDTO;
import com.uai.global.model.AlcanceConvenio;
import com.uai.global.model.Convenio;
import com.uai.global.model.EstadoConvenio;
import com.uai.global.model.EstadoConvocatoria;
import com.uai.global.model.EstadoPostulacion;
import com.uai.global.model.Postulacion;
import com.uai.global.repository.ConvenioRepository;
import com.uai.global.repository.ConvocatoriaRepository;
import com.uai.global.repository.PostulacionRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * M13 - Estadisticas e indicadores institucionales calculados 100% sobre registros reales de BD.
 */
@Service
public class EstadisticaService {

    private final ConvenioRepository convenioRepository;
    private final ConvocatoriaRepository convocatoriaRepository;
    private final PostulacionRepository postulacionRepository;

    public EstadisticaService(ConvenioRepository convenioRepository,
                              ConvocatoriaRepository convocatoriaRepository,
                              PostulacionRepository postulacionRepository) {
        this.convenioRepository = convenioRepository;
        this.convocatoriaRepository = convocatoriaRepository;
        this.postulacionRepository = postulacionRepository;
    }

    /**
     * Complejidad O(c + p + k log k): agrupa en una sola pasada sobre convenios (c) y postulaciones (p)
     * con Collectors.groupingBy (HashMap O(1) amortizado) y ordena las entradas resultantes.
     */
    @Transactional(readOnly = true)
    public EstadisticasInstitucionalesDTO obtenerEstadisticasInstitucionales() {
        List<Convenio> conveniosActivosList = convenioRepository.findByEstado(EstadoConvenio.ACTIVO);
        long conveniosInternacionales = convenioRepository.countByEstadoAndAlcance(
                EstadoConvenio.ACTIVO, AlcanceConvenio.INTERNACIONAL);
        long conveniosNacionales = convenioRepository.countByEstadoAndAlcance(
                EstadoConvenio.ACTIVO, AlcanceConvenio.NACIONAL);

        long convocatoriasAbiertas = convocatoriaRepository.countByEstado(EstadoConvocatoria.ABIERTA);
        long convocatoriasProximas = convocatoriaRepository.countByEstado(EstadoConvocatoria.PROXIMA_A_VENCER);

        List<Postulacion> postulaciones = postulacionRepository.findAll();
        long aprobadas = postulaciones.stream().filter(p -> p.getEstado() == EstadoPostulacion.APROBADA).count();
        long rechazadas = postulaciones.stream().filter(p -> p.getEstado() == EstadoPostulacion.RECHAZADA).count();
        long enProceso = postulaciones.size() - aprobadas - rechazadas;

        Map<String, Long> conveniosPorPais = ordenarMapaDesc(
                conveniosActivosList.stream()
                        .collect(Collectors.groupingBy(Convenio::getPais, Collectors.counting()))
        );

        Map<String, Long> postulacionesPorEstado = ordenarMapaDesc(
                postulaciones.stream()
                        .collect(Collectors.groupingBy(p -> p.getEstado().name(), Collectors.counting()))
        );

        Map<String, Long> participacionPorCarrera = ordenarMapaDesc(
                postulaciones.stream()
                        .collect(Collectors.groupingBy(
                                p -> p.getEstudiante().getCarrera() != null ? p.getEstudiante().getCarrera() : "Sin especificar",
                                Collectors.counting()))
        );

        Map<String, Long> participacionPorSede = ordenarMapaDesc(
                postulaciones.stream()
                        .collect(Collectors.groupingBy(
                                p -> p.getEstudiante().getSede().name(),
                                Collectors.counting()))
        );

        Map<String, Long> destinosTop = ordenarMapaDesc(
                postulaciones.stream()
                        .collect(Collectors.groupingBy(
                                p -> p.getConvocatoria().getConvenio().getPais() + " - "
                                        + p.getConvocatoria().getConvenio().getUniversidadSocia(),
                                Collectors.counting()))
        );

        return new EstadisticasInstitucionalesDTO(
                conveniosActivosList.size(),
                conveniosInternacionales,
                conveniosNacionales,
                convocatoriasAbiertas,
                convocatoriasProximas,
                postulaciones.size(),
                aprobadas,
                rechazadas,
                enProceso,
                conveniosPorPais,
                postulacionesPorEstado,
                participacionPorCarrera,
                participacionPorSede,
                destinosTop
        );
    }

    /**
     * Complejidad O(k): serializa los KPIs reales en formato CSV descargable.
     */
    @Transactional(readOnly = true)
    public String exportarResumenCsv() {
        EstadisticasInstitucionalesDTO stats = obtenerEstadisticasInstitucionales();
        StringBuilder sb = new StringBuilder();
        sb.append("Categoria,Indicador,Valor\n");
        sb.append("Resumen,Convenios Activos,").append(stats.conveniosActivos()).append("\n");
        sb.append("Resumen,Convenios Internacionales,").append(stats.conveniosInternacionales()).append("\n");
        sb.append("Resumen,Convenios Nacionales,").append(stats.conveniosNacionales()).append("\n");
        sb.append("Resumen,Convocatorias Abiertas,").append(stats.convocatoriasAbiertas()).append("\n");
        sb.append("Resumen,Convocatorias Proximas a Vencer,").append(stats.convocatoriasProximasAVencer()).append("\n");
        sb.append("Resumen,Total Postulaciones,").append(stats.totalPostulaciones()).append("\n");
        sb.append("Resumen,Postulaciones Aprobadas,").append(stats.postulacionesAprobadas()).append("\n");
        sb.append("Resumen,Postulaciones Rechazadas,").append(stats.postulacionesRechazadas()).append("\n");
        stats.conveniosPorPais().forEach((k, v) ->
                sb.append("Convenios por Pais,\"").append(k).append("\",").append(v).append("\n"));
        stats.participacionPorSede().forEach((k, v) ->
                sb.append("Participacion por Sede,\"").append(k).append("\",").append(v).append("\n"));
        stats.participacionPorCarrera().forEach((k, v) ->
                sb.append("Participacion por Carrera,\"").append(k).append("\",").append(v).append("\n"));
        return sb.toString();
    }

    private Map<String, Long> ordenarMapaDesc(Map<String, Long> origen) {
        return origen.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }
}
