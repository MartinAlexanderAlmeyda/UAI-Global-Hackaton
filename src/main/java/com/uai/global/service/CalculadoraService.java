package com.uai.global.service;

import com.uai.global.dto.CalculoPresupuestoRequestDTO;
import com.uai.global.dto.CalculoPresupuestoResponseDTO;
import com.uai.global.dto.ComparacionDestinoDTO;
import com.uai.global.dto.DesglosePresupuestoDTO;
import com.uai.global.model.DestinoPrograma;
import com.uai.global.model.EstimacionPresupuesto;
import com.uai.global.model.Modalidad;
import com.uai.global.model.Usuario;
import com.uai.global.repository.DestinoProgramaRepository;
import com.uai.global.repository.EstimacionPresupuestoRepository;
import com.uai.global.repository.UsuarioRepository;
import com.uai.global.validator.MovilidadValidator;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * M06 - Calculadora integral de movilidad, desglose porcentual y comparador financiero entre destinos.
 */
@Service
public class CalculadoraService {

    private static final BigDecimal CIEN = new BigDecimal("100.00");
    private static final BigDecimal UMBRAL_RECOMENDACION_COIL = new BigDecimal("3500.00");
    private static final String NOTA_ORIENTATIVA =
            "Estimacion orientativa referencial en USD. Gracias al convenio UAI continuas pagando tu pension UAI "
            + "(no pagas la pension de destino). No constituye cotizacion garantizada.";

    private final EstimacionPresupuestoRepository estimacionRepository;
    private final DestinoProgramaRepository destinoProgramaRepository;
    private final UsuarioRepository usuarioRepository;
    private final MovilidadValidator validator;

    public CalculadoraService(EstimacionPresupuestoRepository estimacionRepository,
                              DestinoProgramaRepository destinoProgramaRepository,
                              UsuarioRepository usuarioRepository,
                              MovilidadValidator validator) {
        this.estimacionRepository = estimacionRepository;
        this.destinoProgramaRepository = destinoProgramaRepository;
        this.usuarioRepository = usuarioRepository;
        this.validator = validator;
    }

    /**
     * Complejidad temporal O(1) y espacial O(1):
     * evalua directamente con BigDecimal (precision exacta monetaria, sin errores de punto flotante)
     * la formula oficial UAI:
     *   costoTotalViaje = pasajes + visa + seguro + otros + (alojamiento + alimentacion + transporte) * meses
     *   (si modalidad == COIL -> costoTotalViaje = 0.00)
     *   ahorroAcademicoConvenio = max(0, (pensionDestinoMensual - pensionUaiMensual) * meses)
     */
    public CalculoPresupuestoResponseDTO calcularPresupuesto(CalculoPresupuestoRequestDTO request) {
        validator.validarDatosCalculadora(request);

        BigDecimal meses = BigDecimal.valueOf(request.meses());
        BigDecimal pensionUai = valorODefecto(request.pensionUaiMensual(), new BigDecimal("200.00"));
        BigDecimal pensionDestino = valorODefecto(request.pensionDestinoMensual(), new BigDecimal("1500.00"));

        BigDecimal costosFijos;
        BigDecimal costosMensualesTotal;
        BigDecimal costoTotalViaje;

        if (request.modalidad() == Modalidad.COIL) {
            costosFijos = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            costosMensualesTotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            costoTotalViaje = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        } else {
            costosFijos = valorODefecto(request.pasajes(), BigDecimal.ZERO)
                    .add(valorODefecto(request.visa(), BigDecimal.ZERO))
                    .add(valorODefecto(request.seguroInternacional(), BigDecimal.ZERO))
                    .add(valorODefecto(request.otrosGastos(), BigDecimal.ZERO))
                    .setScale(2, RoundingMode.HALF_UP);

            BigDecimal sumaMensual = valorODefecto(request.alojamientoMensual(), BigDecimal.ZERO)
                    .add(valorODefecto(request.alimentacionMensual(), BigDecimal.ZERO))
                    .add(valorODefecto(request.transporteLocalMensual(), BigDecimal.ZERO));

            costosMensualesTotal = sumaMensual.multiply(meses).setScale(2, RoundingMode.HALF_UP);
            costoTotalViaje = costosFijos.add(costosMensualesTotal).setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal inversionUaiTotal = pensionUai.multiply(meses).setScale(2, RoundingMode.HALF_UP);
        BigDecimal costoSinConvenioDestino = pensionDestino.multiply(meses).setScale(2, RoundingMode.HALF_UP);
        BigDecimal ahorro = pensionDestino.subtract(pensionUai)
                .multiply(meses)
                .max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);

        boolean recomiendaCoil = request.modalidad() != Modalidad.COIL
                && costoTotalViaje.compareTo(UMBRAL_RECOMENDACION_COIL) > 0;

        return new CalculoPresupuestoResponseDTO(
                request.pais() != null ? request.pais() : "Por definir",
                request.ciudad() != null ? request.ciudad() : "Por definir",
                request.modalidad(),
                request.meses(),
                costosFijos,
                costosMensualesTotal,
                costoTotalViaje,
                inversionUaiTotal,
                costoSinConvenioDestino,
                ahorro,
                NOTA_ORIENTATIVA,
                recomiendaCoil
        );
    }

