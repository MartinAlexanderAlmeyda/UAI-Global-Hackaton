package com.uai.global.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "destinos_programa")
public class DestinoPrograma {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "convenio_id", nullable = false)
    private Convenio convenio;

    @Column(name = "nombre_programa", nullable = false, length = 200)
    private String nombrePrograma;

    @Column(nullable = false, length = 80)
    private String pais;

    @Column(nullable = false, length = 100)
    private String ciudad;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Modalidad modalidad = Modalidad.PRESENCIAL;

    @Column(name = "duracion_meses", nullable = false)
    private Integer duracionMeses = 5;

    @Column(name = "idioma_requerido", nullable = false, length = 60)
    private String idiomaRequerido = "Espanol";

    @Enumerated(EnumType.STRING)
    @Column(name = "nivel_ingles_minimo", nullable = false, length = 20)
    private NivelIngles nivelInglesMinimo = NivelIngles.NINGUNO;

    @Column(name = "pension_uai_mensual", nullable = false, precision = 10, scale = 2)
    private BigDecimal pensionUaiMensual = new BigDecimal("200.00");

    @Column(name = "pension_destino_mensual", nullable = false, precision = 10, scale = 2)
    private BigDecimal pensionDestinoMensual = new BigDecimal("1500.00");

    @Column(name = "costo_pasajes_ref", nullable = false, precision = 10, scale = 2)
    private BigDecimal costoPasajesRef = BigDecimal.ZERO;

    @Column(name = "costo_alojamiento_mensual_ref", nullable = false, precision = 10, scale = 2)
    private BigDecimal costoAlojamientoMensualRef = BigDecimal.ZERO;

    @Column(name = "costo_alimentacion_mensual_ref", nullable = false, precision = 10, scale = 2)
    private BigDecimal costoAlimentacionMensualRef = BigDecimal.ZERO;

    @Column(name = "costo_transporte_mensual_ref", nullable = false, precision = 10, scale = 2)
    private BigDecimal costoTransporteMensualRef = BigDecimal.ZERO;

    @Column(name = "costo_seguro_ref", nullable = false, precision = 10, scale = 2)
    private BigDecimal costoSeguroRef = BigDecimal.ZERO;

    @Column(name = "costo_visa_ref", nullable = false, precision = 10, scale = 2)
    private BigDecimal costoVisaRef = BigDecimal.ZERO;

    @Column(name = "costo_otros_ref", nullable = false, precision = 10, scale = 2)
    private BigDecimal costoOtrosRef = BigDecimal.ZERO;

    @Column(name = "tipo_alojamiento", length = 120)
    private String tipoAlojamiento;

    @Column(name = "descripcion_academica", length = 2000)
    private String descripcionAcademica;

    @Column(nullable = false)
    private Boolean activo = Boolean.TRUE;

    public DestinoPrograma() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Convenio getConvenio() { return convenio; }
    public void setConvenio(Convenio convenio) { this.convenio = convenio; }

    public String getNombrePrograma() { return nombrePrograma; }
    public void setNombrePrograma(String nombrePrograma) { this.nombrePrograma = nombrePrograma; }

    public String getPais() { return pais; }
    public void setPais(String pais) { this.pais = pais; }

    public String getCiudad() { return ciudad; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }

    public Modalidad getModalidad() { return modalidad; }
    public void setModalidad(Modalidad modalidad) { this.modalidad = modalidad; }

    public Integer getDuracionMeses() { return duracionMeses; }
    public void setDuracionMeses(Integer duracionMeses) { this.duracionMeses = duracionMeses; }

    public String getIdiomaRequerido() { return idiomaRequerido; }
    public void setIdiomaRequerido(String idiomaRequerido) { this.idiomaRequerido = idiomaRequerido; }

    public NivelIngles getNivelInglesMinimo() { return nivelInglesMinimo; }
    public void setNivelInglesMinimo(NivelIngles nivelInglesMinimo) { this.nivelInglesMinimo = nivelInglesMinimo; }

    public BigDecimal getPensionUaiMensual() { return pensionUaiMensual; }
    public void setPensionUaiMensual(BigDecimal pensionUaiMensual) { this.pensionUaiMensual = pensionUaiMensual; }

    public BigDecimal getPensionDestinoMensual() { return pensionDestinoMensual; }
    public void setPensionDestinoMensual(BigDecimal pensionDestinoMensual) { this.pensionDestinoMensual = pensionDestinoMensual; }

    public BigDecimal getCostoPasajesRef() { return costoPasajesRef; }
    public void setCostoPasajesRef(BigDecimal costoPasajesRef) { this.costoPasajesRef = costoPasajesRef; }

    public BigDecimal getCostoAlojamientoMensualRef() { return costoAlojamientoMensualRef; }
    public void setCostoAlojamientoMensualRef(BigDecimal costoAlojamientoMensualRef) { this.costoAlojamientoMensualRef = costoAlojamientoMensualRef; }

    public BigDecimal getCostoAlimentacionMensualRef() { return costoAlimentacionMensualRef; }
    public void setCostoAlimentacionMensualRef(BigDecimal costoAlimentacionMensualRef) { this.costoAlimentacionMensualRef = costoAlimentacionMensualRef; }

    public BigDecimal getCostoTransporteMensualRef() { return costoTransporteMensualRef; }
    public void setCostoTransporteMensualRef(BigDecimal costoTransporteMensualRef) { this.costoTransporteMensualRef = costoTransporteMensualRef; }

    public BigDecimal getCostoSeguroRef() { return costoSeguroRef; }
    public void setCostoSeguroRef(BigDecimal costoSeguroRef) { this.costoSeguroRef = costoSeguroRef; }

    public BigDecimal getCostoVisaRef() { return costoVisaRef; }
    public void setCostoVisaRef(BigDecimal costoVisaRef) { this.costoVisaRef = costoVisaRef; }

    public BigDecimal getCostoOtrosRef() { return costoOtrosRef; }
    public void setCostoOtrosRef(BigDecimal costoOtrosRef) { this.costoOtrosRef = costoOtrosRef; }

    public String getTipoAlojamiento() { return tipoAlojamiento; }
    public void setTipoAlojamiento(String tipoAlojamiento) { this.tipoAlojamiento = tipoAlojamiento; }

    public String getDescripcionAcademica() { return descripcionAcademica; }
    public void setDescripcionAcademica(String descripcionAcademica) { this.descripcionAcademica = descripcionAcademica; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
}
