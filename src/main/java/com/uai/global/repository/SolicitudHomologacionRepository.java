package com.uai.global.repository;

import com.uai.global.model.SolicitudHomologacion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SolicitudHomologacionRepository extends JpaRepository<SolicitudHomologacion, Long> {

    List<SolicitudHomologacion> findByEstudianteIdOrderByFechaSolicitudDesc(Long estudianteId);

    List<SolicitudHomologacion> findByConvenioId(Long convenioId);
}
