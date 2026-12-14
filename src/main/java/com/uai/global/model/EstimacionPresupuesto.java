package com.uai.global.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "estimaciones_presupuesto")
public class EstimacionPresupuesto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "destino_programa_id")
    private DestinoPrograma destinoPrograma;

    @Column(nullable = false, length = 80)
    private String pais;

    @Column(nullable = false, length = 100)
    private String ciudad;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Modalidad modalidad = Modalidad.PRESENCIAL;

    @Column(nullable = false)
    private Integer meses;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal pasajes;

    @Column(name = "alojamiento_mensual", nullable = false, precision = 10, scale = 2)
    private BigDecimal alojamientoMensual;

    @Column(name = "alimentacion_mensual", nullable = false, precision = 10, scale = 2)
    private BigDecimal alimentacionMensual;

    @Column(name = "transporte_local_mensual", nullable = false, precision = 10, scale = 2)
    private BigDecimal transporteLocalMensual;

    @Column(name = "seguro_internacional", nullable = false, precision = 10, scale = 2)
    private BigDecimal seguroInternacional;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal visa;

    @Column(name = "otros_gastos", nullable = false, precision = 10, scale = 2)
    private BigDecimal otrosGastos;

    @Column(name = "pension_uai_mensual", nullable = false, precision = 10, scale = 2)
    private BigDecimal pensionUaiMensual;

    @Column(name = "pension_destino_mensual", nullable = false, precision = 10, scale = 2)
    private BigDecimal pensionDestinoMensual;

    @Column(name = "costo_total_viaje", nullable = false, precision = 12, scale = 2)
    private BigDecimal costoTotalViaje;

    @Column(name = "ahorro_academico_convenio", nullable = false, precision = 12, scale = 2)
    private BigDecimal ahorroAcademicoConvenio;

    @Column(name = "fecha_calculo", nullable = false)
    private LocalDateTime fechaCalculo = LocalDateTime.now();

    public EstimacionPresupuesto() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public DestinoPrograma getDestinoPrograma() { return destinoPrograma; }
    public void setDestinoPrograma(DestinoPrograma destinoPrograma) { this.destinoPrograma = destinoPrograma; }

    public String getPais() { return pais; }
    public void setPais(String pais) { this.pais = pais; }

    public String getCiudad() { return ciudad; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }

    public Modalidad getModalidad() { return modalidad; }
    public void setModalidad(Modalidad modalidad) { this.modalidad = modalidad; }

    public Integer getMeses() { return meses; }
    public void setMeses(Integer meses) { this.meses = meses; }

    public BigDecimal getPasajes() { return pasajes; }
    public void setPasajes(BigDecimal pasajes) { this.pasajes = pasajes; }

    public BigDecimal getAlojamientoMensual() { return alojamientoMensual; }
    public void setAlojamientoMensual(BigDecimal alojamientoMensual) { this.alojamientoMensual = alojamientoMensual; }

    public BigDecimal getAlimentacionMensual() { return alimentacionMensual; }
    public void setAlimentacionMensual(BigDecimal alimentacionMensual) { this.alimentacionMensual = alimentacionMensual; }

    public BigDecimal getTransporteLocalMensual() { return transporteLocalMensual; }
    public void setTransporteLocalMensual(BigDecimal transporteLocalMensual) { this.transporteLocalMensual = transporteLocalMensual; }

    public BigDecimal getSeguroInternacional() { return seguroInternacional; }
    public void setSeguroInternacional(BigDecimal seguroInternacional) { this.seguroInternacional = seguroInternacional; }

    public BigDecimal getVisa() { return visa; }
    public void setVisa(BigDecimal visa) { this.visa = visa; }

    public BigDecimal getOtrosGastos() { return otrosGastos; }
    public void setOtrosGastos(BigDecimal otrosGastos) { this.otrosGastos = otrosGastos; }

    public BigDecimal getPensionUaiMensual() { return pensionUaiMensual; }
    public void setPensionUaiMensual(BigDecimal pensionUaiMensual) { this.pensionUaiMensual = pensionUaiMensual; }

    public BigDecimal getPensionDestinoMensual() { return pensionDestinoMensual; }
    public void setPensionDestinoMensual(BigDecimal pensionDestinoMensual) { this.pensionDestinoMensual = pensionDestinoMensual; }

    public BigDecimal getCostoTotalViaje() { return costoTotalViaje; }
    public void setCostoTotalViaje(BigDecimal costoTotalViaje) { this.costoTotalViaje = costoTotalViaje; }

    public BigDecimal getAhorroAcademicoConvenio() { return ahorroAcademicoConvenio; }
    public void setAhorroAcademicoConvenio(BigDecimal ahorroAcademicoConvenio) { this.ahorroAcademicoConvenio = ahorroAcademicoConvenio; }

    public LocalDateTime getFechaCalculo() { return fechaCalculo; }
    public void setFechaCalculo(LocalDateTime fechaCalculo) { this.fechaCalculo = fechaCalculo; }
}
