package com.uai.global.service;

import com.uai.global.dto.RegistroUsuarioDTO;
import com.uai.global.model.NivelIngles;
import com.uai.global.model.Rol;
import com.uai.global.model.Usuario;
import com.uai.global.repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * M02 / M12 - Gestion de usuarios, registro seguro con BCrypt, perfil academico y roles RBAC.
 */
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditoriaService auditoriaService;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          PasswordEncoder passwordEncoder,
                          AuditoriaService auditoriaService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditoriaService = auditoriaService;
    }

    /**
     * Complejidad O(1): verifica unicidad por indice de correo, encripta clave con BCrypt y audita el alta.
     */
    @Transactional
    public Usuario registrarEstudiante(RegistroUsuarioDTO dto) {
        if (usuarioRepository.existsByEmailIgnoreCase(dto.email())) {
            throw new IllegalArgumentException("Ya existe una cuenta registrada con ese correo.");
        }
        Usuario usuario = new Usuario();
        usuario.setCodigoEstudiante(dto.codigoEstudiante());
        usuario.setNombres(dto.nombres());
        usuario.setApellidos(dto.apellidos());
        usuario.setEmail(dto.email().trim().toLowerCase());
        usuario.setPasswordHash(passwordEncoder.encode(dto.password()));
        usuario.setRol(Rol.ESTUDIANTE);
        usuario.setSede(dto.sede());
        usuario.setFacultad(dto.facultad());
        usuario.setCarrera(dto.carrera());
        usuario.setCicloActual(dto.cicloActual());
        usuario.setPromedioPonderado(dto.promedioPonderado());
        usuario.setCreditosAprobados(dto.creditosAprobados());
        usuario.setNivelIngles(dto.nivelIngles() != null ? dto.nivelIngles() : NivelIngles.NINGUNO);
        usuario.setTelefono(dto.telefono());
        usuario.setActivo(Boolean.TRUE);
        usuario.setFechaRegistro(LocalDateTime.now());

        Usuario guardado = usuarioRepository.save(usuario);
        auditoriaService.registrarEvento(guardado.getEmail(), guardado.getRol().name(),
                "REGISTRO_ESTUDIANTE", "USUARIO", String.valueOf(guardado.getId()),
                "Registro de estudiante sede " + guardado.getSede(), "127.0.0.1");
        return guardado;
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> buscarPorEmail(String email) {
        return usuarioRepository.findByEmailIgnoreCase(email);
    }

    @Transactional(readOnly = true)
    public Usuario obtenerPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + id));
    }

    /**
     * Complejidad O(1): actualiza selectivamente los datos academicos del perfil autenticado.
     */
    @Transactional
    public Usuario actualizarPerfil(String email, Usuario datosActualizados) {
        Usuario existente = usuarioRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + email));
        if (datosActualizados.getNombres() != null) existente.setNombres(datosActualizados.getNombres());
        if (datosActualizados.getApellidos() != null) existente.setApellidos(datosActualizados.getApellidos());
        if (datosActualizados.getSede() != null) existente.setSede(datosActualizados.getSede());
        if (datosActualizados.getFacultad() != null) existente.setFacultad(datosActualizados.getFacultad());
        if (datosActualizados.getCarrera() != null) existente.setCarrera(datosActualizados.getCarrera());
        if (datosActualizados.getCicloActual() != null) existente.setCicloActual(datosActualizados.getCicloActual());
        if (datosActualizados.getPromedioPonderado() != null) existente.setPromedioPonderado(datosActualizados.getPromedioPonderado());
        if (datosActualizados.getCreditosAprobados() != null) existente.setCreditosAprobados(datosActualizados.getCreditosAprobados());
        if (datosActualizados.getNivelIngles() != null) existente.setNivelIngles(datosActualizados.getNivelIngles());
        if (datosActualizados.getTelefono() != null) existente.setTelefono(datosActualizados.getTelefono());

        Usuario guardado = usuarioRepository.save(existente);
        auditoriaService.registrarEvento(guardado.getEmail(), guardado.getRol().name(),
                "ACTUALIZAR_PERFIL", "USUARIO", String.valueOf(guardado.getId()),
                "Perfil academico actualizado (ciclo=" + guardado.getCicloActual() + ", sede=" + guardado.getSede() + ")",
                "127.0.0.1");
        return guardado;
    }

    @Transactional
    public Usuario cambiarRol(Long usuarioId, Rol nuevoRol, String actorEmail) {
        Usuario usuario = obtenerPorId(usuarioId);
        Rol anterior = usuario.getRol();
        usuario.setRol(nuevoRol);
        Usuario guardado = usuarioRepository.save(usuario);
        auditoriaService.registrarEvento(actorEmail, "ADMIN", "CAMBIAR_ROL", "USUARIO",
                String.valueOf(usuarioId), "Rol cambiado de " + anterior + " a " + nuevoRol, "127.0.0.1");
        return guardado;
    }

    @Transactional(readOnly = true)
    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }
}
