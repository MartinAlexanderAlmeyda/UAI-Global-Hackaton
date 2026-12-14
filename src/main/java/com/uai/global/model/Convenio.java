package com.uai.global.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "convenios")
public class Convenio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String codigo;

    @Column(name = "universidad_socia", nullable = false, length = 200)
    private String universidadSocia;

    @Column(nullable = false, length = 80)
    private String pais;

    @Column(nullable = false, length = 100)
    private String ciudad;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AlcanceConvenio alcance = AlcanceConvenio.INTERNACIONAL;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoConvenio estado = EstadoConvenio.ACTIVO;

    @Column(name = "carreras_aplicables", nullable = false, length = 500)
    private String carrerasAplicables = "TODAS";

    @Column(name = "modalidades_permitidas", nullable = false, length = 200)
    private String modalidadesPermitidas = "PRESENCIAL,COIL";

    @Column(name = "permite_doble_titulacion", nullable = false)
    private Boolean permiteDobleTitulacion = Boolean.FALSE;

    @Column(name = "permite_coil", nullable = false)
    private Boolean permiteCoil = Boolean.TRUE;

    @Column(name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column(name = "fecha_fin", nullable = false)
    private LocalDate fechaFin;

    @Column(length = 1500)
    private String beneficios;

    @Column(length = 2000)
    private String descripcion;

    @Column(name = "sitio_web", length = 255)
    private String sitioWeb;

    @Column(name = "contacto_institucional", length = 150)
    private String contactoInstitucional;

    @Column(name = "creado_en", nullable = false)
    private LocalDateTime creadoEn = LocalDateTime.now();

    public Convenio() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getUniversidadSocia() { return universidadSocia; }
    public void setUniversidadSocia(String universidadSocia) { this.universidadSocia = universidadSocia; }

    public String getPais() { return pais; }
    public void setPais(String pais) { this.pais = pais; }

    public String getCiudad() { return ciudad; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }

    public AlcanceConvenio getAlcance() { return alcance; }
    public void setAlcance(AlcanceConvenio alcance) { this.alcance = alcance; }

    public EstadoConvenio getEstado() { return estado; }
    public void setEstado(EstadoConvenio estado) { this.estado = estado; }

    public String getCarrerasAplicables() { return carrerasAplicables; }
    public void setCarrerasAplicables(String carrerasAplicables) { this.carrerasAplicables = carrerasAplicables; }

    public String getModalidadesPermitidas() { return modalidadesPermitidas; }
    public void setModalidadesPermitidas(String modalidadesPermitidas) { this.modalidadesPermitidas = modalidadesPermitidas; }

    public Boolean getPermiteDobleTitulacion() { return permiteDobleTitulacion; }
    public void setPermiteDobleTitulacion(Boolean permiteDobleTitulacion) { this.permiteDobleTitulacion = permiteDobleTitulacion; }

    public Boolean getPermiteCoil() { return permiteCoil; }
    public void setPermiteCoil(Boolean permiteCoil) { this.permiteCoil = permiteCoil; }

    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }

    public String getBeneficios() { return beneficios; }
    public void setBeneficios(String beneficios) { this.beneficios = beneficios; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getSitioWeb() { return sitioWeb; }
    public void setSitioWeb(String sitioWeb) { this.sitioWeb = sitioWeb; }

    public String getContactoInstitucional() { return contactoInstitucional; }
    public void setContactoInstitucional(String contactoInstitucional) { this.contactoInstitucional = contactoInstitucional; }

    public LocalDateTime getCreadoEn() { return creadoEn; }
    public void setCreadoEn(LocalDateTime creadoEn) { this.creadoEn = creadoEn; }
}
