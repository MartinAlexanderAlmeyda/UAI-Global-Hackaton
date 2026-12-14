package com.uai.global.repository;

import com.uai.global.model.EstadoPostulacion;
import com.uai.global.model.Postulacion;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PostulacionRepository extends JpaRepository<Postulacion, Long> {

    List<Postulacion> findByEstudianteIdOrderByFechaCreacionDesc(Long estudianteId);

    List<Postulacion> findByConvocatoriaId(Long convocatoriaId);

    List<Postulacion> findByEstado(EstadoPostulacion estado);

    Optional<Postulacion> findByCodigoPostulacion(String codigo);

    boolean existsByEstudianteIdAndConvocatoriaId(Long estudianteId, Long convocatoriaId);

    long countByEstado(EstadoPostulacion estado);

    @Query("SELECT p.estado, COUNT(p) FROM Postulacion p GROUP BY p.estado")
    List<Object[]> contarPorEstadoAgrupado();

    @Query("SELECT p.estudiante.sede, COUNT(p) FROM Postulacion p GROUP BY p.estudiante.sede")
    List<Object[]> contarPorSedeAgrupado();

    @Query("SELECT COALESCE(p.estudiante.carrera, 'Sin especificar'), COUNT(p) FROM Postulacion p GROUP BY p.estudiante.carrera")
    List<Object[]> contarPorCarreraAgrupado();

    @Query("SELECT p FROM Postulacion p WHERE p.convocatoria.id = :convocatoriaId "
            + "ORDER BY p.porcentajeHomologacionEstimado DESC, p.promedioAlPostular DESC, "
            + "p.cicloAlPostular DESC, p.fechaEnvio ASC")
    List<Postulacion> findRankingMeritoByConvocatoriaId(@Param("convocatoriaId") Long convocatoriaId);
}
