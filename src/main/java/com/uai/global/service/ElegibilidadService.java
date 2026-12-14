package com.uai.global.service;

import com.uai.global.dto.CalculoPresupuestoRequestDTO;
import com.uai.global.dto.EvaluacionElegibilidadRequestDTO;
import com.uai.global.dto.EvaluacionElegibilidadResponseDTO;
import com.uai.global.dto.OportunidadRankeadaDTO;
import com.uai.global.model.Convocatoria;
import com.uai.global.model.DestinoPrograma;
import com.uai.global.model.Modalidad;
import com.uai.global.model.NivelIngles;
import com.uai.global.model.Usuario;
import com.uai.global.repository.UsuarioRepository;
import com.uai.global.validator.MovilidadValidator;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * M07 - Motor de evaluacion de elegibilidad y ranking multicriterio O(n log n).
 */
@Service
public class ElegibilidadService {

    private final ConvocatoriaService convocatoriaService;
    private final CalculadoraService calculadoraService;
    private final UsuarioRepository usuarioRepository;
    private final MovilidadValidator validator;

    public ElegibilidadService(ConvocatoriaService convocatoriaService,
                               CalculadoraService calculadoraService,
                               UsuarioRepository usuarioRepository,
                               MovilidadValidator validator) {
        this.convocatoriaService = convocatoriaService;
        this.calculadoraService = calculadoraService;
        this.usuarioRepository = usuarioRepository;
        this.validator = validator;
    }

    /**
     * Complejidad O(n log n) donde n es el numero de convocatorias vigentes:
     * - Evaluacion de requisitos y puntaje multicriterio por convocatoria: O(n).
     * - Ordenamiento del ranking (elegibles primero, luego mayor puntaje): O(n log n).
     */
    @Transactional(readOnly = true)
    public EvaluacionElegibilidadResponseDTO evaluarPerfil(EvaluacionElegibilidadRequestDTO request) {
        boolean cumpleBasePregrado = validator.esCicloElegiblePregrado(request.cicloActual());
        List<Convocatoria> vigentes = convocatoriaService.listarVigentes();

        boolean faltaPresupuestoPresencial = false;
        List<OportunidadRankeadaDTO> evaluadas = new ArrayList<>(vigentes.size());

        for (Convocatoria conv : vigentes) {
            OportunidadRankeadaDTO item = evaluarConvocatoria(request, conv, cumpleBasePregrado);
            evaluadas.add(item);
            if (conv.getModalidad() == Modalidad.PRESENCIAL
                    && request.presupuestoDisponibleUsd() != null
                    && item.costoEstimadoUsd().compareTo(request.presupuestoDisponibleUsd()) > 0) {
                faltaPresupuestoPresencial = true;
            }
        }

        // Ordenamiento multicriterio O(n log n): elegibles primero -> mayor puntaje -> menor costo
        List<OportunidadRankeadaDTO> rankeadas = evaluadas.stream()
                .sorted(Comparator.comparing(OportunidadRankeadaDTO::elegible).reversed()
                        .thenComparing(Comparator.comparingDouble(OportunidadRankeadaDTO::puntajeCompatibilidad).reversed())
                        .thenComparing(OportunidadRankeadaDTO::costoEstimadoUsd))
                .toList();

        long totalElegibles = rankeadas.stream().filter(OportunidadRankeadaDTO::elegible).count();
        String diagnostico;
        if (!cumpleBasePregrado) {
            diagnostico = "Aun no cumples el requisito base de pregrado (6.o a 10.o ciclo). "
                    + "Puedes prepararte fortaleciendo tu promedio, ingles y revisando programas COIL.";
        } else if (faltaPresupuestoPresencial) {
            diagnostico = "Cumples el ciclo minimo de pregrado y calificas a " + totalElegibles
                    + " convocatorias. Por presupuesto ajustado, te recomendamos priorizar programas COIL (costo viaje USD 0).";
        } else {
            diagnostico = "Perfil competitivo: cumples los requisitos base y calificas directamente a "
                    + totalElegibles + " convocatorias vigentes.";
        }

        return new EvaluacionElegibilidadResponseDTO(
                cumpleBasePregrado,
                faltaPresupuestoPresencial,
                diagnostico,
                rankeadas
        );
    }

