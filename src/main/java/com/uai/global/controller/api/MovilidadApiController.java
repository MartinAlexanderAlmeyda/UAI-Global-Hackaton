package com.uai.global.controller.api;

import com.uai.global.dto.EstadisticasInstitucionalesDTO;
import com.uai.global.dto.FiltroConvenioDTO;
import com.uai.global.dto.FiltroConvocatoriaDTO;
import com.uai.global.dto.HomologacionResultadoDTO;
import com.uai.global.dto.PostulacionRequestDTO;
import com.uai.global.model.Convenio;
import com.uai.global.model.Convocatoria;
import com.uai.global.model.DestinoPrograma;
import com.uai.global.model.Modalidad;
import com.uai.global.model.Postulacion;
import com.uai.global.service.ConvenioService;
import com.uai.global.service.ConvocatoriaService;
import com.uai.global.service.DestinoService;
import com.uai.global.service.EstadisticaService;
import com.uai.global.service.HomologacionService;
import com.uai.global.service.PostulacionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints REST consolidados para Convenios, Convocatorias, Destinos, Estadisticas, Postulaciones y Homologacion.
 */
@RestController
@RequestMapping("/api")
public class MovilidadApiController {

    private final ConvenioService convenioService;
    private final ConvocatoriaService convocatoriaService;
    private final DestinoService destinoService;
    private final EstadisticaService estadisticaService;
    private final PostulacionService postulacionService;
    private final HomologacionService homologacionService;

    public MovilidadApiController(ConvenioService convenioService,
                                  ConvocatoriaService convocatoriaService,
                                  DestinoService destinoService,
                                  EstadisticaService estadisticaService,
                                  PostulacionService postulacionService,
                                  HomologacionService homologacionService) {
        this.convenioService = convenioService;
        this.convocatoriaService = convocatoriaService;
        this.destinoService = destinoService;
        this.estadisticaService = estadisticaService;
        this.postulacionService = postulacionService;
        this.homologacionService = homologacionService;
    }

    @GetMapping("/convenios")
    public List<Convenio> listarConvenios(FiltroConvenioDTO filtro) {
        return convenioService.filtrarConvenios(filtro);
    }

    @GetMapping("/convocatorias")
    public List<Convocatoria> listarConvocatorias(FiltroConvocatoriaDTO filtro) {
        return convocatoriaService.filtrarConvocatorias(filtro);
    }

    @GetMapping("/destinos")
    public List<DestinoPrograma> listarDestinos(@RequestParam(required = false) String pais,
                                                @RequestParam(required = false) Modalidad modalidad) {
        return destinoService.filtrarDestinos(pais, modalidad);
    }

    @GetMapping("/estadisticas")
    public EstadisticasInstitucionalesDTO obtenerEstadisticas() {
        return estadisticaService.obtenerEstadisticasInstitucionales();
    }

    @GetMapping("/estadisticas/exportar-csv")
    public ResponseEntity<String> exportarCsv() {
        String csv = estadisticaService.exportarResumenCsv();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=uai-global-estadisticas.csv")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csv);
    }

    @PostMapping("/postulaciones")
    public Postulacion crearPostulacion(@Valid @RequestBody PostulacionRequestDTO request,
                                        Authentication auth) {
        return postulacionService.crearPostulacion(auth.getName(), request);
    }

    @PostMapping("/homologacion/evaluar")
    public HomologacionResultadoDTO evaluarHomologacion(@RequestParam int totalCursos,
                                                        @RequestParam int equivalentes) {
        return homologacionService.evaluarPorcentaje(totalCursos, equivalentes);
    }
}
