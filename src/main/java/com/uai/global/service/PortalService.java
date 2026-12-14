package com.uai.global.service;

import com.uai.global.dto.PortalResumenDTO;
import com.uai.global.model.Convocatoria;
import com.uai.global.model.EstadoConvenio;
import com.uai.global.model.EstadoConvocatoria;
import com.uai.global.repository.ConvenioRepository;
import com.uai.global.repository.ConvocatoriaRepository;
import com.uai.global.repository.PostulacionRepository;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * M01 - Portal institucional: KPIs en vivo desde BD, convocatorias destacadas,
 * alertas de fechas proximas (<= 15 dias) y preguntas frecuentes oficiales UAI.
 */
@Service
public class PortalService {

    private static final int DIAS_ALERTA_CIERRE = 15;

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
     * Complejidad temporal O(c) y espacial O(p), donde c es el total de convenios activos
     * y p la cantidad de paises unicos. Se usa HashSet para deduplicar paises en O(1) amortizado
     * sin necesidad de ordenar la lista completa.
     */
    @Transactional(readOnly = true)
    public PortalResumenDTO obtenerResumenPortal() {
        var activos = convenioRepository.findByEstado(EstadoConvenio.ACTIVO);
        Set<String> paisesUnicos = new HashSet<>();
        for (var convenio : activos) {
            if (convenio.getPais() != null && !convenio.getPais().isBlank()) {
                paisesUnicos.add(convenio.getPais().trim().toUpperCase(Locale.ROOT));
            }
        }

        long abiertas = convocatoriaRepository.countByEstado(EstadoConvocatoria.ABIERTA)
                + convocatoriaRepository.countByEstado(EstadoConvocatoria.PROXIMA_A_VENCER);
        long totalPostulaciones = postulacionRepository.count();

        String anuncio = auditoriaService.obtenerParametro(
                "ANUNCIO_PORTAL",
                "Convocatorias de Movilidad Academica UAI 2026 abiertas (Periodos Marzo y Junio)."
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
                paisesUnicos.size(),
                abiertas,
                totalPostulaciones,
                anuncio,
                correo,
                telefono
        );
    }

    /**
     * Complejidad O(k) delegada al indice de BD ordenando destacadas por fecha de cierre.
     */
    @Transactional(readOnly = true)
    public List<Convocatoria> obtenerConvocatoriasDestacadas() {
        return convocatoriaRepository.findByDestacadaTrueOrderByFechaCierreAsc();
    }

    /**
     * Complejidad O(n log n) donde n es el numero de convocatorias vigentes.
     * Se usa Stream + Comparator (TimSort estable) para priorizar cierres mas cercanos.
     */
    @Transactional(readOnly = true)
    public List<Convocatoria> obtenerFechasProximas() {
        LocalDate hoy = LocalDate.now();
        return convocatoriaRepository.findByEstadoIn(
                        Set.of(EstadoConvocatoria.ABIERTA, EstadoConvocatoria.PROXIMA_A_VENCER))
                .stream()
                .filter(c -> c.getFechaCierre() != null && !c.getFechaCierre().isBefore(hoy))
                .sorted(Comparator.comparing(Convocatoria::getFechaCierre))
                .limit(6)
                .toList();
    }

    /**
     * Complejidad O(n log n): detecta alertas de convocatorias cuyo cierre ocurre en <= 15 dias.
     */
    @Transactional(readOnly = true)
    public List<Convocatoria> obtenerAlertasProximasAVencer(int diasMargen) {
        int margen = diasMargen > 0 ? diasMargen : DIAS_ALERTA_CIERRE;
        LocalDate hoy = LocalDate.now();
        LocalDate limite = hoy.plusDays(margen);
        return convocatoriaRepository.findByEstadoIn(
                        Set.of(EstadoConvocatoria.ABIERTA, EstadoConvocatoria.PROXIMA_A_VENCER))
                .stream()
                .filter(c -> c.getEstado() == EstadoConvocatoria.PROXIMA_A_VENCER
                        || (c.getFechaCierre() != null
                        && !c.getFechaCierre().isBefore(hoy)
                        && !c.getFechaCierre().isAfter(limite)))
                .sorted(Comparator.comparing(Convocatoria::getFechaCierre))
                .toList();
    }

    /**
     * Complejidad O(1): LinkedHashMap preserva el orden pedagogico de las FAQ oficiales UAI.
     */
    public Map<String, String> obtenerPreguntasFrecuentes() {
        Map<String, String> faq = new LinkedHashMap<>();
        faq.put("¿Debo pagar la pension de la universidad extranjera?",
                "No. Gracias al convenio UAI continuas pagando tu pension regular en la UAI (ahorrando 7x-8x respecto al destino) y solo asumes pasajes, alojamiento, alimentacion, transporte, seguro y visa.");
        faq.put("¿Desde que ciclo puedo postular en pregrado?",
                "Desde el 6.o hasta el 10.o ciclo en todas las carreras y sedes (Chincha, Ica y Huacho).");
        faq.put("¿Que es la regla del 70% de homologacion?",
                "Debes lograr al menos 70.0% de equivalencia entre tus cursos UAI y los de la universidad socia para no perder el ciclo academico.");
        faq.put("¿Que opcion tengo si mi presupuesto no alcanza para viajar?",
                "Puedes elegir la modalidad COIL (intercambio virtual colaborativo con certificacion internacional y costo de viaje USD 0).");
        faq.put("¿En que meses inician las convocatorias semestrales?",
                "Los periodos oficiales de movilidad son Marzo y Junio.");
        return faq;
    }
}
