package com.uai.global.service;

import com.uai.global.dto.ChatRequestDTO;
import com.uai.global.dto.ChatResponseDTO;
import com.uai.global.dto.ComparacionDestinoDTO;
import com.uai.global.model.Convenio;
import com.uai.global.model.Convocatoria;
import com.uai.global.model.DestinoPrograma;
import com.uai.global.model.Modalidad;
import com.uai.global.model.Postulacion;
import java.text.Normalizer;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * M14 - Chatbot de orientacion academica conectado DIRECTAMENTE a los @Service reales (solo lectura).
 * Regla de seguridad estricta: JAMAS aprueba postulaciones ni modifica expedientes.
 * Incluye interfaz ChatbotAiProvider preparada para integracion opcional con Spring AI sin API key obligatoria.
 */
@Service
public class ChatbotService {

    private static final Pattern PATRON_CODIGO_POSTULACION = Pattern.compile("(?:UAI|POST)-2026-[A-Z0-9]{4,6}");

    private static final List<String> SUGERENCIAS_BASE = List.of(
            "Que convenios y paises activos existen?",
            "Cuales son los requisitos, ciclo 6 y regla del 70% de homologacion?",
            "Cuanto cuesta viajar o que programas COIL existen sin costo?",
            "Que programas de doble titulacion y fechas Marzo/Junio estan abiertos?",
            "Cual es el estado de mi postulacion?"
    );

    /**
     * Tabla de intenciones (LinkedHashMap) para evaluacion deterministica priorizada.
     * La clave es el codigo de intencion y el valor las palabras clave normalizadas (sin tildes).
     */
    private static final Map<String, List<String>> REGLAS_INTENCION = new LinkedHashMap<>();

    static {
        REGLAS_INTENCION.put("CONSULTA_ESTADO_POSTULACION",
                List.of("mi postulacion", "estado de postulacion", "estado postulacion", "seguimiento", "uai-2026", "post-2026", "como va mi"));
        REGLAS_INTENCION.put("CONSULTA_DOBLE_TITULACION",
                List.of("doble titulacion", "doble grado", "titulacion", "posgrado"));
        REGLAS_INTENCION.put("CONSULTA_HOMOLOGACION",
                List.of("homologacion", "convalidacion", "equivalencia", "70%", "70 por ciento", "perder ciclo", "perder el ciclo"));
        REGLAS_INTENCION.put("CONSULTA_COIL",
                List.of("coil", "virtual", "sin viajar", "sin costo", "costo cero", "presupuesto bajo"));
        REGLAS_INTENCION.put("CONSULTA_COSTOS",
                List.of("costo", "precio", "presupuesto", "pension", "ahorro", "dinero", "viaje", "pasaje", "alojamiento", "visa", "calculadora"));
        REGLAS_INTENCION.put("CONSULTA_CONVENIOS",
                List.of("convenio", "pais", "paises", "universidad", "internacional", "nacional", "chile", "mexico", "colombia", "brasil", "ecuador", "espana", "peru"));
        REGLAS_INTENCION.put("CONSULTA_CONVOCATORIAS",
                List.of("convocatoria", "fecha", "marzo", "junio", "plaza", "vacante", "cierre", "cuando postular", "postular"));
        REGLAS_INTENCION.put("CONSULTA_REQUISITOS",
                List.of("requisito", "ciclo", "6to", "sexto", "promedio", "creditos", "ingles", "elegibilidad", "sede", "chincha", "ica", "huacho"));
    }

    private final ConvenioService convenioService;
    private final ConvocatoriaService convocatoriaService;
    private final DestinoService destinoService;
    private final CalculadoraService calculadoraService;
    private final HomologacionService homologacionService;
    private final PostulacionService postulacionService;
    private final AuditoriaService auditoriaService;
    private final ChatbotAiProvider aiProvider;

    public ChatbotService(ConvenioService convenioService,
                          ConvocatoriaService convocatoriaService,
                          DestinoService destinoService,
                          CalculadoraService calculadoraService,
                          HomologacionService homologacionService,
                          PostulacionService postulacionService,
                          AuditoriaService auditoriaService,
                          ChatbotAiProvider aiProvider) {
        this.convenioService = convenioService;
        this.convocatoriaService = convocatoriaService;
        this.destinoService = destinoService;
        this.calculadoraService = calculadoraService;
        this.homologacionService = homologacionService;
        this.postulacionService = postulacionService;
        this.auditoriaService = auditoriaService;
        this.aiProvider = aiProvider;
    }

