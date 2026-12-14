package com.uai.global.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "postulaciones")
public class Postulacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_postulacion", nullable = false, unique = true, length = 40)
    private String codigoPostulacion;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "estudiante_id", nullable = false)
    private Usuario estudiante;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "convocatoria_id", nullable = false)
    private Convocatoria convocatoria;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoPostulacion estado = EstadoPostulacion.BORRADOR;

    @Column(name = "promedio_al_postular", nullable = false, precision = 5, scale = 2)
    private BigDecimal promedioAlPostular;

    @Column(name = "ciclo_al_postular", nullable = false)
    private Integer cicloAlPostular;

    @Column(name = "porcentaje_homologacion_estimado", nullable = false, precision = 5, scale = 2)
    private BigDecimal porcentajeHomologacionEstimado;

    @Column(name = "carta_motivacion", length = 3000)
    private String cartaMotivacion;

    @Column(name = "observaciones_coordinador", length = 2000)
    private String observacionesCoordinador;

    @Column(name = "respuesta_subsanacion", length = 2000)
    private String respuestaSubsanacion;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "evaluador_id")
    private Usuario evaluador;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    @Column(name = "fecha_envio")
    private LocalDateTime fechaEnvio;

    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion = LocalDateTime.now();

    public Postulacion() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCodigoPostulacion() { return codigoPostulacion; }
    public void setCodigoPostulacion(String codigoPostulacion) { this.codigoPostulacion = codigoPostulacion; }

    public Usuario getEstudiante() { return estudiante; }
    public void setEstudiante(Usuario estudiante) { this.estudiante = estudiante; }

    public Convocatoria getConvocatoria() { return convocatoria; }
    public void setConvocatoria(Convocatoria convocatoria) { this.convocatoria = convocatoria; }

    public EstadoPostulacion getEstado() { return estado; }
    public void setEstado(EstadoPostulacion estado) { this.estado = estado; }

    public BigDecimal getPromedioAlPostular() { return promedioAlPostular; }
    public void setPromedioAlPostular(BigDecimal promedioAlPostular) { this.promedioAlPostular = promedioAlPostular; }

    public Integer getCicloAlPostular() { return cicloAlPostular; }
    public void setCicloAlPostular(Integer cicloAlPostular) { this.cicloAlPostular = cicloAlPostular; }

    public BigDecimal getPorcentajeHomologacionEstimado() { return porcentajeHomologacionEstimado; }
    public void setPorcentajeHomologacionEstimado(BigDecimal porcentajeHomologacionEstimado) { this.porcentajeHomologacionEstimado = porcentajeHomologacionEstimado; }

    public String getCartaMotivacion() { return cartaMotivacion; }
    public void setCartaMotivacion(String cartaMotivacion) { this.cartaMotivacion = cartaMotivacion; }

    public String getObservacionesCoordinador() { return observacionesCoordinador; }
    public void setObservacionesCoordinador(String observacionesCoordinador) { this.observacionesCoordinador = observacionesCoordinador; }

    public String getRespuestaSubsanacion() { return respuestaSubsanacion; }
    public void setRespuestaSubsanacion(String respuestaSubsanacion) { this.respuestaSubsanacion = respuestaSubsanacion; }

    public Usuario getEvaluador() { return evaluador; }
    public void setEvaluador(Usuario evaluador) { this.evaluador = evaluador; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDateTime getFechaEnvio() { return fechaEnvio; }
    public void setFechaEnvio(LocalDateTime fechaEnvio) { this.fechaEnvio = fechaEnvio; }

    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }
}
