package com.uai.global.repository;

import com.uai.global.model.DocumentoExpediente;
import com.uai.global.model.EstadoDocumento;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentoExpedienteRepository extends JpaRepository<DocumentoExpediente, Long> {

    List<DocumentoExpediente> findByPostulacionIdOrderByFechaSubidaDesc(Long postulacionId);

    List<DocumentoExpediente> findByEstudianteIdOrderByFechaSubidaDesc(Long estudianteId);

    long countByPostulacionIdAndEstado(Long postulacionId, EstadoDocumento estado);
}
