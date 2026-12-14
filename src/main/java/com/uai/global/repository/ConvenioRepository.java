package com.uai.global.repository;

import com.uai.global.model.AlcanceConvenio;
import com.uai.global.model.Convenio;
import com.uai.global.model.EstadoConvenio;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ConvenioRepository extends JpaRepository<Convenio, Long> {

    List<Convenio> findByEstado(EstadoConvenio estado);

    List<Convenio> findByAlcance(AlcanceConvenio alcance);

    List<Convenio> findByPaisIgnoreCase(String pais);

    long countByEstado(EstadoConvenio estado);

    long countByEstadoAndAlcance(EstadoConvenio estado, AlcanceConvenio alcance);

    @Query("SELECT c.pais, COUNT(c) FROM Convenio c WHERE c.estado = :estado GROUP BY c.pais ORDER BY COUNT(c) DESC")
    List<Object[]> contarPorPaisAgrupado(@Param("estado") EstadoConvenio estado);
}
