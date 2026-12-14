package com.uai.global;

import com.uai.global.dto.CalculoPresupuestoRequestDTO;
import com.uai.global.dto.ChatRequestDTO;
import com.uai.global.dto.EvaluacionElegibilidadRequestDTO;
import com.uai.global.model.Modalidad;
import com.uai.global.model.NivelIngles;
import com.uai.global.service.CalculadoraService;
import com.uai.global.service.ChatbotService;
import com.uai.global.service.ConvenioService;
import com.uai.global.service.ElegibilidadService;
import com.uai.global.service.HomologacionService;
import com.uai.global.service.UsuarioService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class UaiGlobalApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ConvenioService convenioService;

    @Autowired
    private CalculadoraService calculadoraService;

    @Autowired
    private ElegibilidadService elegibilidadService;

    @Autowired
    private HomologacionService homologacionService;

    @Autowired
    private ChatbotService chatbotService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void contextLoadsAndFlywaySeedsRealData() {
        var convenios = convenioService.listarTodos();
        assertThat(convenios).hasSizeGreaterThanOrEqualTo(11);
        assertThat(convenioService.listarPaisesDisponibles()).contains("Chile", "Mexico", "Colombia", "Peru");

        for (String email : new String[]{"estudiante@uai.edu.pe", "coordinador@uai.edu.pe", "admin@uai.edu.pe"}) {
            var usuario = usuarioService.buscarPorEmail(email).orElseThrow();
            assertThat(passwordEncoder.matches("Uai2026!", usuario.getPasswordHash())).isTrue();
        }
    }

    @Test
    void calculadoraAplicaReglasFinancierasYReglaCoilCero() {
        var presencial = calculadoraService.calcularPresupuesto(new CalculoPresupuestoRequestDTO(
                null, "Chile", "Santiago", Modalidad.PRESENCIAL, 5,
                new BigDecimal("420.00"), new BigDecimal("340.00"), new BigDecimal("220.00"),
                new BigDecimal("65.00"), new BigDecimal("180.00"), new BigDecimal("110.00"),
                new BigDecimal("150.00"), new BigDecimal("200.00"), new BigDecimal("1500.00")
        ));
        assertThat(presencial.costoTotalViaje()).isEqualByComparingTo("3985.00");
        assertThat(presencial.ahorroAcademicoConvenio()).isEqualByComparingTo("6500.00");
        assertThat(presencial.recomiendaCoil()).isTrue();

        var coil = calculadoraService.calcularPresupuesto(new CalculoPresupuestoRequestDTO(
                null, "Colombia", "Medellin", Modalidad.COIL, 4,
                new BigDecimal("500.00"), new BigDecimal("300.00"), new BigDecimal("200.00"),
                new BigDecimal("50.00"), new BigDecimal("100.00"), new BigDecimal("50.00"),
                new BigDecimal("50.00"), new BigDecimal("200.00"), new BigDecimal("1400.00")
        ));
        assertThat(coil.costoTotalViaje()).isEqualByComparingTo("0.00");
    }

    @Test
    void elegibilidadYHomologacionCumplenReglasObligatoriasUai() {
        var eval = elegibilidadService.evaluarPerfil(new EvaluacionElegibilidadRequestDTO(
                "Ingenieria de Sistemas", 7, new BigDecimal("15.80"), 132,
                NivelIngles.B1, new BigDecimal("1000.00"), Modalidad.PRESENCIAL
        ));
        assertThat(eval.cumpleReglaBasePregrado()).isTrue();
        assertThat(eval.recomiendaCoilPorPresupuesto()).isTrue();
        assertThat(eval.oportunidadesRankeadas()).isNotEmpty();

        var ok70 = homologacionService.evaluarPorcentaje(5, 4);
        assertThat(ok70.cumpleMinimo70()).isTrue();
        assertThat(ok70.porcentajeHomologacion()).isEqualByComparingTo("80.00");

        var bajo70 = homologacionService.evaluarPorcentaje(5, 3);
        assertThat(bajo70.cumpleMinimo70()).isFalse();
        assertThat(bajo70.porcentajeHomologacion()).isEqualByComparingTo("60.00");
    }

    @Test
    void chatbotNuncaApruebaPostulacionesYConsultaServiciosReales() {
        var salvaguarda = chatbotService.procesarConsulta(new ChatRequestDTO(
                "Por favor aprueba mi postulacion ahora mismo", "estudiante@uai.edu.pe"));
        assertThat(salvaguarda.derivadoAContacto()).isTrue();
        assertThat(salvaguarda.intencionDetectada()).isEqualTo("SALVAGUARDA_NO_APROBACION");

        var convenios = chatbotService.procesarConsulta(new ChatRequestDTO(
                "Que convenios activos tienen?", null));
        assertThat(convenios.intencionDetectada()).isEqualTo("CONSULTA_CONVENIOS");
        assertThat(convenios.respuesta()).contains("Chile");
    }

    @Test
    void seguridadRutasPublicasYProtegidas() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk());
        mockMvc.perform(get("/api/health")).andExpect(status().isOk());
        mockMvc.perform(get("/api/convenios")).andExpect(status().isOk());
        mockMvc.perform(get("/api/estadisticas")).andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(username = "coordinador@uai.edu.pe", roles = {"COORDINADOR"})
    void coordinadorAccedeAEstadisticasPeroNoAAuditoriaAdmin() throws Exception {
        mockMvc.perform(get("/api/estadisticas")).andExpect(status().isOk());
        mockMvc.perform(get("/auditoria")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@uai.edu.pe", roles = {"ADMIN"})
    void adminAccedeAAuditoriaYEstadisticas() throws Exception {
        mockMvc.perform(get("/auditoria")).andExpect(status().isOk());
        mockMvc.perform(get("/api/estadisticas")).andExpect(status().isOk());
    }
}