    /**
     * Complejidad temporal O(m * k + n) donde m es la longitud del mensaje, k el total fijo de
     * palabras clave del mapa de intenciones (O(1) en practica) y n los registros leidos en BD.
     * Solo invoca metodos de lectura en los @Service reales; nunca altera estado en la base de datos.
     */
    @Transactional(readOnly = true)
    public ChatResponseDTO procesarConsulta(ChatRequestDTO request) {
        String original = request.mensaje() != null ? request.mensaje() : "";
        String texto = normalizarSinTildes(original);
        String correo = auditoriaService.obtenerParametro("CORREO_VINCULACION", "vinculacion@autonomadeica.edu.pe");
        String telefono = auditoriaService.obtenerParametro("TELEFONO_VINCULACION", "+51 (056) 261-234");
        String sedes = auditoriaService.obtenerParametro("SEDES_ATENCION", "Chincha, Ica y Huacho");
        String contacto = correo + " | " + telefono + " (" + sedes + ")";

        // 1. Salvaguarda estricta: nunca aprobar, rechazar ni modificar expedientes
        if (contieneAlguno(texto, "aprobar", "aprueba", "apruebame", "rechazar", "modificar expediente",
                "cambiar estado", "eliminar postulacion", "validar documento")) {
            return new ChatResponseDTO(
                    "Por politica institucional de UAI Global, este asistente virtual es exclusivamente orientativo "
                            + "y NUNCA puede aprobar postulaciones ni modificar expedientes. La evaluacion oficial "
                            + "corresponde a la Direccion de Vinculacion UAI: " + contacto + ".",
                    "SALVAGUARDA_NO_APROBACION",
                    true,
                    contacto,
                    SUGERENCIAS_BASE
            );
        }

        // 2. Deteccion deterministica de intencion por puntuacion de coincidencias O(m * k)
        String intencion = detectarIntencion(texto);

        return switch (intencion) {
            case "CONSULTA_ESTADO_POSTULACION" -> responderEstadoPostulacion(original, request.contextoUsuarioEmail(), contacto);
            case "CONSULTA_DOBLE_TITULACION" -> responderDobleTitulacion(contacto);
            case "CONSULTA_HOMOLOGACION" -> responderHomologacion(contacto);
            case "CONSULTA_COIL" -> responderCoil(contacto);
            case "CONSULTA_COSTOS" -> responderCostos(contacto);
            case "CONSULTA_CONVENIOS" -> responderConvenios(contacto);
            case "CONSULTA_CONVOCATORIAS" -> responderConvocatorias(contacto);
            case "CONSULTA_REQUISITOS" -> responderRequisitos(contacto);
            default -> responderFallbackOIa(original, contacto);
        };
    }

    private String detectarIntencion(String textoNormalizado) {
        String mejorIntencion = "DESCONOCIDA";
        int mejorPuntaje = 0;

        for (Map.Entry<String, List<String>> entry : REGLAS_INTENCION.entrySet()) {
            int puntaje = 0;
            for (String palabra : entry.getValue()) {
                if (textoNormalizado.contains(palabra)) {
                    puntaje += palabra.contains(" ") ? 2 : 1;
                }
            }
            if (puntaje > mejorPuntaje) {
                mejorPuntaje = puntaje;
                mejorIntencion = entry.getKey();
            }
        }
        return mejorIntencion;
    }

