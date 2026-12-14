package com.uai.global.repository;

import com.uai.global.model.Convocatoria;
import com.uai.global.model.EstadoConvocatoria;
import com.uai.global.model.PeriodoSemestral;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConvocatoriaRepository extends JpaRepository<Convocatoria, Long> {

    List<Convocatoria> findByEstadoIn(Collection<EstadoConvocatoria> estados);

    List<Convocatoria> findByDestacadaTrueOrderByFechaCierreAsc();

    List<Convocatoria> findByPeriodoSemestralAndAnio(PeriodoSemestral periodo, Integer anio);

    long countByEstado(EstadoConvocatoria estado);
}
