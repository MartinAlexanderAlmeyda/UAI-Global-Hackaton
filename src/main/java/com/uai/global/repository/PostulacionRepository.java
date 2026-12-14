package com.uai.global.repository;

import com.uai.global.model.EstadoPostulacion;
import com.uai.global.model.Postulacion;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostulacionRepository extends JpaRepository<Postulacion, Long> {

    List<Postulacion> findByEstudianteIdOrderByFechaCreacionDesc(Long estudianteId);

    List<Postulacion> findByConvocatoriaId(Long convocatoriaId);

    List<Postulacion> findByEstado(EstadoPostulacion estado);

    Optional<Postulacion> findByCodigoPostulacion(String codigo);

    boolean existsByEstudianteIdAndConvocatoriaId(Long estudianteId, Long convocatoriaId);

    long countByEstado(EstadoPostulacion estado);
}
