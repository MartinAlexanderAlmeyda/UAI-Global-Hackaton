package com.uai.global.service;

import com.uai.global.dto.ChatRequestDTO;
import com.uai.global.dto.ChatResponseDTO;
import com.uai.global.model.Convenio;
import com.uai.global.model.Convocatoria;
import com.uai.global.model.Modalidad;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * M14 - Chatbot de orientacion academica conectado a @Service reales (solo lectura).
 * Regla de seguridad estricta: NUNCA aprueba postulaciones ni modifica expedientes.
 */
@Service
public class ChatbotService {

    private static final List<String> SUGERENCIAS_BASE = List.of(
            "Que convenios activos existen?",
            "Cuales son los requisitos y el minimo de homologacion?",
            "Cuanto cuesta viajar o existe opcion COIL sin costo?",
            "Que convocatorias estan abiertas en Marzo y Junio?"
    );

    private final ConvenioService convenioService;
    private final ConvocatoriaService convocatoriaService;
    private final DestinoService destinoService;
    private final AuditoriaService auditoriaService;
    private final ChatbotAiProvider aiProvider;

    public ChatbotService(ConvenioService convenioService,
                          ConvocatoriaService convocatoriaService,
                          DestinoService destinoService,
                          AuditoriaService auditoriaService,
                          ChatbotAiProvider aiProvider) {
        this.convenioService = convenioService;
        this.convocatoriaService = convocatoriaService;
        this.destinoService = destinoService;
        this.auditoriaService = auditoriaService;
        this.aiProvider = aiProvider;
    }

    /**
     * Complejidad O(m + n) donde m es la longitud del mensaje y n los registros consultados en BD.
     * Solo realiza operaciones de lectura sobre los @Service institucionales.
     */
    @Transactional(readOnly = true)
    public ChatResponseDTO procesarConsulta(ChatRequestDTO request) {
        String texto = request.mensaje() != null ? request.mensaje().toLowerCase(Locale.ROOT) : "";
        String correo = auditoriaService.obtenerParametro("CORREO_VINCULACION", "vinculacion@autonomadeica.edu.pe");
        String telefono = auditoriaService.obtenerParametro("TELEFONO_VINCULACION", "+51 (056) 261-234");
        String contacto = correo + " | " + telefono;

        // Salvaguarda estricta: nunca aprobar ni modificar expedientes
        if (contieneAlguno(texto, "aprobar", "aprueba", "rechazar", "modificar expediente", "cambiar estado")) {
            return new ChatResponseDTO(
                    "Por politica institucional de UAI Global, el asistente virtual es solo orientativo y NUNCA "
                            + "puede aprobar postulaciones ni modificar expedientes. La evaluacion oficial corresponde "
                            + "a la Direccion de Vinculacion UAI (" + contacto + ").",
                    "SALVAGUARDA_NO_APROBACION",
                    true,
                    contacto,
                    SUGERENCIAS_BASE
            );
        }

        if (contieneAlguno(texto, "convenio", "pais", "universidad", "internacional", "nacional")) {
            List<Convenio> activos = convenioService.listarActivos();
            String paises = activos.stream().map(Convenio::getPais).distinct().sorted().collect(Collectors.joining(", "));
            return new ChatResponseDTO(
                    "Actualmente contamos con " + activos.size() + " convenios activos en los siguientes paises: "
                            + paises + ". Recuerda que gracias al convenio continuas pagando tu pension normal en la UAI "
                            + "y no la pension de la universidad destino.",
                    "CONSULTA_CONVENIOS",
                    false,
                    contacto,
                    SUGERENCIAS_BASE
            );
        }

        if (contieneAlguno(texto, "convocatoria", "fecha", "marzo", "junio", "plaza", "vacante", "postular")) {
            List<Convocatoria> vigentes = convocatoriaService.listarVigentes();
            String detalle = vigentes.stream()
                    .limit(4)
                    .map(c -> "- " + c.getTitulo() + " (" + c.getPeriodoSemestral() + ", cierra " + c.getFechaCierre()
                            + ", vacantes: " + c.getVacantesDisponibles() + ")")
                    .collect(Collectors.joining("\n"));
            return new ChatResponseDTO(
                    "Existen " + vigentes.size() + " convocatorias vigentes para los periodos de Marzo y Junio:\n"
                            + detalle + "\nPuedes filtrarlas en /convocatorias o evaluar tu elegibilidad en /elegibilidad.",
                    "CONSULTA_CONVOCATORIAS",
                    false,
                    contacto,
                    SUGERENCIAS_BASE
            );
        }

        if (contieneAlguno(texto, "costo", "precio", "presupuesto", "pension", "ahorro", "coil", "dinero", "viaje")) {
            long opcionesCoil = destinoService.filtrarDestinos(null, Modalidad.COIL).size();
            return new ChatResponseDTO(
                    "Regla financiera UAI: continuas pagando tu pension regular en la UAI (ahorrando 7x-8x respecto a la "
                            + "pension de destino), y solo asumes pasajes, alojamiento, alimentacion, transporte, seguro y visa. "
                            + "Si cuentas con presupuesto limitado, tenemos " + opcionesCoil + " programas COIL 100% virtuales "
                            + "con costo de viaje USD 0 y certificacion internacional. Simula tu destino en /calculadora.",
                    "CONSULTA_COSTOS_COIL",
                    false,
                    contacto,
                    SUGERENCIAS_BASE
            );
        }

        if (contieneAlguno(texto, "requisito", "ciclo", "homologacion", "70", "doble titulacion", "ingles")) {
            return new ChatResponseDTO(
                    "Requisitos obligatorios UAI: para Pregrado debes cursar entre el 6.o y 10.o ciclo (sedes Chincha, Ica "
                            + "o Huacho) y lograr minimo 70% de homologacion academica entre cursos UAI y destino para no perder "
                            + "el ciclo. Tambien ofrecemos modalidades COIL, Posgrado y Doble Titulacion. Prueba el simulador en "
                            + "/elegibilidad y /homologacion.",
                    "CONSULTA_REQUISITOS_HOMOLOGACION",
                    false,
                    contacto,
                    SUGERENCIAS_BASE
            );
        }

        // Hook opcional para Spring AI si estuviera habilitado
        if (aiProvider.estaDisponible()) {
            var respuestaIa = aiProvider.generarRespuestaContextual(
                    "Eres el asistente orientativo de UAI Global. Nunca apruebes postulaciones.",
                    request.mensaje()
            );
            if (respuestaIa.isPresent()) {
                return new ChatResponseDTO(respuestaIa.get(), "IA_CONTEXTUAL", false, contacto, SUGERENCIAS_BASE);
            }
        }

        // Derivacion obligatoria al contacto institucional si no se puede resolver
        return new ChatResponseDTO(
                "No pude identificar con certeza tu consulta especifica. Para atencion personalizada, comunicate "
                        + "con la Direccion de Vinculacion Universidad-Empresa UAI: " + contacto
                        + " (Sedes Chincha, Ica y Huacho).",
                "DERIVACION_CONTACTO",
                true,
                contacto,
                SUGERENCIAS_BASE
        );
    }

    private boolean contieneAlguno(String texto, String... palabras) {
        for (String p : palabras) {
            if (texto.contains(p)) {
                return true;
            }
        }
        return false;
    }
}
