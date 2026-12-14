package com.uai.global.repository;

import com.uai.global.model.Rol;
import com.uai.global.model.Sede;
import com.uai.global.model.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    List<Usuario> findByRol(Rol rol);

    List<Usuario> findBySede(Sede sede);
}
