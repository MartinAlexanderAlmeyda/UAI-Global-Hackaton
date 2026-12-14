package com.uai.global;

import com.uai.global.dto.CalculoPresupuestoRequestDTO;
import com.uai.global.model.Convocatoria;
import com.uai.global.model.EstadoConvocatoria;
import com.uai.global.model.EstadoPostulacion;
import com.uai.global.model.Modalidad;
import com.uai.global.model.NivelIngles;
import com.uai.global.model.Usuario;
import com.uai.global.validator.MovilidadValidator;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MovilidadValidatorUnitTest {

    private final MovilidadValidator validator = new MovilidadValidator();

    private Usuario crearEstudianteBase(int ciclo) {
        Usuario u = new Usuario();
        u.setCicloActual(ciclo);
        u.setPromedioPonderado(new BigDecimal("15.50"));
        u.setCreditosAprobados(120);
        u.setNivelIngles(NivelIngles.B1);
        return u;
    }

    private Convocatoria crearConvocatoriaBase(int vacantes, EstadoConvocatoria estado) {
        Convocatoria c = new Convocatoria();
        c.setModalidad(Modalidad.PRESENCIAL);
        c.setCicloMinimo(6);
        c.setPromedioMinimo(new BigDecimal("14.00"));
        c.setCreditosMinimos(100);
        c.setNivelInglesMinimo(NivelIngles.A2);
        c.setVacantesDisponibles(vacantes);
        c.setEstado(estado);
        c.setFechaCierre(LocalDate.now().plusDays(30));
        return c;
    }

    @Test
    @DisplayName("T08 - Pregrado en 4to ciclo es rechazado")
    void pregradoCiclo4EsRechazado() {
        assertThat(validator.esCicloElegiblePregrado(4)).isFalse();
        List<String> incumplimientos = validator.validarRequisitosPostulacion(
                crearEstudianteBase(4), crearConvocatoriaBase(5, EstadoConvocatoria.ABIERTA));
        assertThat(incumplimientos).anyMatch(msg -> msg.contains("6.o y 10.o ciclo"));
    }

    @Test
    @DisplayName("T09 - Valor limite: pregrado exactamente en 6to ciclo es permitido")
    void valorLimiteCiclo6EsPermitido() {
        assertThat(validator.esCicloElegiblePregrado(6)).isTrue();
        List<String> incumplimientos = validator.validarRequisitosPostulacion(
                crearEstudianteBase(6), crearConvocatoriaBase(5, EstadoConvocatoria.ABIERTA));
        assertThat(incumplimientos).isEmpty();
    }

    @Test
    @DisplayName("T10 - Homologacion de 65% es rechazada")
    void homologacion65EsRechazada() {
        assertThat(validator.cumpleHomologacionMinima(new BigDecimal("65.00"))).isFalse();
        assertThatThrownBy(() -> validator.validarPorcentajeHomologacion(new BigDecimal("65.00")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("70.0%");
    }

    @Test
    @DisplayName("T11 - Valor limite: homologacion exactamente 70.0% es permitida")
    void valorLimiteHomologacion70EsPermitida() {
        assertThat(validator.cumpleHomologacionMinima(new BigDecimal("70.00"))).isTrue();
        validator.validarPorcentajeHomologacion(new BigDecimal("70.00"));
    }

    @Test
    @DisplayName("T12 - Monto negativo en calculadora es rechazado")
    void montoNegativoEnCalculadoraEsRechazado() {
        var reqNegativo = new CalculoPresupuestoRequestDTO(
                null, "Chile", "Santiago", Modalidad.PRESENCIAL, 5,
                new BigDecimal("-100.00"), new BigDecimal("300.00"), new BigDecimal("200.00"),
                new BigDecimal("50.00"), new BigDecimal("100.00"), new BigDecimal("50.00"),
                new BigDecimal("50.00"), new BigDecimal("200.00"), new BigDecimal("1500.00")
        );
        assertThatThrownBy(() -> validator.validarDatosCalculadora(reqNegativo))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("pasajes");
    }

    @Test
    @DisplayName("T13 - Valor limite: convocatoria con 0 vacantes es rechazada")
    void convocatoriaConCeroVacantesEsRechazada() {
        List<String> incumplimientos = validator.validarRequisitosPostulacion(
                crearEstudianteBase(7), crearConvocatoriaBase(0, EstadoConvocatoria.ABIERTA));
        assertThat(incumplimientos).anyMatch(msg -> msg.contains("No hay vacantes disponibles"));
    }

    @Test
    @DisplayName("T14 - Archivo vacio o extension invalida es rechazado en expediente")
    void archivoVacioOExtensionInvalidaEsRechazado() {
        assertThatThrownBy(() -> validator.validarArchivoExpediente("virus.exe", "application/octet-stream", 1024))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Extension");
        assertThatThrownBy(() -> validator.validarArchivoExpediente("record.pdf", "application/pdf", 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("vacio");
    }

    @Test
    @DisplayName("T15 - Transiciones validas de los 7 estados de postulacion y bloqueo en estados finales")
    void flujoSieteEstadosDePostulacion() {
        assertThat(validator.esTransicionEstadoValida(EstadoPostulacion.BORRADOR, EstadoPostulacion.ENVIADA)).isTrue();
        assertThat(validator.esTransicionEstadoValida(EstadoPostulacion.ENVIADA, EstadoPostulacion.EN_REVISION)).isTrue();
        assertThat(validator.esTransicionEstadoValida(EstadoPostulacion.EN_REVISION, EstadoPostulacion.OBSERVADA)).isTrue();
        assertThat(validator.esTransicionEstadoValida(EstadoPostulacion.OBSERVADA, EstadoPostulacion.SUBSANADA)).isTrue();
        assertThat(validator.esTransicionEstadoValida(EstadoPostulacion.SUBSANADA, EstadoPostulacion.APROBADA)).isTrue();
        assertThat(validator.esTransicionEstadoValida(EstadoPostulacion.APROBADA, EstadoPostulacion.RECHAZADA)).isFalse();
        assertThat(validator.esTransicionEstadoValida(EstadoPostulacion.RECHAZADA, EstadoPostulacion.EN_REVISION)).isFalse();
    }
}
