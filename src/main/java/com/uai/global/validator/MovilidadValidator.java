package com.uai.global.validator;

import com.uai.global.dto.CalculoPresupuestoRequestDTO;
import com.uai.global.model.Convocatoria;
import com.uai.global.model.EstadoConvocatoria;
import com.uai.global.model.EstadoPostulacion;
import com.uai.global.model.Modalidad;
import com.uai.global.model.Usuario;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * Validador central de reglas de negocio obligatorias de UAI Global.
 */
@Component
public class MovilidadValidator {

    public static final int CICLO_MINIMO_PREGRADO = 6;
    public static final int CICLO_MAXIMO_PREGRADO = 10;
    public static final BigDecimal HOMOLOGACION_MINIMA = new BigDecimal("70.00");
    public static final BigDecimal HOMOLOGACION_MAXIMA = new BigDecimal("100.00");
    public static final long TAMANO_MAXIMO_ARCHIVO_BYTES = 10L * 1024L * 1024L;

    private static final Set<String> EXTENSIONES_PERMITIDAS = Set.of(
            ".pdf", ".png", ".jpg", ".jpeg", ".docx"
    );

    private static final Set<String> MIME_PERMITIDOS = Set.of(
            "application/pdf",
            "image/png",
            "image/jpeg",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    );

    private static final Map<EstadoPostulacion, Set<EstadoPostulacion>> TRANSICIONES_VALIDAS = Map.of(
            EstadoPostulacion.BORRADOR, Set.of(EstadoPostulacion.ENVIADA),
            EstadoPostulacion.ENVIADA, Set.of(EstadoPostulacion.EN_REVISION, EstadoPostulacion.OBSERVADA, EstadoPostulacion.RECHAZADA),
            EstadoPostulacion.EN_REVISION, Set.of(EstadoPostulacion.OBSERVADA, EstadoPostulacion.APROBADA, EstadoPostulacion.RECHAZADA),
            EstadoPostulacion.OBSERVADA, Set.of(EstadoPostulacion.SUBSANADA, EstadoPostulacion.RECHAZADA),
            EstadoPostulacion.SUBSANADA, Set.of(EstadoPostulacion.EN_REVISION, EstadoPostulacion.OBSERVADA, EstadoPostulacion.APROBADA, EstadoPostulacion.RECHAZADA),
            EstadoPostulacion.APROBADA, Set.of(),
            EstadoPostulacion.RECHAZADA, Set.of()
    );

    /**
     * Complejidad O(1): verifica la regla de elegibilidad de pregrado (6.o a 10.o ciclo).
     */
    public boolean esCicloElegiblePregrado(Integer ciclo) {
        return ciclo != null && ciclo >= CICLO_MINIMO_PREGRADO && ciclo <= CICLO_MAXIMO_PREGRADO;
    }

    /**
     * Complejidad O(1): valida el rango obligatorio de homologacion academica [70.0%, 100.0%].
     */
    public boolean cumpleHomologacionMinima(BigDecimal porcentaje) {
        return porcentaje != null
                && porcentaje.compareTo(HOMOLOGACION_MINIMA) >= 0
                && porcentaje.compareTo(HOMOLOGACION_MAXIMA) <= 0;
    }

    /**
     * Complejidad O(1): rechaza porcentajes fuera de [70.0%, 100.0%] con mensaje explicito.
     */
    public void validarPorcentajeHomologacion(BigDecimal porcentaje) {
        if (porcentaje == null) {
            throw new IllegalArgumentException("El porcentaje de homologacion es obligatorio.");
        }
        if (porcentaje.compareTo(BigDecimal.ZERO) < 0 || porcentaje.compareTo(HOMOLOGACION_MAXIMA) > 0) {
            throw new IllegalArgumentException("El porcentaje de homologacion debe estar entre 0% y 100%.");
        }
        if (porcentaje.compareTo(HOMOLOGACION_MINIMA) < 0) {
            throw new IllegalArgumentException("La homologacion minima obligatoria es de 70.0% para no perder el ciclo.");
        }
    }

    /**
     * Complejidad O(1): consulta en HashMap/Set si la transicion entre los 7 estados es valida.
     */
    public boolean esTransicionEstadoValida(EstadoPostulacion actual, EstadoPostulacion destino) {
        if (actual == null || destino == null) {
            return false;
        }
        return TRANSICIONES_VALIDAS.getOrDefault(actual, Set.of()).contains(destino);
    }