    @Transactional(readOnly = true)
    public EvaluacionElegibilidadResponseDTO evaluarUsuarioAutenticado(String emailUsuario, BigDecimal presupuestoUsd) {
        Usuario u = usuarioRepository.findByEmailIgnoreCase(emailUsuario)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + emailUsuario));
        EvaluacionElegibilidadRequestDTO req = new EvaluacionElegibilidadRequestDTO(
                u.getCarrera(),
                u.getCicloActual(),
                u.getPromedioPonderado(),
                u.getCreditosAprobados(),
                u.getNivelIngles(),
                presupuestoUsd,
                null
        );
        return evaluarPerfil(req);
    }

    private OportunidadRankeadaDTO evaluarConvocatoria(EvaluacionElegibilidadRequestDTO req,
                                                       Convocatoria conv,
                                                       boolean cumpleBasePregrado) {
        List<String> cumplidos = new ArrayList<>();
        List<String> pendientes = new ArrayList<>();
        double puntaje = 0.0;

        // 1. Ciclo academico (25 pts)
        if (conv.getModalidad() == Modalidad.POSGRADO
                || (cumpleBasePregrado && req.cicloActual() != null && req.cicloActual() >= conv.getCicloMinimo())) {
            cumplidos.add("Ciclo academico cumple minimo (" + conv.getCicloMinimo() + ".o ciclo)");
            puntaje += 25.0;
        } else {
            pendientes.add("Requiere cursar al menos " + conv.getCicloMinimo() + ".o ciclo (regla pregrado 6.o-10.o)");
        }

        // 2. Carrera (20 pts)
        if (conv.getCarrerasElegibles().equalsIgnoreCase("TODAS")
                || (req.carrera() != null && !req.carrera().isBlank()
                && conv.getCarrerasElegibles().toLowerCase(Locale.ROOT)
                .contains(req.carrera().trim().toLowerCase(Locale.ROOT)))) {
            cumplidos.add("Carrera compatible con el convenio");
            puntaje += 20.0;
        } else {
            pendientes.add("Carrera fuera de las habilitadas: " + conv.getCarrerasElegibles());
        }

        // 3. Promedio ponderado (20 pts)
        if (req.promedioPonderado() != null
                && req.promedioPonderado().compareTo(conv.getPromedioMinimo()) >= 0) {
            cumplidos.add("Promedio ponderado cumple minimo (" + conv.getPromedioMinimo() + ")");
            puntaje += 20.0;
        } else {
            pendientes.add("Promedio minimo requerido: " + conv.getPromedioMinimo());
        }

        // 4. Creditos aprobados (15 pts)
        if (req.creditosAprobados() != null && req.creditosAprobados() >= conv.getCreditosMinimos()) {
            cumplidos.add("Creditos aprobados suficientes (" + conv.getCreditosMinimos() + "+)");
            puntaje += 15.0;
        } else {
            pendientes.add("Requiere minimo " + conv.getCreditosMinimos() + " creditos aprobados");
        }

        // 5. Idioma ingles (10 pts)
        NivelIngles nivelActual = req.nivelIngles() != null ? req.nivelIngles() : NivelIngles.NINGUNO;
        if (nivelActual.cumpleMinimo(conv.getNivelInglesMinimo())) {
            cumplidos.add("Nivel de ingles cumple (" + conv.getNivelInglesMinimo() + ")");
            puntaje += 10.0;
        } else {
            pendientes.add("Nivel de ingles requerido: " + conv.getNivelInglesMinimo());
        }

        // 6. Presupuesto y afinidad de modalidad (10 pts)
        BigDecimal costoEstimado = calcularCostoReferencial(conv);
        if (req.presupuestoDisponibleUsd() == null
                || costoEstimado.compareTo(req.presupuestoDisponibleUsd()) <= 0) {
            cumplidos.add("Presupuesto compatible (estimado USD " + costoEstimado + ")");
            puntaje += 10.0;
        } else {
            pendientes.add("Costo referencial USD " + costoEstimado + " excede presupuesto disponible");
        }

        if (req.modalidadPreferida() != null && req.modalidadPreferida() == conv.getModalidad()) {
            puntaje = Math.min(100.0, puntaje + 5.0);
        }

        boolean elegible = pendientes.isEmpty() && conv.getVacantesDisponibles() > 0;
        String recomendacion;
        if (conv.getModalidad() == Modalidad.COIL) {
            recomendacion = "Excelente alternativa internacional virtual con costo de viaje USD 0 y certificacion.";
        } else if (elegible) {
            recomendacion = "Postulacion recomendada: verifica tu malla para superar el "
                    + conv.getPorcentajeHomologacionMinimo() + "% de homologacion.";
        } else {
            recomendacion = "Revisa los requisitos pendientes o considera modalidad COIL mientras completas el perfil.";
        }

        return new OportunidadRankeadaDTO(
                conv.getId(),
                conv.getCodigo(),
                conv.getTitulo(),
                conv.getConvenio().getUniversidadSocia(),
                conv.getConvenio().getPais(),
                conv.getModalidad(),
                elegible,
                Math.round(puntaje * 10.0) / 10.0,
                conv.getPorcentajeHomologacionMinimo(),
                costoEstimado,
                cumplidos,
                pendientes,
                recomendacion
        );
    }

    private BigDecimal calcularCostoReferencial(Convocatoria conv) {
        if (conv.getModalidad() == Modalidad.COIL) {
            return BigDecimal.ZERO;
        }
        DestinoPrograma d = conv.getDestinoPrograma();
        if (d == null) {
            return new BigDecimal("2500.00");
        }
        CalculoPresupuestoRequestDTO req = new CalculoPresupuestoRequestDTO(
                d.getId(), d.getPais(), d.getCiudad(), d.getModalidad(), d.getDuracionMeses(),
                d.getCostoPasajesRef(), d.getCostoAlojamientoMensualRef(),
                d.getCostoAlimentacionMensualRef(), d.getCostoTransporteMensualRef(),
                d.getCostoSeguroRef(), d.getCostoVisaRef(), d.getCostoOtrosRef(),
                d.getPensionUaiMensual(), d.getPensionDestinoMensual()
        );
        return calculadoraService.calcularPresupuesto(req).costoTotalViaje();
    }
}
