package com.uai.global.service;

import com.uai.global.dto.CalculoPresupuestoRequestDTO;
import com.uai.global.dto.CalculoPresupuestoResponseDTO;
import com.uai.global.dto.ComparacionDestinoDTO;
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
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * M06 - Calculadora integral de movilidad y comparador financiero entre destinos.
 */
@Service
public class CalculadoraService {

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
     * Complejidad O(1): aplica formulas financieras del convenio UAI y regla de costo 0 para modalidad COIL.
     */
    public CalculoPresupuestoResponseDTO calcularPresupuesto(CalculoPresupuestoRequestDTO request) {
        validator.validarDatosCalculadora(request);

        BigDecimal meses = BigDecimal.valueOf(request.meses());
        BigDecimal pensionUai = zeroIfNull(request.pensionUaiMensual(), new BigDecimal("200.00"));
        BigDecimal pensionDestino = zeroIfNull(request.pensionDestinoMensual(), new BigDecimal("1500.00"));

        BigDecimal costosFijos;
        BigDecimal costosMensualesTotal;
        BigDecimal costoTotalViaje;

        if (request.modalidad() == Modalidad.COIL) {
            costosFijos = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            costosMensualesTotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            costoTotalViaje = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        } else {
            costosFijos = zeroIfNull(request.pasajes(), BigDecimal.ZERO)
                    .add(zeroIfNull(request.visa(), BigDecimal.ZERO))
                    .add(zeroIfNull(request.seguroInternacional(), BigDecimal.ZERO))
                    .add(zeroIfNull(request.otrosGastos(), BigDecimal.ZERO))
                    .setScale(2, RoundingMode.HALF_UP);

            BigDecimal sumaMensual = zeroIfNull(request.alojamientoMensual(), BigDecimal.ZERO)
                    .add(zeroIfNull(request.alimentacionMensual(), BigDecimal.ZERO))
                    .add(zeroIfNull(request.transporteLocalMensual(), BigDecimal.ZERO));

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
        est.setPasajes(zeroIfNull(request.pasajes(), BigDecimal.ZERO));
        est.setAlojamientoMensual(zeroIfNull(request.alojamientoMensual(), BigDecimal.ZERO));
        est.setAlimentacionMensual(zeroIfNull(request.alimentacionMensual(), BigDecimal.ZERO));
        est.setTransporteLocalMensual(zeroIfNull(request.transporteLocalMensual(), BigDecimal.ZERO));
        est.setSeguroInternacional(zeroIfNull(request.seguroInternacional(), BigDecimal.ZERO));
        est.setVisa(zeroIfNull(request.visa(), BigDecimal.ZERO));
        est.setOtrosGastos(zeroIfNull(request.otrosGastos(), BigDecimal.ZERO));
        est.setPensionUaiMensual(zeroIfNull(request.pensionUaiMensual(), new BigDecimal("200.00")));
        est.setPensionDestinoMensual(zeroIfNull(request.pensionDestinoMensual(), new BigDecimal("1500.00")));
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
     * Complejidad O(k log k) donde k es la cantidad de destinos comparados:
     * calcula costo y ahorro en O(1) por destino y ordena por menor costo estimado O(k log k).
     */
    @Transactional(readOnly = true)
    public List<ComparacionDestinoDTO> compararDestinos(List<Long> destinoIds) {
        List<DestinoPrograma> destinos = (destinoIds == null || destinoIds.isEmpty())
                ? destinoProgramaRepository.findByActivoTrue()
                : destinoProgramaRepository.findAllById(destinoIds);

        return destinos.stream()
                .map(this::mapearComparacion)
                .sorted(Comparator.comparing(ComparacionDestinoDTO::costoTotalViajeEstimado))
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

    private BigDecimal zeroIfNull(BigDecimal valor, BigDecimal defecto) {
        return valor != null ? valor : defecto;
    }
}
