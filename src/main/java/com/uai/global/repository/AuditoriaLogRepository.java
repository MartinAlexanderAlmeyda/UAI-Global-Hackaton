package com.uai.global.repository;

import com.uai.global.model.AuditoriaLog;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditoriaLogRepository extends JpaRepository<AuditoriaLog, Long> {

    List<AuditoriaLog> findTop100ByOrderByFechaEventoDesc();

    List<AuditoriaLog> findByUsuarioEmailIgnoreCaseOrderByFechaEventoDesc(String email);
}
