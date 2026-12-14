package com.uai.global.repository;

import com.uai.global.model.EstimacionPresupuesto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EstimacionPresupuestoRepository extends JpaRepository<EstimacionPresupuesto, Long> {

    List<EstimacionPresupuesto> findByUsuarioIdOrderByFechaCalculoDesc(Long usuarioId);
}
