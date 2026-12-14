package com.uai.global.service;

import com.uai.global.dto.EstadisticasInstitucionalesDTO;
import com.uai.global.dto.ResumenTasaAprobacionDTO;
import com.uai.global.model.AlcanceConvenio;
import com.uai.global.model.EstadoConvenio;
import com.uai.global.model.EstadoConvocatoria;
import com.uai.global.model.EstadoPostulacion;
import com.uai.global.model.Postulacion;
import com.uai.global.repository.ConvenioRepository;
import com.uai.global.repository.ConvocatoriaRepository;
import com.uai.global.repository.PostulacionRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * M13 - Estadisticas e indicadores institucionales calculados 100% sobre registros reales de BD
 * delegando agregaciones GROUP BY a JPQL (ConvenioRepository / PostulacionRepository) + exportacion CSV.
 */
@Service
public class EstadisticaService {

    private static final BigDecimal CIEN = new BigDecimal("100.00");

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
     * Complejidad temporal O(k log k + p) y espacial O(k):
     * - Delega el conteo y GROUP BY de convenios por pais, postulaciones por estado,
     *   participacion por sede y participacion por carrera directamente al motor SQL/JPQL
     *   (reduciendo transferencia de entidades completas desde PostgreSQL/H2).
     * - Ordena los k grupos agregados en LinkedHashMap (O(k log k)) para Chart.js.
     */
    @Transactional(readOnly = true)
    public EstadisticasInstitucionalesDTO obtenerEstadisticasInstitucionales() {
        long conveniosActivos = convenioRepository.countByEstado(EstadoConvenio.ACTIVO);
        long conveniosInternacionales = convenioRepository.countByEstadoAndAlcance(
                EstadoConvenio.ACTIVO, AlcanceConvenio.INTERNACIONAL);
        long conveniosNacionales = convenioRepository.countByEstadoAndAlcance(
                EstadoConvenio.ACTIVO, AlcanceConvenio.NACIONAL);

        long convocatoriasAbiertas = convocatoriaRepository.countByEstado(EstadoConvocatoria.ABIERTA);
        long convocatoriasProximas = convocatoriaRepository.countByEstado(EstadoConvocatoria.PROXIMA_A_VENCER);

        long totalPostulaciones = postulacionRepository.count();
        long aprobadas = postulacionRepository.countByEstado(EstadoPostulacion.APROBADA);
        long rechazadas = postulacionRepository.countByEstado(EstadoPostulacion.RECHAZADA);
        long enProceso = Math.max(0L, totalPostulaciones - aprobadas - rechazadas);

        // Consultas JPQL agrupadas directamente en BD
        Map<String, Long> conveniosPorPais = mapearFilasAgrupadas(
                convenioRepository.contarPorPaisAgrupado(EstadoConvenio.ACTIVO));
        Map<String, Long> postulacionesPorEstado = mapearFilasAgrupadas(
                postulacionRepository.contarPorEstadoAgrupado());
        Map<String, Long> participacionPorCarrera = mapearFilasAgrupadas(
                postulacionRepository.contarPorCarreraAgrupado());
        Map<String, Long> participacionPorSede = mapearFilasAgrupadas(
                postulacionRepository.contarPorSedeAgrupado());

        List<Postulacion> postulaciones = postulacionRepository.findAll();
        Map<String, Long> destinosTop = ordenarMapaDesc(
                postulaciones.stream()
                        .collect(Collectors.groupingBy(
                                p -> p.getConvocatoria().getConvenio().getPais() + " - "
                                        + p.getConvocatoria().getConvenio().getUniversidadSocia(),
                                Collectors.counting()))
        );

        return new EstadisticasInstitucionalesDTO(
                conveniosActivos,
                conveniosInternacionales,
                conveniosNacionales,
                convocatoriasAbiertas,
                convocatoriasProximas,
                totalPostulaciones,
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
     * Complejidad O(k log k + p): enriquece los KPIs reales con tasas exactas de aprobacion y rechazo.
     */
    @Transactional(readOnly = true)
    public ResumenTasaAprobacionDTO obtenerEstadisticasConTasas() {
        EstadisticasInstitucionalesDTO stats = obtenerEstadisticasInstitucionales();
        long total = stats.totalPostulaciones();
        BigDecimal tasaAprobacion = calcularPorcentaje(stats.postulacionesAprobadas(), total);
        BigDecimal tasaRechazo = calcularPorcentaje(stats.postulacionesRechazadas(), total);
        return new ResumenTasaAprobacionDTO(
                stats,
                tasaAprobacion,
                tasaRechazo,
                stats.postulacionesEnProceso()
        );
    }

    /**
     * Complejidad O(k): serializa en memoria con StringBuilder (O(1) amortizado por linea)
     * todos los KPIs reales en formato CSV RFC-4180 listo para descarga institucional.
     */
    @Transactional(readOnly = true)
    public String exportarResumenCsv() {
        ResumenTasaAprobacionDTO resumen = obtenerEstadisticasConTasas();
        EstadisticasInstitucionalesDTO stats = resumen.estadisticas();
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
        sb.append("Resumen,Tasa Aprobacion (%),").append(resumen.tasaAprobacionPorcentaje()).append("\n");
        sb.append("Resumen,Tasa Rechazo (%),").append(resumen.tasaRechazoPorcentaje()).append("\n");
        stats.conveniosPorPais().forEach((k, v) ->
                sb.append("Convenios por Pais,\"").append(escaparCsv(k)).append("\",").append(v).append("\n"));
        stats.participacionPorSede().forEach((k, v) ->
                sb.append("Participacion por Sede,\"").append(escaparCsv(k)).append("\",").append(v).append("\n"));
        stats.participacionPorCarrera().forEach((k, v) ->
                sb.append("Participacion por Carrera,\"").append(escaparCsv(k)).append("\",").append(v).append("\n"));
        stats.destinosTop().forEach((k, v) ->
                sb.append("Destinos Top,\"").append(escaparCsv(k)).append("\",").append(v).append("\n"));
        return sb.toString();
    }

    /**
     * Complejidad O(k log k): transforma resultados GROUP BY (Object[]{clave, conteo}) de JPQL
     * a un LinkedHashMap ordenado descendentemente por frecuencia.
     */
    private Map<String, Long> mapearFilasAgrupadas(List<Object[]> filas) {
        Map<String, Long> mapa = new LinkedHashMap<>();
        for (Object[] fila : filas) {
            if (fila == null || fila.length < 2 || fila[0] == null) {
                continue;
            }
            String clave = fila[0] instanceof Enum<?> e ? e.name() : String.valueOf(fila[0]);
            long conteo = fila[1] instanceof Number n ? n.longValue() : 0L;
            mapa.put(clave, conteo);
        }
        return ordenarMapaDesc(mapa);
    }

    private BigDecimal calcularPorcentaje(long parte, long total) {
        if (total <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.valueOf(parte)
                .multiply(CIEN)
                .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
    }

    private String escaparCsv(String valor) {
        return valor == null ? "" : valor.replace("\"", "\"\"");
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
