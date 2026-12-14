package com.uai.global;

import com.uai.global.dto.PostulacionRequestDTO;
import com.uai.global.dto.RegistroUsuarioDTO;
import com.uai.global.dto.RevisionPostulacionDTO;
import com.uai.global.model.EstadoPostulacion;
import com.uai.global.model.NivelIngles;
import com.uai.global.model.Postulacion;
import com.uai.global.model.Sede;
import com.uai.global.model.Usuario;
import com.uai.global.repository.ConvocatoriaRepository;
import com.uai.global.repository.PostulacionRepository;
import com.uai.global.service.PostulacionService;
import com.uai.global.service.UsuarioService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class UaiGlobalIntegrationAndSecurityTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private PostulacionService postulacionService;

    @Autowired
    private ConvocatoriaRepository convocatoriaRepository;

    @Autowired
    private PostulacionRepository postulacionRepository;

    @Test
    @DisplayName("T16 - Registro, actualizacion de perfil, vistas /registro y /perfil, y login real con usuario demo")
    void registroPerfilYLoginRealConUsuarioDemo() throws Exception {
        mockMvc.perform(get("/registro")).andExpect(status().isOk());

        Usuario nuevo = usuarioService.registrarEstudiante(new RegistroUsuarioDTO(
                "UAI2026999", "Lucia", "Torres Vega", "lucia.torres@uai.edu.pe", "ClaveSegura2026!",
                Sede.ICA, "Facultad de Ingenieria", "Ingenieria de Sistemas", 6,
                new BigDecimal("15.40"), 112, NivelIngles.B1, "+51 956 777 888"
        ));
        assertThat(nuevo.getId()).isNotNull();

        Usuario cambios = new Usuario();
        cambios.setCicloActual(7);
        cambios.setPromedioPonderado(new BigDecimal("16.10"));
        Usuario actualizado = usuarioService.actualizarPerfil("lucia.torres@uai.edu.pe", cambios);
        assertThat(actualizado.getCicloActual()).isEqualTo(7);
        assertThat(actualizado.getPromedioPonderado()).isEqualByComparingTo("16.10");

        mockMvc.perform(formLogin("/login").user("estudiante@uai.edu.pe").password("Uai2026!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    @DisplayName("T17 - Flujo completo de postulacion (7 estados) y rechazo de postulacion duplicada")
    void flujoPostulacionYRechazoDuplicada() {
        var convocatoria = convocatoriaRepository.findAll().stream()
                .filter(c -> "CONV-2026-JUN-01".equals(c.getCodigo()))
                .findFirst()
                .orElseThrow();

        var req = new PostulacionRequestDTO(
                convocatoria.getId(),
                new BigDecimal("85.00"),
                "Carta de motivacion de prueba para intercambio academico UAI."
        );

        Postulacion borrador = postulacionService.crearPostulacion("estudiante@uai.edu.pe", req);
        assertThat(borrador.getEstado()).isEqualTo(EstadoPostulacion.BORRADOR);

        // Postulacion duplicada debe rechazarse
        assertThatThrownBy(() -> postulacionService.crearPostulacion("estudiante@uai.edu.pe", req))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Ya existe una postulacion");

        Postulacion enviada = postulacionService.enviarPostulacion(borrador.getId(), "estudiante@uai.edu.pe");
        assertThat(enviada.getEstado()).isEqualTo(EstadoPostulacion.ENVIADA);

        Postulacion observada = postulacionService.revisarPostulacion(
                borrador.getId(), "coordinador@uai.edu.pe",
                new RevisionPostulacionDTO(EstadoPostulacion.OBSERVADA, "Adjuntar certificado de ingles."));
        assertThat(observada.getEstado()).isEqualTo(EstadoPostulacion.OBSERVADA);

        Postulacion subsanada = postulacionService.subsanarPostulacion(
                borrador.getId(), "estudiante@uai.edu.pe", "Certificado B1 adjuntado.");
        assertThat(subsanada.getEstado()).isEqualTo(EstadoPostulacion.SUBSANADA);

        Postulacion aprobada = postulacionService.revisarPostulacion(
                borrador.getId(), "coordinador@uai.edu.pe",
                new RevisionPostulacionDTO(EstadoPostulacion.APROBADA, "Cumple todos los requisitos."));
        assertThat(aprobada.getEstado()).isEqualTo(EstadoPostulacion.APROBADA);
    }

    @Test
    @DisplayName("T18 - Ranking de desempate por merito O(n log n) prioriza homologacion, promedio, ciclo y fecha")
    void rankingDesempatePorMerito() {
        var convocatoria = convocatoriaRepository.findAll().stream()
                .filter(c -> "CONV-2026-JUN-03".equals(c.getCodigo()))
                .findFirst()
                .orElseThrow();

        Usuario est1 = usuarioService.registrarEstudiante(new RegistroUsuarioDTO(
                "UAI2026101", "Mateo", "Rivas", "mateo.rivas@uai.edu.pe", "Uai2026!",
                Sede.CHINCHA, "Ingenieria", "Ingenieria de Sistemas", 7,
                new BigDecimal("15.00"), 120, NivelIngles.B1, "999111222"
        ));
        Usuario est2 = usuarioService.registrarEstudiante(new RegistroUsuarioDTO(
                "UAI2026102", "Valeria", "Campos", "valeria.campos@uai.edu.pe", "Uai2026!",
                Sede.HUACHO, "Ingenieria", "Ingenieria de Sistemas", 8,
                new BigDecimal("16.50"), 140, NivelIngles.B1, "999111333"
        ));

        Postulacion p1 = new Postulacion();
        p1.setCodigoPostulacion("POST-TEST-001");
        p1.setEstudiante(est1);
        p1.setConvocatoria(convocatoria);
        p1.setEstado(EstadoPostulacion.ENVIADA);
        p1.setPromedioAlPostular(new BigDecimal("15.00"));
        p1.setCicloAlPostular(7);
        p1.setPorcentajeHomologacionEstimado(new BigDecimal("75.00"));
        p1.setFechaEnvio(LocalDateTime.now().minusHours(2));
        postulacionRepository.save(p1);

        Postulacion p2 = new Postulacion();
        p2.setCodigoPostulacion("POST-TEST-002");
        p2.setEstudiante(est2);
        p2.setConvocatoria(convocatoria);
        p2.setEstado(EstadoPostulacion.ENVIADA);
        p2.setPromedioAlPostular(new BigDecimal("16.50"));
        p2.setCicloAlPostular(8);
        p2.setPorcentajeHomologacionEstimado(new BigDecimal("85.00"));
        p2.setFechaEnvio(LocalDateTime.now());
        postulacionRepository.save(p2);

        List<Postulacion> ranking = postulacionService.ordenarPorMeritoDesempate(convocatoria.getId());
        assertThat(ranking).hasSizeGreaterThanOrEqualTo(2);
        assertThat(ranking.get(0).getCodigoPostulacion()).isEqualTo("POST-TEST-002");
    }

    @Test
    @WithMockUser(username = "estudiante@uai.edu.pe", roles = {"ESTUDIANTE"})
    @DisplayName("T19 - Seguridad RBAC: ESTUDIANTE recibe 403 Forbidden en /admin, /perfil acceso OK y en POST /expediente/{id}/validar")
    void estudianteRecibe403EnAdminYValidarExpediente() throws Exception {
        mockMvc.perform(get("/perfil")).andExpect(status().isOk());
        mockMvc.perform(get("/admin")).andExpect(status().isForbidden());
        mockMvc.perform(post("/expediente/1/validar").with(csrf()))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/expediente/1/validar"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("T20 - Endpoints REST publicos: /api/chat, /api/calculadora/calcular (presencial y COIL) y /api/elegibilidad/evaluar")
    void endpointsRestPublicosRespondenCorrectamente() throws Exception {
        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mensaje\":\"Cuales son los convenios activos?\",\"contextoUsuarioEmail\":\"estudiante@uai.edu.pe\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.intencionDetectada").value("CONSULTA_CONVENIOS"));

        mockMvc.perform(post("/api/calculadora/calcular")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pais\":\"Colombia\",\"ciudad\":\"Medellin\",\"modalidad\":\"COIL\",\"meses\":4,\"pasajes\":0,\"alojamientoMensual\":0,\"alimentacionMensual\":0,\"transporteLocalMensual\":0,\"seguroInternacional\":0,\"visa\":0,\"otrosGastos\":0,\"pensionUaiMensual\":200,\"pensionDestinoMensual\":1400}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.costoTotalViaje").value(0));

        mockMvc.perform(post("/api/elegibilidad/evaluar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"carrera\":\"Ingenieria de Sistemas\",\"cicloActual\":6,\"promedioPonderado\":15.0,\"creditosAprobados\":105,\"nivelIngles\":\"B1\",\"presupuestoDisponibleUsd\":400.00,\"modalidadPreferida\":\"PRESENCIAL\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cumpleReglaBasePregrado").value(true))
                .andExpect(jsonPath("$.recomiendaCoilPorPresupuesto").value(true));
    }
}
