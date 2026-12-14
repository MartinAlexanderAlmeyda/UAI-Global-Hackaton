package com.uai.global.repository;

import com.uai.global.model.ParametroSistema;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParametroSistemaRepository extends JpaRepository<ParametroSistema, Long> {

    Optional<ParametroSistema> findByClave(String clave);

    List<ParametroSistema> findByCategoria(String categoria);
}