    /**
     * Complejidad O(1): evalua los requisitos academicos del estudiante frente a la convocatoria.
     */
    public List<String> validarRequisitosPostulacion(Usuario estudiante, Convocatoria convocatoria) {
        List<String> incumplimientos = new ArrayList<>();
        if (estudiante == null || convocatoria == null) {
            incumplimientos.add("Estudiante o convocatoria invalida.");
            return incumplimientos;
        }
        if (convocatoria.getModalidad() != Modalidad.POSGRADO) {
            if (!esCicloElegiblePregrado(estudiante.getCicloActual())) {
                incumplimientos.add("Pregrado requiere cursar entre el 6.o y 10.o ciclo.");
            } else if (estudiante.getCicloActual() < convocatoria.getCicloMinimo()) {
                incumplimientos.add("Ciclo minimo requerido por convocatoria: " + convocatoria.getCicloMinimo());
            }
        }
        if (estudiante.getPromedioPonderado() == null
                || estudiante.getPromedioPonderado().compareTo(convocatoria.getPromedioMinimo()) < 0) {
            incumplimientos.add("Promedio minimo requerido: " + convocatoria.getPromedioMinimo());
        }
        if (estudiante.getCreditosAprobados() == null
                || estudiante.getCreditosAprobados() < convocatoria.getCreditosMinimos()) {
            incumplimientos.add("Creditos minimos requeridos: " + convocatoria.getCreditosMinimos());
        }
        if (estudiante.getNivelIngles() == null
                || !estudiante.getNivelIngles().cumpleMinimo(convocatoria.getNivelInglesMinimo())) {
            incumplimientos.add("Nivel de ingles minimo requerido: " + convocatoria.getNivelInglesMinimo());
        }
        if (convocatoria.getEstado() == EstadoConvocatoria.CERRADA
                || (convocatoria.getFechaCierre() != null && convocatoria.getFechaCierre().isBefore(LocalDate.now()))) {
            incumplimientos.add("La convocatoria se encuentra cerrada.");
        }
        if (convocatoria.getVacantesDisponibles() == null || convocatoria.getVacantesDisponibles() <= 0) {
            incumplimientos.add("No hay vacantes disponibles en esta convocatoria.");
        }
        return incumplimientos;
    }

    /**
     * Complejidad O(1): rechaza postulaciones duplicadas del mismo estudiante a la misma convocatoria.
     */
    public void validarPostulacionNoDuplicada(boolean yaPostulo) {
        if (yaPostulo) {
            throw new IllegalStateException("Ya registraste una postulacion para esta convocatoria.");
        }
    }

    /**
     * Complejidad O(1): valida montos no negativos y duracion valida en la calculadora.
     */
    public void validarDatosCalculadora(CalculoPresupuestoRequestDTO request) {
        if (request == null) {
            throw new IllegalArgumentException("La solicitud de calculo no puede ser nula.");
        }
        if (request.meses() == null || request.meses() < 1 || request.meses() > 24) {
            throw new IllegalArgumentException("La duracion en meses debe estar entre 1 y 24.");
        }
        validarNoNegativo(request.pasajes(), "pasajes");
        validarNoNegativo(request.alojamientoMensual(), "alojamientoMensual");
        validarNoNegativo(request.alimentacionMensual(), "alimentacionMensual");
        validarNoNegativo(request.transporteLocalMensual(), "transporteLocalMensual");
        validarNoNegativo(request.seguroInternacional(), "seguroInternacional");
        validarNoNegativo(request.visa(), "visa");
        validarNoNegativo(request.otrosGastos(), "otrosGastos");
        validarNoNegativo(request.pensionUaiMensual(), "pensionUaiMensual");
        validarNoNegativo(request.pensionDestinoMensual(), "pensionDestinoMensual");
    }

    /**
     * Complejidad O(1): valida extension, tipo MIME y tamano maximo de archivo del expediente digital.
     */
    public void validarArchivoExpediente(String nombreArchivo, String tipoMime, long tamanoBytes) {
        if (nombreArchivo == null || nombreArchivo.isBlank()) {
            throw new IllegalArgumentException("El nombre del archivo es obligatorio.");
        }
        String nombreNormalizado = nombreArchivo.trim().toLowerCase(Locale.ROOT);
        boolean extensionValida = EXTENSIONES_PERMITIDAS.stream().anyMatch(nombreNormalizado::endsWith);
        if (!extensionValida) {
            throw new IllegalArgumentException("Extension de archivo no permitida. Use .pdf, .png, .jpg, .jpeg o .docx.");
        }
        if (tamanoBytes <= 0 || tamanoBytes > TAMANO_MAXIMO_ARCHIVO_BYTES) {
            throw new IllegalArgumentException("El archivo esta vacio o supera el limite de 10 MB.");
        }
        if (tipoMime == null || !MIME_PERMITIDOS.contains(tipoMime)) {
            throw new IllegalArgumentException("Formato de archivo no permitido. Use PDF, PNG, JPG o DOCX.");
        }
    }

    private void validarNoNegativo(BigDecimal valor, String campo) {
        if (valor != null && valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El campo '" + campo + "' no puede ser negativo.");
        }
    }
}
