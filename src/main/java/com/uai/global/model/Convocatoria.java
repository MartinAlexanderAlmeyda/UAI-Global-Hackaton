package com.uai.global.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "convocatorias")
public class Convocatoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String codigo;

    @Column(nullable = false, length = 220)
    private String titulo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "convenio_id", nullable = false)
    private Convenio convenio;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "destino_programa_id")
    private DestinoPrograma destinoPrograma;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Modalidad modalidad = Modalidad.PRESENCIAL;

    @Enumerated(EnumType.STRING)
    @Column(name = "periodo_semestral", nullable = false, length = 20)
    private PeriodoSemestral periodoSemestral = PeriodoSemestral.MARZO;

    @Column(nullable = false)
    private Integer anio = 2026;

    @Column(name = "carreras_elegibles", nullable = false, length = 500)
    private String carrerasElegibles = "TODAS";

    @Column(name = "ciclo_minimo", nullable = false)
    private Integer cicloMinimo = 6;

    @Column(name = "promedio_minimo", nullable = false, precision = 5, scale = 2)
    private BigDecimal promedioMinimo = new BigDecimal("13.00");

    @Column(name = "creditos_minimos", nullable = false)
    private Integer creditosMinimos = 100;

    @Enumerated(EnumType.STRING)
    @Column(name = "nivel_ingles_minimo", nullable = false, length = 20)
    private NivelIngles nivelInglesMinimo = NivelIngles.NINGUNO;

    @Column(name = "porcentaje_homologacion_minimo", nullable = false, precision = 5, scale = 2)
    private BigDecimal porcentajeHomologacionMinimo = new BigDecimal("70.00");

    @Column(name = "vacantes_totales", nullable = false)
    private Integer vacantesTotales = 5;

    @Column(name = "vacantes_disponibles", nullable = false)
    private Integer vacantesDisponibles = 5;

    @Column(name = "fecha_apertura", nullable = false)
    private LocalDate fechaApertura;

    @Column(name = "fecha_cierre", nullable = false)
    private LocalDate fechaCierre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoConvocatoria estado = EstadoConvocatoria.ABIERTA;

    @Column(name = "requisitos_texto", length = 2000)
    private String requisitosTexto;

    @Column(name = "documentos_requeridos", length = 1500)
    private String documentosRequeridos;

    @Column(nullable = false)
    private Boolean destacada = Boolean.FALSE;

    @Column(name = "creado_en", nullable = false)
    private LocalDateTime creadoEn = LocalDateTime.now();

    public Convocatoria() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public Convenio getConvenio() { return convenio; }
    public void setConvenio(Convenio convenio) { this.convenio = convenio; }

    public DestinoPrograma getDestinoPrograma() { return destinoPrograma; }
    public void setDestinoPrograma(DestinoPrograma destinoPrograma) { this.destinoPrograma = destinoPrograma; }

    public Modalidad getModalidad() { return modalidad; }
    public void setModalidad(Modalidad modalidad) { this.modalidad = modalidad; }

    public PeriodoSemestral getPeriodoSemestral() { return periodoSemestral; }
    public void setPeriodoSemestral(PeriodoSemestral periodoSemestral) { this.periodoSemestral = periodoSemestral; }

    public Integer getAnio() { return anio; }
    public void setAnio(Integer anio) { this.anio = anio; }

    public String getCarrerasElegibles() { return carrerasElegibles; }
    public void setCarrerasElegibles(String carrerasElegibles) { this.carrerasElegibles = carrerasElegibles; }

    public Integer getCicloMinimo() { return cicloMinimo; }
    public void setCicloMinimo(Integer cicloMinimo) { this.cicloMinimo = cicloMinimo; }

    public BigDecimal getPromedioMinimo() { return promedioMinimo; }
    public void setPromedioMinimo(BigDecimal promedioMinimo) { this.promedioMinimo = promedioMinimo; }

    public Integer getCreditosMinimos() { return creditosMinimos; }
    public void setCreditosMinimos(Integer creditosMinimos) { this.creditosMinimos = creditosMinimos; }

    public NivelIngles getNivelInglesMinimo() { return nivelInglesMinimo; }
    public void setNivelInglesMinimo(NivelIngles nivelInglesMinimo) { this.nivelInglesMinimo = nivelInglesMinimo; }

    public BigDecimal getPorcentajeHomologacionMinimo() { return porcentajeHomologacionMinimo; }
    public void setPorcentajeHomologacionMinimo(BigDecimal porcentajeHomologacionMinimo) { this.porcentajeHomologacionMinimo = porcentajeHomologacionMinimo; }

    public Integer getVacantesTotales() { return vacantesTotales; }
    public void setVacantesTotales(Integer vacantesTotales) { this.vacantesTotales = vacantesTotales; }

    public Integer getVacantesDisponibles() { return vacantesDisponibles; }
    public void setVacantesDisponibles(Integer vacantesDisponibles) { this.vacantesDisponibles = vacantesDisponibles; }

    public LocalDate getFechaApertura() { return fechaApertura; }
    public void setFechaApertura(LocalDate fechaApertura) { this.fechaApertura = fechaApertura; }

    public LocalDate getFechaCierre() { return fechaCierre; }
    public void setFechaCierre(LocalDate fechaCierre) { this.fechaCierre = fechaCierre; }

    public EstadoConvocatoria getEstado() { return estado; }
    public void setEstado(EstadoConvocatoria estado) { this.estado = estado; }

    public String getRequisitosTexto() { return requisitosTexto; }
    public void setRequisitosTexto(String requisitosTexto) { this.requisitosTexto = requisitosTexto; }

    public String getDocumentosRequeridos() { return documentosRequeridos; }
    public void setDocumentosRequeridos(String documentosRequeridos) { this.documentosRequeridos = documentosRequeridos; }

    public Boolean getDestacada() { return destacada; }
    public void setDestacada(Boolean destacada) { this.destacada = destacada; }

    public LocalDateTime getCreadoEn() { return creadoEn; }
    public void setCreadoEn(LocalDateTime creadoEn) { this.creadoEn = creadoEn; }
}