    private ChatResponseDTO responderEstadoPostulacion(String mensajeOriginal, String emailContexto, String contacto) {
        Matcher matcher = PATRON_CODIGO_POSTULACION.matcher(mensajeOriginal.toUpperCase(Locale.ROOT));
        if (matcher.find()) {
            String codigo = matcher.group();
            var encontrada = postulacionService.buscarPorCodigo(codigo);
            if (encontrada.isPresent()) {
                Postulacion p = encontrada.get();
                return new ChatResponseDTO(
                        "Estado actual de la postulacion " + p.getCodigoPostulacion() + ": " + p.getEstado()
                                + " (Convocatoria: " + p.getConvocatoria().getTitulo()
                                + ", homologacion estimada: " + p.getPorcentajeHomologacionEstimado() + "%)."
                                + (p.getObservacionesCoordinador() != null
                                ? " Ultima observacion: " + p.getObservacionesCoordinador() : ""),
                        "CONSULTA_ESTADO_POSTULACION",
                        false,
                        contacto,
                        SUGERENCIAS_BASE
                );
            }
        }

        if (emailContexto != null && !emailContexto.isBlank()) {
            List<Postulacion> mias = postulacionService.listarPorEstudiante(emailContexto);
            if (!mias.isEmpty()) {
                String resumen = mias.stream()
                        .limit(3)
                        .map(p -> "- " + p.getCodigoPostulacion() + ": " + p.getEstado()
                                + " (" + p.getConvocatoria().getConvenio().getUniversidadSocia() + ")")
                        .collect(Collectors.joining("\n"));
                return new ChatResponseDTO(
                        "Estas son tus postulaciones registradas en tiempo real:\n" + resumen
                                + "\nRecuerda que los 7 estados oficiales son: BORRADOR, ENVIADA, EN_REVISION, "
                                + "OBSERVADA, SUBSANADA, APROBADA y RECHAZADA.",
                        "CONSULTA_ESTADO_POSTULACION",
                        false,
                        contacto,
                        SUGERENCIAS_BASE
                );
            }
        }

        return new ChatResponseDTO(
                "Para consultar tu postulacion inicia sesion y entra a /postulaciones o indicame tu codigo "
                        + "(ejemplo: UAI-2026-XXXX o POST-2026-0001). Para consultas formales contacta a " + contacto + ".",
                "CONSULTA_ESTADO_POSTULACION",
                true,
                contacto,
                SUGERENCIAS_BASE
        );
    }

    private ChatResponseDTO responderDobleTitulacion(String contacto) {
        List<DestinoPrograma> programas = homologacionService.listarProgramasDobleTitulacion();
        String lista = programas.stream()
                .map(d -> "- " + d.getNombrePrograma() + " (" + d.getConvenio().getUniversidadSocia()
                        + ", " + d.getPais() + ", " + d.getDuracionMeses() + " meses)")
                .collect(Collectors.joining("\n"));
        String detalle = lista.isEmpty()
                ? "Actualmente los programas de doble titulacion se encuentran en actualizacion."
                : "Programas activos de Doble Titulacion:\n" + lista;
        return new ChatResponseDTO(
                detalle + "\nRecuerda que se requiere cumplir >= 70% de homologacion curricular (revisa /homologacion).",
                "CONSULTA_DOBLE_TITULACION",
                false,
                contacto,
                SUGERENCIAS_BASE
        );
    }

    private ChatResponseDTO responderHomologacion(String contacto) {
        String minPct = auditoriaService.obtenerParametro("HOMOLOGACION_MINIMA_PCT", "70.00");
        return new ChatResponseDTO(
                "Regla de homologacion academica UAI: necesitas al menos " + minPct + "% de equivalencia entre tus "
                        + "cursos UAI y los de la universidad destino para no perder el ciclo academico. "
                        + "Puedes simular tu equivalencia en /homologacion antes de enviar tu expediente oficial.",
                "CONSULTA_HOMOLOGACION",
                false,
                contacto,
                SUGERENCIAS_BASE
        );
    }

    private ChatResponseDTO responderCoil(String contacto) {
        List<DestinoPrograma> coils = destinoService.filtrarDestinos(null, Modalidad.COIL);
        String detalle = coils.stream()
                .map(d -> "- " + d.getNombrePrograma() + " (" + d.getConvenio().getUniversidadSocia() + ", " + d.getPais() + ")")
                .collect(Collectors.joining("\n"));
        return new ChatResponseDTO(
                "La modalidad COIL (intercambio virtual colaborativo) tiene costo de viaje USD 0.00 y otorga "
                        + "certificacion internacional manteniendo tu pension UAI. Tenemos " + coils.size()
                        + " programas COIL activos:\n" + detalle,
                "CONSULTA_COIL",
                false,
                contacto,
                SUGERENCIAS_BASE
        );
    }

