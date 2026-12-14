package com.uai.global.repository;

import com.uai.global.model.Convocatoria;
import com.uai.global.model.EstadoConvocatoria;
import com.uai.global.model.PeriodoSemestral;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ConvocatoriaRepository extends JpaRepository<Convocatoria, Long> {

    List<Convocatoria> findByEstadoIn(Collection<EstadoConvocatoria> estados);

    List<Convocatoria> findByDestacadaTrueOrderByFechaCierreAsc();

    List<Convocatoria> findByPeriodoSemestralAndAnio(PeriodoSemestral periodo, Integer anio);

    long countByEstado(EstadoConvocatoria estado);

    @Query("SELECT c FROM Convocatoria c WHERE c.estado IN :estados AND c.fechaCierre BETWEEN :hoy AND :limite ORDER BY c.fechaCierre ASC")
    List<Convocatoria> findProximasAVencer(@Param("estados") Collection<EstadoConvocatoria> estados,
                                           @Param("hoy") LocalDate hoy,
                                           @Param("limite") LocalDate limite);
}
