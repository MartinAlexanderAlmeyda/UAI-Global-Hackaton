package com.uai.global.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_estudiante", unique = true, length = 30)
    private String codigoEstudiante;

    @Column(nullable = false, length = 100)
    private String nombres;

    @Column(nullable = false, length = 100)
    private String apellidos;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @JsonIgnore
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Rol rol = Rol.ESTUDIANTE;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Sede sede = Sede.CHINCHA;

    @Column(length = 150)
    private String facultad;

    @Column(length = 150)
    private String carrera;

    @Column(name = "ciclo_actual")
    private Integer cicloActual;

    @Column(name = "promedio_ponderado", precision = 5, scale = 2)
    private BigDecimal promedioPonderado;

    @Column(name = "creditos_aprobados")
    private Integer creditosAprobados;

    @Enumerated(EnumType.STRING)
    @Column(name = "nivel_ingles", nullable = false, length = 20)
    private NivelIngles nivelIngles = NivelIngles.NINGUNO;

    @Column(length = 30)
    private String telefono;

    @Column(nullable = false)
    private Boolean activo = Boolean.TRUE;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDateTime fechaRegistro = LocalDateTime.now();

    public Usuario() {
    }

    public String getNombreCompleto() {
        return (nombres != null ? nombres : "") + " " + (apellidos != null ? apellidos : "");
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCodigoEstudiante() { return codigoEstudiante; }
    public void setCodigoEstudiante(String codigoEstudiante) { this.codigoEstudiante = codigoEstudiante; }

    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }

    public Sede getSede() { return sede; }
    public void setSede(Sede sede) { this.sede = sede; }

    public String getFacultad() { return facultad; }
    public void setFacultad(String facultad) { this.facultad = facultad; }

    public String getCarrera() { return carrera; }
    public void setCarrera(String carrera) { this.carrera = carrera; }

    public Integer getCicloActual() { return cicloActual; }
    public void setCicloActual(Integer cicloActual) { this.cicloActual = cicloActual; }

    public BigDecimal getPromedioPonderado() { return promedioPonderado; }
    public void setPromedioPonderado(BigDecimal promedioPonderado) { this.promedioPonderado = promedioPonderado; }

    public Integer getCreditosAprobados() { return creditosAprobados; }
    public void setCreditosAprobados(Integer creditosAprobados) { this.creditosAprobados = creditosAprobados; }

    public NivelIngles getNivelIngles() { return nivelIngles; }
    public void setNivelIngles(NivelIngles nivelIngles) { this.nivelIngles = nivelIngles; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}
