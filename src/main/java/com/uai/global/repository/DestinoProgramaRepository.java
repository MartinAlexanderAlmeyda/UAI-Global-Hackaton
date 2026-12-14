package com.uai.global.repository;

import com.uai.global.model.DestinoPrograma;
import com.uai.global.model.Modalidad;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DestinoProgramaRepository extends JpaRepository<DestinoPrograma, Long> {

    List<DestinoPrograma> findByActivoTrue();

    List<DestinoPrograma> findByConvenioId(Long convenioId);

    List<DestinoPrograma> findByModalidadAndActivoTrue(Modalidad modalidad);

    List<DestinoPrograma> findByPaisIgnoreCaseAndActivoTrue(String pais);
}
