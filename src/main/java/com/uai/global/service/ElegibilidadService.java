package com.uai.global.service;

import com.uai.global.dto.CalculoPresupuestoRequestDTO;
import com.uai.global.dto.CalculoPresupuestoResponseDTO;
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
 * M07 - Motor estrella de evaluacion de elegibilidad y ranking multicriterio O(n log n).
 * Evalua el perfil academico y financiero del estudiante frente a todas las convocatorias vigentes.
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
     * Registro interno inmutable (Java 21 Record) que acompaña el ordenamiento multicriterio
     * sin alterar el contrato publico de OportunidadRankeadaDTO.
     */
    private record EvaluacionInterna(
            OportunidadRankeadaDTO oportunidad,
            boolean entraEnPresupuesto,
            BigDecimal ahorroAcademicoEstimado
    ) {
    }

    /**
     * ALGORITMO ESTRELLA — Complejidad temporal O(n log n) y espacial O(n),
     * donde n es el numero de convocatorias vigentes:
     * 1. Evaluacion lineal O(n): verifica 6 criterios ponderados (ciclo >= 6, carrera, promedio,
     *    creditos, idioma ingles y presupuesto) construyendo listas detalladas de cumplidos vs. pendientes.
     * 2. Ranking multicriterio O(n log n) con TimSort (Comparator estable):
     *    (a) Elegible primero -> (b) Mayor puntaje de compatibilidad ->
     *    (c) Entra en presupuesto disponible -> (d) Mayor ahorro academico por convenio ->
     *    (e) Menor costo de viaje estimado.
     * Si el presupuesto disponible no cubre movilidad presencial, recomienda automaticamente COIL (costo 0).
     */
    @Transactional(readOnly = true)
    public EvaluacionElegibilidadResponseDTO evaluarPerfil(EvaluacionElegibilidadRequestDTO request) {
        boolean cumpleBasePregrado = validator.esCicloElegiblePregrado(request.cicloActual());
        List<Convocatoria> vigentes = convocatoriaService.listarVigentes();

        boolean faltaPresupuestoPresencial = false;
        List<EvaluacionInterna> evaluadas = new ArrayList<>(vigentes.size());

        for (Convocatoria conv : vigentes) {
            EvaluacionInterna interna = evaluarConvocatoria(request, conv, cumpleBasePregrado);
            evaluadas.add(interna);
            if (conv.getModalidad() == Modalidad.PRESENCIAL
                    && request.presupuestoDisponibleUsd() != null
                    && !interna.entraEnPresupuesto()) {
                faltaPresupuestoPresencial = true;
            }
        }

        // Ordenamiento multicriterio O(n log n) con Comparator encadenado
        List<OportunidadRankeadaDTO> rankeadas = evaluadas.stream()
                .sorted(Comparator
                        .comparing((EvaluacionInterna e) -> e.oportunidad().elegible()).reversed()
                        .thenComparing(Comparator.comparingDouble(
                                (EvaluacionInterna e) -> e.oportunidad().puntajeCompatibilidad()).reversed())
                        .thenComparing(Comparator.comparing(EvaluacionInterna::entraEnPresupuesto).reversed())
                        .thenComparing(Comparator.comparing(EvaluacionInterna::ahorroAcademicoEstimado).reversed())
                        .thenComparing(e -> e.oportunidad().costoEstimadoUsd()))
                .map(EvaluacionInterna::oportunidad)
                .toList();

        long totalElegibles = rankeadas.stream().filter(OportunidadRankeadaDTO::elegible).count();
        long elegiblesCoil = rankeadas.stream()
                .filter(o -> o.elegible() && o.modalidad() == Modalidad.COIL)
                .count();

        String diagnostico;
        if (!cumpleBasePregrado) {
            diagnostico = "Veredicto orientativo: aun no cumples el requisito base de pregrado (6.o a 10.o ciclo). "
                    + "Prepara tu promedio, creditos e ingles para futuras convocatorias de Marzo y Junio.";
        } else if (faltaPresupuestoPresencial) {
            diagnostico = "Veredicto orientativo: cumples la regla base de pregrado y calificas a " + totalElegibles
                    + " convocatorias (" + elegiblesCoil + " en modalidad COIL). Como tu presupuesto es ajustado "
                    + "para viajes presenciales, recomendamos priorizar programas COIL con costo de viaje USD 0.";
        } else {
            diagnostico = "Veredicto orientativo FAVORABLE: cumples los requisitos base y calificas directamente a "
                    + totalElegibles + " convocatorias vigentes. Verifica >= 70% de homologacion antes de postular.";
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

    private EvaluacionInterna evaluarConvocatoria(EvaluacionElegibilidadRequestDTO req,
                                                  Convocatoria conv,
                                                  boolean cumpleBasePregrado) {
        List<String> cumplidos = new ArrayList<>();
        List<String> pendientes = new ArrayList<>();
        double puntaje = 0.0;

        // 1. Ciclo academico (25 pts) — Regla obligatoria UAI: pregrado >= 6.o y <= 10.o ciclo
        if (conv.getModalidad() == Modalidad.POSGRADO
                || (cumpleBasePregrado && req.cicloActual() != null && req.cicloActual() >= conv.getCicloMinimo())) {
            cumplidos.add("Ciclo academico cumple minimo (" + conv.getCicloMinimo() + ".o ciclo)");
            puntaje += 25.0;
        } else {
            pendientes.add("Requiere cursar al menos " + conv.getCicloMinimo() + ".o ciclo (regla pregrado 6.o-10.o)");
        }

        // 2. Carrera elegible (20 pts)
        if ("todas".equalsIgnoreCase(conv.getCarrerasElegibles().trim())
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

        // 6. Presupuesto y ahorro academico por convenio (10 pts + bono afinidad 5 pts con tope 100)
        CalculoPresupuestoResponseDTO finanzas = calcularFinanzasReferenciales(conv);
        BigDecimal costoEstimado = finanzas.costoTotalViaje();
        BigDecimal ahorroEstimado = finanzas.ahorroAcademicoConvenio();

        boolean entraEnPresupuesto = req.presupuestoDisponibleUsd() == null
                || costoEstimado.compareTo(req.presupuestoDisponibleUsd()) <= 0;
        if (entraEnPresupuesto) {
            cumplidos.add("Presupuesto compatible (viaje estimado USD " + costoEstimado
                    + ", ahorro convenio USD " + ahorroEstimado + ")");
            puntaje += 10.0;
        } else {
            pendientes.add("Costo referencial USD " + costoEstimado + " excede presupuesto disponible (USD "
                    + req.presupuestoDisponibleUsd() + ")");
        }

        if (conv.getVacantesDisponibles() == null || conv.getVacantesDisponibles() <= 0) {
            pendientes.add("Sin vacantes disponibles actualmente");
        }

        if (req.modalidadPreferida() != null && req.modalidadPreferida() == conv.getModalidad()) {
            puntaje = Math.min(100.0, puntaje + 5.0);
        }

        boolean elegible = pendientes.isEmpty();
        String recomendacion;
        if (conv.getModalidad() == Modalidad.COIL) {
            recomendacion = "Alternativa internacional COIL recomendada: costo de viaje USD 0, certificacion "
                    + "internacional y ahorro academico estimado USD " + ahorroEstimado + ".";
        } else if (elegible) {
            recomendacion = "Postulacion recomendada: verifica tu malla para superar el "
                    + conv.getPorcentajeHomologacionMinimo() + "% de homologacion (ahorro convenio USD "
                    + ahorroEstimado + ").";
        } else if (!entraEnPresupuesto) {
            recomendacion = "El presupuesto no cubre este viaje presencial; evalua un programa COIL (USD 0) "
                    + "o una movilidad nacional de menor costo.";
        } else {
            recomendacion = "Completa los requisitos pendientes para postular en la siguiente ventana (Marzo/Junio).";
        }

        OportunidadRankeadaDTO dto = new OportunidadRankeadaDTO(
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
        return new EvaluacionInterna(dto, entraEnPresupuesto, ahorroEstimado);
    }

    private CalculoPresupuestoResponseDTO calcularFinanzasReferenciales(Convocatoria conv) {
        DestinoPrograma d = conv.getDestinoPrograma();
        if (d == null) {
            return calculadoraService.calcularPresupuesto(new CalculoPresupuestoRequestDTO(
                    null,
                    conv.getConvenio().getPais(),
                    conv.getConvenio().getCiudad(),
                    conv.getModalidad(),
                    5,
                    conv.getModalidad() == Modalidad.COIL ? BigDecimal.ZERO : new BigDecimal("500.00"),
                    conv.getModalidad() == Modalidad.COIL ? BigDecimal.ZERO : new BigDecimal("280.00"),
                    conv.getModalidad() == Modalidad.COIL ? BigDecimal.ZERO : new BigDecimal("180.00"),
                    conv.getModalidad() == Modalidad.COIL ? BigDecimal.ZERO : new BigDecimal("50.00"),
                    conv.getModalidad() == Modalidad.COIL ? BigDecimal.ZERO : new BigDecimal("150.00"),
                    conv.getModalidad() == Modalidad.COIL ? BigDecimal.ZERO : new BigDecimal("80.00"),
                    conv.getModalidad() == Modalidad.COIL ? BigDecimal.ZERO : new BigDecimal("100.00"),
                    new BigDecimal("200.00"),
                    new BigDecimal("1500.00")
            ));
        }
        return calculadoraService.calcularPresupuesto(new CalculoPresupuestoRequestDTO(
                d.getId(), d.getPais(), d.getCiudad(), d.getModalidad(), d.getDuracionMeses(),
                d.getCostoPasajesRef(), d.getCostoAlojamientoMensualRef(),
                d.getCostoAlimentacionMensualRef(), d.getCostoTransporteMensualRef(),
                d.getCostoSeguroRef(), d.getCostoVisaRef(), d.getCostoOtrosRef(),
                d.getPensionUaiMensual(), d.getPensionDestinoMensual()
        ));
    }
}