    /**
     * Complejidad O(1): construye el desglose monetario y porcentual de los 7 rubros del viaje
     * usando LinkedHashMap para mantener un orden legible y consistente para graficos Chart.js.
     */
    public DesglosePresupuestoDTO calcularConDesglosePorcentual(CalculoPresupuestoRequestDTO request) {
        CalculoPresupuestoResponseDTO resumen = calcularPresupuesto(request);
        BigDecimal meses = BigDecimal.valueOf(request.meses());
        boolean esCoil = request.modalidad() == Modalidad.COIL;

        Map<String, BigDecimal> montos = new LinkedHashMap<>();
        montos.put("pasajes", esCoil ? cero() : escala2(valorODefecto(request.pasajes(), BigDecimal.ZERO)));
        montos.put("alojamiento", esCoil ? cero() : escala2(valorODefecto(request.alojamientoMensual(), BigDecimal.ZERO).multiply(meses)));
        montos.put("alimentacion", esCoil ? cero() : escala2(valorODefecto(request.alimentacionMensual(), BigDecimal.ZERO).multiply(meses)));
        montos.put("transporteLocal", esCoil ? cero() : escala2(valorODefecto(request.transporteLocalMensual(), BigDecimal.ZERO).multiply(meses)));
        montos.put("seguroInternacional", esCoil ? cero() : escala2(valorODefecto(request.seguroInternacional(), BigDecimal.ZERO)));
        montos.put("visa", esCoil ? cero() : escala2(valorODefecto(request.visa(), BigDecimal.ZERO)));
        montos.put("otrosGastos", esCoil ? cero() : escala2(valorODefecto(request.otrosGastos(), BigDecimal.ZERO)));

        Map<String, BigDecimal> porcentajes = new LinkedHashMap<>();
        BigDecimal total = resumen.costoTotalViaje();
        for (Map.Entry<String, BigDecimal> entry : montos.entrySet()) {
            BigDecimal pct = (total.compareTo(BigDecimal.ZERO) > 0)
                    ? entry.getValue().multiply(CIEN).divide(total, 2, RoundingMode.HALF_UP)
                    : cero();
            porcentajes.put(entry.getKey(), pct);
        }

        return new DesglosePresupuestoDTO(resumen, montos, porcentajes);
    }

