package com.uai.global.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "solicitudes_homologacion")
public class SolicitudHomologacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_solicitud", nullable = false, unique = true, length = 40)
    private String codigoSolicitud;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "estudiante_id", nullable = false)
    private Usuario estudiante;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "convenio_id", nullable = false)
    private Convenio convenio;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "postulacion_id")
    private Postulacion postulacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Modalidad modalidad = Modalidad.PRESENCIAL;

    @Column(name = "carrera_uai", nullable = false, length = 150)
    private String carreraUai;

    @Column(name = "programa_destino", nullable = false, length = 200)
    private String programaDestino;

    @Column(name = "total_cursos_uai", nullable = false)
    private Integer totalCursosUai;

    @Column(name = "cursos_equivalentes", nullable = false)
    private Integer cursosEquivalentes;

    @Column(name = "porcentaje_homologacion", nullable = false, precision = 5, scale = 2)
    private BigDecimal porcentajeHomologacion;

    @Column(name = "cumple_minimo_70", nullable = false)
    private Boolean cumpleMinimo70;

    @Column(name = "detalle_equivalencias_json", length = 4000)
    private String detalleEquivalenciasJson;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoPostulacion estado = EstadoPostulacion.ENVIADA;

    @Column(name = "observacion_academica", length = 1500)
    private String observacionAcademica;

    @Column(name = "fecha_solicitud", nullable = false)
    private LocalDateTime fechaSolicitud = LocalDateTime.now();

    @Column(name = "fecha_evaluacion")
    private LocalDateTime fechaEvaluacion;

    public SolicitudHomologacion() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCodigoSolicitud() { return codigoSolicitud; }
    public void setCodigoSolicitud(String codigoSolicitud) { this.codigoSolicitud = codigoSolicitud; }

    public Usuario getEstudiante() { return estudiante; }
    public void setEstudiante(Usuario estudiante) { this.estudiante = estudiante; }

    public Convenio getConvenio() { return convenio; }
    public void setConvenio(Convenio convenio) { this.convenio = convenio; }

    public Postulacion getPostulacion() { return postulacion; }
    public void setPostulacion(Postulacion postulacion) { this.postulacion = postulacion; }

    public Modalidad getModalidad() { return modalidad; }
    public void setModalidad(Modalidad modalidad) { this.modalidad = modalidad; }

    public String getCarreraUai() { return carreraUai; }
    public void setCarreraUai(String carreraUai) { this.carreraUai = carreraUai; }

    public String getProgramaDestino() { return programaDestino; }
    public void setProgramaDestino(String programaDestino) { this.programaDestino = programaDestino; }

    public Integer getTotalCursosUai() { return totalCursosUai; }
    public void setTotalCursosUai(Integer totalCursosUai) { this.totalCursosUai = totalCursosUai; }

    public Integer getCursosEquivalentes() { return cursosEquivalentes; }
    public void setCursosEquivalentes(Integer cursosEquivalentes) { this.cursosEquivalentes = cursosEquivalentes; }

    public BigDecimal getPorcentajeHomologacion() { return porcentajeHomologacion; }
    public void setPorcentajeHomologacion(BigDecimal porcentajeHomologacion) { this.porcentajeHomologacion = porcentajeHomologacion; }

    public Boolean getCumpleMinimo70() { return cumpleMinimo70; }
    public void setCumpleMinimo70(Boolean cumpleMinimo70) { this.cumpleMinimo70 = cumpleMinimo70; }

    public String getDetalleEquivalenciasJson() { return detalleEquivalenciasJson; }
    public void setDetalleEquivalenciasJson(String detalleEquivalenciasJson) { this.detalleEquivalenciasJson = detalleEquivalenciasJson; }

    public EstadoPostulacion getEstado() { return estado; }
    public void setEstado(EstadoPostulacion estado) { this.estado = estado; }

    public String getObservacionAcademica() { return observacionAcademica; }
    public void setObservacionAcademica(String observacionAcademica) { this.observacionAcademica = observacionAcademica; }

    public LocalDateTime getFechaSolicitud() { return fechaSolicitud; }
    public void setFechaSolicitud(LocalDateTime fechaSolicitud) { this.fechaSolicitud = fechaSolicitud; }

    public LocalDateTime getFechaEvaluacion() { return fechaEvaluacion; }
    public void setFechaEvaluacion(LocalDateTime fechaEvaluacion) { this.fechaEvaluacion = fechaEvaluacion; }
}