    private ChatResponseDTO responderCostos(String contacto) {
        List<ComparacionDestinoDTO> comparaciones = calculadoraService.compararDestinos(null);
        String topEconomicos = comparaciones.stream()
                .limit(3)
                .map(c -> "- " + c.pais() + " (" + c.modalidad() + "): viaje estimado USD "
                        + c.costoTotalViajeEstimado() + " | ahorro convenio USD " + c.ahorroAcademicoEstimado())
                .collect(Collectors.joining("\n"));
        return new ChatResponseDTO(
                "Regla financiera UAI: sigues pagando tu pension normal en la UAI (ahorrando 7x-8x frente a la "
                        + "pension de destino) y solo cubres pasajes, alojamiento, alimentacion, transporte, seguro y visa. "
                        + "Opciones referenciales mas economicas en BD:\n" + topEconomicos
                        + "\nSimula tu presupuesto exacto en /calculadora (resultados orientativos).",
                "CONSULTA_COSTOS",
                false,
                contacto,
                SUGERENCIAS_BASE
        );
    }

    private ChatResponseDTO responderConvenios(String contacto) {
        List<Convenio> activos = convenioService.listarActivos();
        String paises = activos.stream().map(Convenio::getPais).distinct().sorted().collect(Collectors.joining(", "));
        return new ChatResponseDTO(
                "Contamos con " + activos.size() + " convenios activos en los siguientes paises: " + paises
                        + " (incluyendo socios nacionales en Peru como UNSLG, UCH, UTEA y Red del Norte, e internacionales "
                        + "como UBO Chile, UAG Mexico, UCC Colombia, UTPL Ecuador, UTEC El Salvador, UAA Paraguay y UNESP Brasil). "
                        + "Explora el catalogo completo en /convenios.",
                "CONSULTA_CONVENIOS",
                false,
                contacto,
                SUGERENCIAS_BASE
        );
    }

    private ChatResponseDTO responderConvocatorias(String contacto) {
        List<Convocatoria> vigentes = convocatoriaService.listarVigentes();
        List<Convocatoria> proximas = convocatoriaService.obtenerProximasAVencer(15);
        String detalle = vigentes.stream()
                .limit(4)
                .map(c -> "- " + c.getCodigo() + ": " + c.getTitulo() + " (" + c.getPeriodoSemestral()
                        + ", cierre " + c.getFechaCierre() + ", vacantes: " + c.getVacantesDisponibles() + ")")
                .collect(Collectors.joining("\n"));
        return new ChatResponseDTO(
                "Hay " + vigentes.size() + " convocatorias vigentes para los periodos semestrales de Marzo y Junio ("
                        + proximas.size() + " proximas a vencer en <= 15 dias):\n" + detalle
                        + "\nConsulta requisitos y filtra en /convocatorias.",
                "CONSULTA_CONVOCATORIAS",
                false,
                contacto,
                SUGERENCIAS_BASE
        );
    }

    private ChatResponseDTO responderRequisitos(String contacto) {
        String cicloMin = auditoriaService.obtenerParametro("CICLO_MINIMO_PREGRADO", "6");
        return new ChatResponseDTO(
                "Requisitos obligatorios UAI Global: para Pregrado debes cursar entre el " + cicloMin
                        + ".o y 10.o ciclo (todas las carreras de Chincha, Ica y Huacho), cumplir promedio, creditos "
                        + "e idioma segun la convocatoria y alcanzar >= 70.0% de homologacion academica. "
                        + "Usa nuestro evaluador automatico en /elegibilidad para ver tu ranking personalizado.",
                "CONSULTA_REQUISITOS",
                false,
                contacto,
                SUGERENCIAS_BASE
        );
    }

    private ChatResponseDTO responderFallbackOIa(String consultaOriginal, String contacto) {
        if (aiProvider.estaDisponible()) {
            var respuestaIa = aiProvider.generarRespuestaContextual(
                    "Eres el asistente orientativo de UAI Global. Nunca apruebes postulaciones ni inventes cifras.",
                    consultaOriginal
            );
            if (respuestaIa.isPresent()) {
                return new ChatResponseDTO(respuestaIa.get(), "IA_CONTEXTUAL", false, contacto, SUGERENCIAS_BASE);
            }
        }
        return new ChatResponseDTO(
                "No encontre una respuesta exacta para tu consulta. Te derivo con la Direccion de Vinculacion "
                        + "Universidad-Empresa y Bolsa de Trabajo UAI: " + contacto + ".",
                "DERIVACION_CONTACTO",
                true,
                contacto,
                SUGERENCIAS_BASE
        );
    }

    private String normalizarSinTildes(String texto) {
        String nfd = Normalizer.normalize(texto, Normalizer.Form.NFD);
        return nfd.replaceAll("\\p{InCombiningDiacriticalMarks}+", "").toLowerCase(Locale.ROOT);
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