    @Transactional
    public EstimacionPresupuesto guardarEstimacion(String emailUsuario, CalculoPresupuestoRequestDTO request) {
        CalculoPresupuestoResponseDTO resultado = calcularPresupuesto(request);
        Usuario usuario = emailUsuario != null
                ? usuarioRepository.findByEmailIgnoreCase(emailUsuario).orElse(null)
                : null;
        DestinoPrograma destino = request.destinoProgramaId() != null
                ? destinoProgramaRepository.findById(request.destinoProgramaId()).orElse(null)
                : null;

        EstimacionPresupuesto est = new EstimacionPresupuesto();
        est.setUsuario(usuario);
        est.setDestinoPrograma(destino);
        est.setPais(resultado.pais());
        est.setCiudad(resultado.ciudad());
        est.setModalidad(request.modalidad());
        est.setMeses(request.meses());
        est.setPasajes(valorODefecto(request.pasajes(), BigDecimal.ZERO));
        est.setAlojamientoMensual(valorODefecto(request.alojamientoMensual(), BigDecimal.ZERO));
        est.setAlimentacionMensual(valorODefecto(request.alimentacionMensual(), BigDecimal.ZERO));
        est.setTransporteLocalMensual(valorODefecto(request.transporteLocalMensual(), BigDecimal.ZERO));
        est.setSeguroInternacional(valorODefecto(request.seguroInternacional(), BigDecimal.ZERO));
        est.setVisa(valorODefecto(request.visa(), BigDecimal.ZERO));
        est.setOtrosGastos(valorODefecto(request.otrosGastos(), BigDecimal.ZERO));
        est.setPensionUaiMensual(valorODefecto(request.pensionUaiMensual(), new BigDecimal("200.00")));
        est.setPensionDestinoMensual(valorODefecto(request.pensionDestinoMensual(), new BigDecimal("1500.00")));
        est.setCostoTotalViaje(resultado.costoTotalViaje());
        est.setAhorroAcademicoConvenio(resultado.ahorroAcademicoConvenio());
        est.setFechaCalculo(LocalDateTime.now());
        return estimacionRepository.save(est);
    }

    @Transactional(readOnly = true)
    public List<EstimacionPresupuesto> listarEstimacionesUsuario(String emailUsuario) {
        return usuarioRepository.findByEmailIgnoreCase(emailUsuario)
                .map(u -> estimacionRepository.findByUsuarioIdOrderByFechaCalculoDesc(u.getId()))
                .orElse(List.of());
    }

    /**
     * Complejidad O(k log k) donde k es la cantidad de destinos comparados (2 o mas):
     * calcula costo de viaje y ahorro academico en O(1) por destino y ordena mediante Comparator
     * multicriterio (menor costo total de viaje -> mayor ahorro academico por convenio).
     */
    @Transactional(readOnly = true)
    public List<ComparacionDestinoDTO> compararDestinos(List<Long> destinoIds) {
        List<DestinoPrograma> destinos = (destinoIds == null || destinoIds.isEmpty())
                ? destinoProgramaRepository.findByActivoTrue()
                : destinoProgramaRepository.findAllById(destinoIds);

        return destinos.stream()
                .map(this::mapearComparacion)
                .sorted(Comparator.comparing(ComparacionDestinoDTO::costoTotalViajeEstimado)
                        .thenComparing(Comparator.comparing(ComparacionDestinoDTO::ahorroAcademicoEstimado).reversed()))
                .toList();
    }

    private ComparacionDestinoDTO mapearComparacion(DestinoPrograma d) {
        CalculoPresupuestoRequestDTO req = new CalculoPresupuestoRequestDTO(
                d.getId(), d.getPais(), d.getCiudad(), d.getModalidad(), d.getDuracionMeses(),
                d.getCostoPasajesRef(), d.getCostoAlojamientoMensualRef(),
                d.getCostoAlimentacionMensualRef(), d.getCostoTransporteMensualRef(),
                d.getCostoSeguroRef(), d.getCostoVisaRef(), d.getCostoOtrosRef(),
                d.getPensionUaiMensual(), d.getPensionDestinoMensual()
        );
        CalculoPresupuestoResponseDTO calc = calcularPresupuesto(req);
        return new ComparacionDestinoDTO(
                d.getId(),
                d.getConvenio().getUniversidadSocia(),
                d.getPais(),
                d.getCiudad(),
                d.getModalidad(),
                d.getDuracionMeses(),
                calc.costoTotalViaje(),
                calc.ahorroAcademicoConvenio(),
                d.getNivelInglesMinimo(),
                d.getTipoAlojamiento()
        );
    }

    private BigDecimal valorODefecto(BigDecimal valor, BigDecimal defecto) {
        return valor != null ? valor : defecto;
    }

    private BigDecimal escala2(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal cero() {
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }
}
