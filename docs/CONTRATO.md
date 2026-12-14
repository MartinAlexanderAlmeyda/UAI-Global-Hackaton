# CONTRATO TÉCNICO Y ARQUITECTÓNICO — UAI GLOBAL (v1.0.0)

> **Proyecto:** UAI Global — *Movilidad a un Clic*  
> **Institución:** Dirección de Vinculación Universidad-Empresa y Bolsa de Trabajo — Universidad Autónoma de Ica (UAI) (Sedes: Chincha, Ica y Huacho)  
> **Competencia:** 1.er Hackathon de Sistemas UAI 2026 — Categoría **CODE JUNIOR**  
> **Stack Oficial:** Java 21 LTS · Spring Boot 3.4.3 · Thymeleaf + Bootstrap 5 + Chart.js · Spring Security 6 · Spring Data JPA · Flyway · PostgreSQL (Supabase) + H2 (`MODE=PostgreSQL`) · JUnit 5 / Mockito · Docker + Render + GitHub Actions  
> **Paquete Base:** `com.uai.global`  
> **Estado del Contrato:** `CONGELADO v1.0.0` (Solo cambios **ADITIVOS** permitidos tras publicación).

---

## 1. Requisitos Funcionales (RF-01 a RF-15) y No Funcionales (RNF)

### 1.1 Requisitos Funcionales (Mapeo 1 a 1 con los 15 Módulos)

| ID | Módulo | Ruta Principal | Descripción Funcional Obligatoria |
|---|---|---|---|
| **RF-01** | **M01. Portal Institucional** | `/` | Mostrar presentación institucional UAI Global, beneficios del convenio (pago de pensión UAI), resumen en vivo de convenios activos y países desde BD, convocatorias destacadas, fechas próximas (Marzo/Junio), FAQ, anuncios y contacto oficial de Vinculación. |
| **RF-02** | **M02. Usuarios, Autenticación y Perfiles** | `/login`, `/registro`, `/perfil` | Registro de estudiantes, inicio/cierre de sesión con Spring Security (`BCrypt`), gestión de perfil académico (código de estudiante, facultad, carrera, ciclo actual, promedio ponderado, créditos, nivel de inglés, sede Chincha/Ica/Huacho) y roles `ESTUDIANTE`, `COORDINADOR`, `ADMIN`. |
| **RF-03** | **M03. Gestión de Convenios Académicos** | `/convenios`, `/api/convenios` | Catálogo de convenios nacionales (UNSLG, UCH, UTEA, universidades del norte del Perú) e internacionales (8+ países: El Salvador, México, Colombia, Ecuador, Chile, Paraguay, Brasil, España) con estado `ACTIVO`, `INACTIVO`, `VENCIDO` y filtros por país, alcance, universidad, carrera, COIL y Doble Titulación. |
| **RF-04** | **M04. Convocatorias y Oportunidades** | `/convocatorias`, `/api/convocatorias` | Publicación y exploración de convocatorias de periodos semestrales **Marzo** y **Junio** con filtros por país, carrera, modalidad (`PRESENCIAL`, `COIL`, `POSGRADO`, `DOBLE_TITULACION`) y estado (`ABIERTA`, `PROXIMA_A_VENCER`, `CERRADA`), mostrando vacantes, requisitos y fechas límite. |
| **RF-05** | **M05. Notificaciones y Alertas Automáticas** | `/notificaciones`, `/api/notificaciones` | Generación y lectura de alertas por convocatorias próximas a vencer, nuevas convocatorias, documentos pendientes en expediente y cambios de estado de postulación, con marcado individual o masivo como leídas. |
| **RF-06** | **M06. Calculadora Integral de Movilidad** | `/calculadora`, `/api/calculadora/**` | Cálculo orientativo de costos de viaje (pasajes, alojamiento, alimentación, transporte local, seguro internacional, visa, otros gastos × meses), aplicación de regla COIL (= 0), cálculo de ahorro académico UAI vs. pensión de destino (7x-8x), comparador entre destinos y persistencia de estimaciones del usuario. |
| **RF-07** | **M07. Perfil Académico y Evaluación de Elegibilidad** | `/elegibilidad`, `/api/elegibilidad/evaluar` | Evaluación automática del perfil del estudiante (carrera, ciclo >= 6, promedio, créditos, inglés, presupuesto disponible) contra convocatorias vigentes, detallando requisitos cumplidos vs. pendientes, recomendando COIL si falta presupuesto y generando un ranking multicriterio `O(n log n)`. |
| **RF-08** | **M08. Postulaciones y Seguimiento** | `/postulaciones`, `/api/postulaciones/**` | Creación de postulaciones con código único (`POST-2026-XXXX`), trazabilidad completa de los 7 estados (`BORRADOR`, `ENVIADA`, `EN_REVISION`, `OBSERVADA`, `SUBSANADA`, `APROBADA`, `RECHAZADA`), observaciones del coordinador, respuesta de subsanación y criterios objetivos de desempate. |
| **RF-09** | **M09. Expediente Digital** | `/expediente`, `/api/expediente/**` | Carga segura de documentos académicos/personales/certificados (metadatos + archivo físico con `Path.of(...)` multiplataforma), descarga de formatos institucionales, validación de documentos (`PENDIENTE`, `VALIDADO`, `OBSERVADO`) y control estricto de acceso por dueño/coordinador/admin. |
| **RF-10** | **M10. Doble Titulación y Homologación Académica** | `/homologacion`, `/api/homologacion/**` | Exploración de programas de Pregrado, Posgrado y Doble Titulación, simulador y registro de solicitudes de homologación aplicando obligatoriamente la regla `>= 70.0%` de equivalencia entre cursos UAI y destino, con diagnóstico orientativo y seguimiento. |
| **RF-11** | **M11. Gestión de Programas y Destinos** | `/destinos`, `/api/destinos/**` | Catálogo estructurado de destinos y programas por país, universidad, modalidad, duración, nivel de idioma, tipo de alojamiento y costos referenciales, con comparador lado a lado. |
| **RF-12** | **M12. Panel Administrativo y Gestión Institucional** | `/admin`, `/api/admin/**` | Tablero de control para `COORDINADOR` y `ADMIN`: CRUD de convenios, convocatorias, destinos y anuncios/parámetros institucionales, bandeja de revisión de postulaciones y administración de roles de usuarios (`ADMIN`). |
| **RF-13** | **M13. Estadísticas e Indicadores Institucionales** | `/estadisticas`, `/api/estadisticas/**` | Cálculo de KPIs **100% en tiempo real desde la BD** (cero cifras inventadas): convenios activos y por país, convocatorias por vencer, postulaciones por estado, participación por carrera y sede (Chincha/Ica/Huacho), destinos más solicitados, gráficos Chart.js y exportación CSV. |
| **RF-14** | **M14. Chatbot de Orientación Académica** | `POST /api/chat` + Widget flotante | Asistente determinístico en Java conectado a los `@Service` reales (con interfaz `ChatbotAiProvider` lista para Spring AI opcional sin bloquear compilación) que consulta convenios, convocatorias, costos, requisitos y homologación; **NUNCA** aprueba ni modifica expedientes, y deriva al contacto institucional cuando no puede resolver la consulta. |
| **RF-15** | **M15. Configuración, Auditoría y Monitoreo** | `/auditoria`, `/api/health`, `/actuator/health` | Gestión de parámetros institucionales (`ParametroSistema`), bitácora automática (`AuditoriaLog`) de operaciones críticas (login, creación/revisión de postulaciones, CRUD administrativo, exportación CSV) y endpoint de salud de base de datos y aplicación. |

### 1.2 Requisitos No Funcionales (Alineados a Rúbrica CODE JUNIOR)

| ID | Categoría | Requisito Medible |
|---|---|---|
| **RNF-01** | **Portabilidad Windows + macOS** | Cero rutas absolutas en código; uso obligatorio de `/` o `Path.of(...)`, codificación `UTF-8`, `.gitattributes` con `eol=lf` para código/SQL/scripts Unix y Maven Wrapper (`mvnw` / `mvnw.cmd`). |
| **RNF-02** | **Calidad Algorítmica (Rúbrica Code Junior)** | Todos los algoritmos en `service/` (evaluación de elegibilidad, ranking multicriterio `O(n log n)`, desempate de postulaciones, calculadora, filtros con `Streams`/`Map` y motor del chatbot) deben documentar explícitamente su complejidad temporal y espacial en Big-O. |
| **RNF-03** | **Persistencia Dual y Resiliencia** | SQL estándar en Flyway (`V1__init_schema.sql`, `V2__seed_data.sql`) 100% compatible con **PostgreSQL (Supabase)** y **H2 (`MODE=PostgreSQL`)** para garantizar demostración offline/local sin fallos y despliegue cloud en Render. |
| **RNF-04** | **Seguridad y Privacidad** | Autenticación con `BCrypt`, control de acceso por roles (RBAC), protección CSRF en formularios web, cero credenciales hardcodeadas en Git (`.env` bloqueado en `.gitignore`) y aislamiento de expedientes digitales. |
| **RNF-05** | **Veracidad de Datos** | Cero KPIs o estadísticas hardcodeadas; todo indicador nace de agregaciones reales sobre PostgreSQL/H2. |
| **RNF-06** | **Usabilidad y Diseño Responsive** | Interfaz responsive con Bootstrap 5 + Thymeleaf y visualizaciones interactivas con Chart.js, accesible desde escritorio y móvil. |
| **RNF-07** | **Pruebas y CI/CD** | Cobertura de pruebas unitarias e integración con JUnit 5 + Mockito + MockMvc ejecutadas automáticamente en GitHub Actions (`.github/workflows/ci.yml`), más colección Postman en `docs/postman_collection.json`. |

---

## 2. Reglas de Negocio, Fórmulas y Algoritmos (Big-O)

### 2.1 Reglas de Elegibilidad Académica
1. **Pregrado:** Ciclo académico comprendido entre **6.º y 10.º ciclo** (`6 <= cicloActual <= 10`). Aplica a todas las carreras de las sedes **Chincha, Ica y Huacho**.
2. **Modalidades Adicionales:**
   - **COIL (Collaborative Online International Learning):** Intercambio virtual colaborativo con certificación internacional. **Costo de viaje = USD 0.00**. Recomendado automáticamente cuando el presupuesto del estudiante es inferior al costo presencial estimado.
   - **Posgrado:** Programas orientados a maestrías/especializaciones según convenio.
   - **Doble Titulación:** Programas con reconocimiento dual de créditos y grado.
3. **Homologación Académica (Regla del 70%):**
   $$\text{PorcentajeHomologacion} = \left(\frac{\text{cursosEquivalentes}}{\text{totalCursosUai}}\right) \times 100 \ge 70.0\%$$
   Si es `< 70.0%`, el diagnóstico orientativo advierte riesgo de pérdida de ciclo académico y sugiere revisar cursos alternativos o modalidad COIL.
4. **Periodos Semestrales de Viaje:** `MARZO` y `JUNIO`.
5. **Ciclo de Vida de Postulación (7 Estados):**
   - `BORRADOR` -> `ENVIADA`
   - `ENVIADA` -> `EN_REVISION`
   - `EN_REVISION` -> `OBSERVADA` | `APROBADA` | `RECHAZADA`
   - `OBSERVADA` -> `SUBSANADA` | `RECHAZADA`
   - `SUBSANADA` -> `EN_REVISION` | `APROBADA` | `RECHAZADA`
   - `APROBADA` y `RECHAZADA` son estados finales.

### 2.2 Fórmulas Financieras (Moneda Estándar: USD — Resultado Orientativo)
- **Regla del Convenio UAI:** El estudiante continúa pagando su pensión normal en la UAI (NO paga la pensión de la universidad de destino, normalmente 7x-8x superior), pero SÍ asume los gastos logísticos y de manutención del viaje.
- **Costos Fijos:**
  $$\text{CostosFijos} = \text{pasajes} + \text{visa} + \text{seguroInternacional} + \text{otrosGastos}$$
- **Costos Mensuales Totales:**
  $$\text{CostosMensualesTotal} = (\text{alojamientoMensual} + \text{alimentacionMensual} + \text{transporteLocalMensual}) \times \text{meses}$$
- **Costo Total del Viaje:**
  - Si `modalidad == COIL`: $\text{CostoTotalViaje} = 0.00$
  - En otras modalidades: $\text{CostoTotalViaje} = \text{CostosFijos} + \text{CostosMensualesTotal}$
- **Ahorro Académico por Convenio:**
  $$\text{AhorroAcademicoConvenio} = \max\left(0,\; (\text{pensionDestinoMensual} - \text{pensionUaiMensual}) \times \text{meses}\right)$$
- **Aviso Obligatorio:** Todo resultado muestra la nota: *"Estimación orientativa referencial en USD. No constituye cotización garantizada ni compromiso financiero institucional."*

### 2.3 Criterios de Ranking y Desempate en Vacantes (`O(n log n)`)
- **Ranking de Elegibilidad (`ElegibilidadService`):** Evalúa las `n` convocatorias activas en `O(n)` asignando un puntaje ponderado (cumplimiento de ciclo, carrera, promedio, créditos, idioma, presupuesto y afinidad de modalidad) y ordena mediante `Comparator` en `O(n log n)`.
- **Orden de Mérito / Desempate de Postulaciones (`PostulacionService`):** Para asignar vacantes limitadas, se ordenan los postulantes en `O(n log n)` con la siguiente prioridad determinística:
  1. Mayor `porcentajeHomologacionEstimado` (DESC)
  2. Mayor `promedioAlPostular` (DESC)
  3. Mayor `cicloAlPostular` (DESC)
  4. Menor `fechaEnvio` / orden de registro (ASC)

### 2.4 Salvaguardas del Chatbot (M14)
- Consulta datos **reales** en tiempo real inyectando `ConvenioService`, `ConvocatoriaService`, `CalculadoraService`, `DestinoService` y `AuditoriaService` (parámetros de contacto).
- **Prohibición estricta:** Nunca invoca métodos de escritura sobre `PostulacionService` ni `ExpedienteService`; nunca aprueba ni rechaza solicitudes.
- Cuando la intención no coincide o requiere evaluación oficial vinculante, retorna `derivadoAContacto = true` con el correo y teléfono oficial de la Dirección de Vinculación UAI.

---

## 3. Diagrama de Clases UML Completo (Mermaid)

```mermaid
classDiagram
    direction TB

    %% ================= ENUMS (com.uai.global.model) =================
    class Rol {
        <<enumeration>>
        ESTUDIANTE
        COORDINADOR
        ADMIN
    }
    class Sede {
        <<enumeration>>
        CHINCHA
        ICA
        HUACHO
    }
    class AlcanceConvenio {
        <<enumeration>>
        NACIONAL
        INTERNACIONAL
    }
    class EstadoConvenio {
        <<enumeration>>
        ACTIVO
        INACTIVO
        VENCIDO
    }
    class Modalidad {
        <<enumeration>>
        PRESENCIAL
        COIL
        POSGRADO
        DOBLE_TITULACION
    }
    class PeriodoSemestral {
        <<enumeration>>
        MARZO
        JUNIO
    }
    class EstadoConvocatoria {
        <<enumeration>>
        ABIERTA
        PROXIMA_A_VENCER
        CERRADA
    }
    class EstadoPostulacion {
        <<enumeration>>
        BORRADOR
        ENVIADA
        EN_REVISION
        OBSERVADA
        SUBSANADA
        APROBADA
        RECHAZADA
    }
    class EstadoDocumento {
        <<enumeration>>
        PENDIENTE
        VALIDADO
        OBSERVADO
    }
    class NivelIngles {
        <<enumeration>>
        NINGUNO
        A1
        A2
        B1
        B2
        C1
        -int nivelOrden
        +getNivelOrden() int
        +cumpleMinimo(NivelIngles minimo) boolean
    }

    %% ================= ENTIDADES JPA (com.uai.global.model) =================
    class Usuario {
        -Long id
        -String codigoEstudiante
        -String nombres
        -String apellidos
        -String email
        -String passwordHash
        -Rol rol
        -Sede sede
        -String facultad
        -String carrera
        -Integer cicloActual
        -BigDecimal promedioPonderado
        -Integer creditosAprobados
        -NivelIngles nivelIngles
        -String telefono
        -Boolean activo
        -LocalDateTime fechaRegistro
        +getNombreCompleto() String
    }

    class Convenio {
        -Long id
        -String codigo
        -String universidadSocia
        -String pais
        -String ciudad
        -AlcanceConvenio alcance
        -EstadoConvenio estado
        -String carrerasAplicables
        -String modalidadesPermitidas
        -Boolean permiteDobleTitulacion
        -Boolean permiteCoil
        -LocalDate fechaInicio
        -LocalDate fechaFin
        -String beneficios
        -String descripcion
        -String sitioWeb
        -String contactoInstitucional
        -LocalDateTime creadoEn
    }

    class DestinoPrograma {
        -Long id
        -Convenio convenio
        -String nombrePrograma
        -String pais
        -String ciudad
        -Modalidad modalidad
        -Integer duracionMeses
        -String idiomaRequerido
        -NivelIngles nivelInglesMinimo
        -BigDecimal pensionUaiMensual
        -BigDecimal pensionDestinoMensual
        -BigDecimal costoPasajesRef
        -BigDecimal costoAlojamientoMensualRef
        -BigDecimal costoAlimentacionMensualRef
        -BigDecimal costoTransporteMensualRef
        -BigDecimal costoSeguroRef
        -BigDecimal costoVisaRef
        -BigDecimal costoOtrosRef
        -String tipoAlojamiento
        -String descripcionAcademica
        -Boolean activo
    }

    class Convocatoria {
        -Long id
        -String codigo
        -String titulo
        -Convenio convenio
        -DestinoPrograma destinoPrograma
        -Modalidad modalidad
        -PeriodoSemestral periodoSemestral
        -Integer anio
        -String carrerasElegibles
        -Integer cicloMinimo
        -BigDecimal promedioMinimo
        -Integer creditosMinimos
        -NivelIngles nivelInglesMinimo
        -BigDecimal porcentajeHomologacionMinimo
        -Integer vacantesTotales
        -Integer vacantesDisponibles
        -LocalDate fechaApertura
        -LocalDate fechaCierre
        -EstadoConvocatoria estado
        -String requisitosTexto
        -String documentosRequeridos
        -Boolean destacada
        -LocalDateTime creadoEn
    }

    class EstimacionPresupuesto {
        -Long id
        -Usuario usuario
        -DestinoPrograma destinoPrograma
        -String pais
        -String ciudad
        -Modalidad modalidad
        -Integer meses
        -BigDecimal pasajes
        -BigDecimal alojamientoMensual
        -BigDecimal alimentacionMensual
        -BigDecimal transporteLocalMensual
        -BigDecimal seguroInternacional
        -BigDecimal visa
        -BigDecimal otrosGastos
        -BigDecimal pensionUaiMensual
        -BigDecimal pensionDestinoMensual
        -BigDecimal costoTotalViaje
        -BigDecimal ahorroAcademicoConvenio
        -LocalDateTime fechaCalculo
    }

    class Postulacion {
        -Long id
        -String codigoPostulacion
        -Usuario estudiante
        -Convocatoria convocatoria
        -EstadoPostulacion estado
        -BigDecimal promedioAlPostular
        -Integer cicloAlPostular
        -BigDecimal porcentajeHomologacionEstimado
        -String cartaMotivacion
        -String observacionesCoordinador
        -String respuestaSubsanacion
        -Usuario evaluador
        -LocalDateTime fechaCreacion
        -LocalDateTime fechaEnvio
        -LocalDateTime fechaActualizacion
    }

    class DocumentoExpediente {
        -Long id
        -Postulacion postulacion
        -Usuario estudiante
        -String tipoDocumento
        -String nombreArchivo
        -String rutaArchivo
        -String tipoMime
        -Long tamanoBytes
        -EstadoDocumento estado
        -String observacionValidacion
        -LocalDateTime fechaSubida
        -LocalDateTime fechaValidacion
    }

    class SolicitudHomologacion {
        -Long id
        -String codigoSolicitud
        -Usuario estudiante
        -Convenio convenio
        -Postulacion postulacion
        -Modalidad modalidad
        -String carreraUai
        -String programaDestino
        -Integer totalCursosUai
        -Integer cursosEquivalentes
        -BigDecimal porcentajeHomologacion
        -Boolean cumpleMinimo70
        -String detalleEquivalenciasJson
        -EstadoPostulacion estado
        -String observacionAcademica
        -LocalDateTime fechaSolicitud
        -LocalDateTime fechaEvaluacion
    }

    class Notificacion {
        -Long id
        -Usuario usuario
        -String titulo
        -String mensaje
        -String tipo
        -String enlaceDestino
        -Boolean leida
        -LocalDateTime fechaCreacion
    }

    class AuditoriaLog {
        -Long id
        -String usuarioEmail
        -String rolUsuario
        -String accion
        -String entidad
        -String entidadId
        -String detalle
        -String ipOrigen
        -LocalDateTime fechaEvento
    }

    class ParametroSistema {
        -Long id
        -String clave
        -String valor
        -String descripcion
        -String categoria
        -LocalDateTime actualizadoEn
    }

    %% ================= DTOs / RECORDS (com.uai.global.dto) =================
    class PortalResumenDTO {
        <<record>>
        +long totalConveniosActivos
        +long totalPaises
        +long convocatoriasAbiertas
        +long totalPostulaciones
        +String anuncioInstitucional
        +String correoContacto
        +String telefonoContacto
    }
    class RegistroUsuarioDTO {
        <<record>>
        +String codigoEstudiante
        +String nombres
        +String apellidos
        +String email
        +String password
        +Sede sede
        +String facultad
        +String carrera
        +Integer cicloActual
        +BigDecimal promedioPonderado
        +Integer creditosAprobados
        +NivelIngles nivelIngles
        +String telefono
    }
    class FiltroConvenioDTO {
        <<record>>
        +String texto
        +String pais
        +AlcanceConvenio alcance
        +EstadoConvenio estado
        +String carrera
        +Boolean soloCoil
        +Boolean soloDobleTitulacion
    }
    class FiltroConvocatoriaDTO {
        <<record>>
        +String pais
        +String carrera
        +Modalidad modalidad
        +PeriodoSemestral periodo
        +EstadoConvocatoria estado
    }
    class CalculoPresupuestoRequestDTO {
        <<record>>
        +Long destinoProgramaId
        +String pais
        +String ciudad
        +Modalidad modalidad
        +Integer meses
        +BigDecimal pasajes
        +BigDecimal alojamientoMensual
        +BigDecimal alimentacionMensual
        +BigDecimal transporteLocalMensual
        +BigDecimal seguroInternacional
        +BigDecimal visa
        +BigDecimal otrosGastos
        +BigDecimal pensionUaiMensual
        +BigDecimal pensionDestinoMensual
    }
    class CalculoPresupuestoResponseDTO {
        <<record>>
        +String pais
        +String ciudad
        +Modalidad modalidad
        +Integer meses
        +BigDecimal costosFijos
        +BigDecimal costosMensualesTotal
        +BigDecimal costoTotalViaje
        +BigDecimal inversionUaiTotal
        +BigDecimal costoSinConvenioDestino
        +BigDecimal ahorroAcademicoConvenio
        +String notaOrientativa
        +boolean recomiendaCoil
    }
    class ComparacionDestinoDTO {
        <<record>>
        +Long destinoId
        +String universidad
        +String pais
        +String ciudad
        +Modalidad modalidad
        +Integer duracionMeses
        +BigDecimal costoTotalViajeEstimado
        +BigDecimal ahorroAcademicoEstimado
        +NivelIngles nivelInglesMinimo
        +String tipoAlojamiento
    }
    class EvaluacionElegibilidadRequestDTO {
        <<record>>
        +String carrera
        +Integer cicloActual
        +BigDecimal promedioPonderado
        +Integer creditosAprobados
        +NivelIngles nivelIngles
        +BigDecimal presupuestoDisponibleUsd
        +Modalidad modalidadPreferida
    }
    class OportunidadRankeadaDTO {
        <<record>>
        +Long convocatoriaId
        +String codigoConvocatoria
        +String titulo
        +String universidad
        +String pais
        +Modalidad modalidad
        +boolean elegible
        +double puntajeCompatibilidad
        +BigDecimal porcentajeHomologacionRef
        +BigDecimal costoEstimadoUsd
        +List~String~ requisitosCumplidos
        +List~String~ requisitosPendientes
        +String recomendacion
    }
    class EvaluacionElegibilidadResponseDTO {
        <<record>>
        +boolean cumpleReglaBasePregrado
        +boolean recomiendaCoilPorPresupuesto
        +String resumenDiagnostico
        +List~OportunidadRankeadaDTO~ oportunidadesRankeadas
    }
    class PostulacionRequestDTO {
        <<record>>
        +Long convocatoriaId
        +BigDecimal porcentajeHomologacionEstimado
        +String cartaMotivacion
    }
    class RevisionPostulacionDTO {
        <<record>>
        +EstadoPostulacion nuevoEstado
        +String observaciones
    }
    class HomologacionRequestDTO {
        <<record>>
        +Long convenioId
        +Long postulacionId
        +Modalidad modalidad
        +String carreraUai
        +String programaDestino
        +Integer totalCursosUai
        +Integer cursosEquivalentes
        +String detalleEquivalenciasJson
    }
    class HomologacionResultadoDTO {
        <<record>>
        +BigDecimal porcentajeHomologacion
        +boolean cumpleMinimo70
        +String diagnosticoOrientativo
    }
    class EstadisticasInstitucionalesDTO {
        <<record>>
        +long conveniosActivos
        +long conveniosInternacionales
        +long conveniosNacionales
        +long convocatoriasAbiertas
        +long convocatoriasProximasAVencer
        +long totalPostulaciones
        +long postulacionesAprobadas
        +long postulacionesRechazadas
        +long postulacionesEnProceso
        +Map~String,Long~ conveniosPorPais
        +Map~String,Long~ postulacionesPorEstado
        +Map~String,Long~ participacionPorCarrera
        +Map~String,Long~ participacionPorSede
        +Map~String,Long~ destinosTop
    }
    class ChatRequestDTO {
        <<record>>
        +String mensaje
        +String contextoUsuarioEmail
    }
    class ChatResponseDTO {
        <<record>>
        +String respuesta
        +String intencionDetectada
        +boolean derivadoAContacto
        +String contactoInstitucional
        +List~String~ sugerenciasRapidas
    }
    class HealthStatusDTO {
        <<record>>
        +String status
        +String appName
        +String version
        +String database
        +LocalDateTime timestamp
    }

    %% ================= REPOSITORIES (com.uai.global.repository) =================
    class UsuarioRepository {
        <<interface>>
        +findByEmailIgnoreCase(String email) Optional~Usuario~
        +existsByEmailIgnoreCase(String email) boolean
        +findByRol(Rol rol) List~Usuario~
        +findBySede(Sede sede) List~Usuario~
    }
    class ConvenioRepository {
        <<interface>>
        +findByEstado(EstadoConvenio estado) List~Convenio~
        +findByAlcance(AlcanceConvenio alcance) List~Convenio~
        +findByPaisIgnoreCase(String pais) List~Convenio~
        +countByEstado(EstadoConvenio estado) long
        +countByEstadoAndAlcance(EstadoConvenio estado, AlcanceConvenio alcance) long
    }
    class DestinoProgramaRepository {
        <<interface>>
        +findByActivoTrue() List~DestinoPrograma~
        +findByConvenioId(Long convenioId) List~DestinoPrograma~
        +findByModalidadAndActivoTrue(Modalidad modalidad) List~DestinoPrograma~
        +findByPaisIgnoreCaseAndActivoTrue(String pais) List~DestinoPrograma~
    }
    class ConvocatoriaRepository {
        <<interface>>
        +findByEstadoIn(Collection~EstadoConvocatoria~ estados) List~Convocatoria~
        +findByDestacadaTrueOrderByFechaCierreAsc() List~Convocatoria~
        +findByPeriodoSemestralAndAnio(PeriodoSemestral periodo, Integer anio) List~Convocatoria~
        +countByEstado(EstadoConvocatoria estado) long
    }
    class EstimacionPresupuestoRepository {
        <<interface>>
        +findByUsuarioIdOrderByFechaCalculoDesc(Long usuarioId) List~EstimacionPresupuesto~
    }
    class PostulacionRepository {
        <<interface>>
        +findByEstudianteIdOrderByFechaCreacionDesc(Long estudianteId) List~Postulacion~
        +findByConvocatoriaId(Long convocatoriaId) List~Postulacion~
        +findByEstado(EstadoPostulacion estado) List~Postulacion~
        +findByCodigoPostulacion(String codigo) Optional~Postulacion~
        +existsByEstudianteIdAndConvocatoriaId(Long estudianteId, Long convocatoriaId) boolean
        +countByEstado(EstadoPostulacion estado) long
    }
    class DocumentoExpedienteRepository {
        <<interface>>
        +findByPostulacionIdOrderByFechaSubidaDesc(Long postulacionId) List~DocumentoExpediente~
        +findByEstudianteIdOrderByFechaSubidaDesc(Long estudianteId) List~DocumentoExpediente~
        +countByPostulacionIdAndEstado(Long postulacionId, EstadoDocumento estado) long
    }
    class SolicitudHomologacionRepository {
        <<interface>>
        +findByEstudianteIdOrderByFechaSolicitudDesc(Long estudianteId) List~SolicitudHomologacion~
        +findByConvenioId(Long convenioId) List~SolicitudHomologacion~
    }
    class NotificacionRepository {
        <<interface>>
        +findByUsuarioIdOrderByFechaCreacionDesc(Long usuarioId) List~Notificacion~
        +findByUsuarioIdAndLeidaFalseOrderByFechaCreacionDesc(Long usuarioId) List~Notificacion~
        +countByUsuarioIdAndLeidaFalse(Long usuarioId) long
    }
    class AuditoriaLogRepository {
        <<interface>>
        +findTop100ByOrderByFechaEventoDesc() List~AuditoriaLog~
        +findByUsuarioEmailIgnoreCaseOrderByFechaEventoDesc(String email) List~AuditoriaLog~
    }
    class ParametroSistemaRepository {
        <<interface>>
        +findByClave(String clave) Optional~ParametroSistema~
        +findByCategoria(String categoria) List~ParametroSistema~
    }

    %% ================= VALIDATOR (com.uai.global.validator) =================
    class MovilidadValidator {
        +esCicloElegiblePregrado(Integer ciclo) boolean
        +cumpleHomologacionMinima(BigDecimal porcentaje) boolean
        +esTransicionEstadoValida(EstadoPostulacion actual, EstadoPostulacion destino) boolean
        +validarRequisitosPostulacion(Usuario estudiante, Convocatoria convocatoria) List~String~
        +validarDatosCalculadora(CalculoPresupuestoRequestDTO request) void
        +validarArchivoExpediente(String nombreArchivo, String tipoMime, long tamanoBytes) void
    }

    %% ================= SERVICES (com.uai.global.service) =================
    class PortalService {
        +obtenerResumenPortal() PortalResumenDTO
        +obtenerConvocatoriasDestacadas() List~Convocatoria~
        +obtenerFechasProximas() List~Convocatoria~
    }
    class UsuarioService {
        +registrarEstudiante(RegistroUsuarioDTO dto) Usuario
        +buscarPorEmail(String email) Optional~Usuario~
        +obtenerPorId(Long id) Usuario
        +actualizarPerfil(String email, Usuario datosActualizados) Usuario
        +cambiarRol(Long usuarioId, Rol nuevoRol, String actorEmail) Usuario
        +listarTodos() List~Usuario~
    }
    class ConvenioService {
        +listarTodos() List~Convenio~
        +listarActivos() List~Convenio~
        +filtrarConvenios(FiltroConvenioDTO filtro) List~Convenio~
        +obtenerPorId(Long id) Convenio
        +guardarConvenio(Convenio convenio, String actorEmail) Convenio
        +cambiarEstado(Long id, EstadoConvenio nuevoEstado, String actorEmail) Convenio
        +listarPaisesDisponibles() List~String~
    }
    class ConvocatoriaService {
        +listarTodas() List~Convocatoria~
        +listarVigentes() List~Convocatoria~
        +filtrarConvocatorias(FiltroConvocatoriaDTO filtro) List~Convocatoria~
        +obtenerProximasAVencer(int diasMargen) List~Convocatoria~
        +obtenerPorId(Long id) Convocatoria
        +guardarConvocatoria(Convocatoria convocatoria, String actorEmail) Convocatoria
    }
    class NotificacionService {
        +listarPorUsuario(String email) List~Notificacion~
        +contarNoLeidas(String email) long
        +crearNotificacion(Usuario usuario, String titulo, String mensaje, String tipo, String enlace) Notificacion
        +marcarComoLeida(Long notificacionId, String email) void
        +marcarTodasComoLeidas(String email) void
        +generarAlertasFechasLimite() int
    }
    class CalculadoraService {
        +calcularPresupuesto(CalculoPresupuestoRequestDTO request) CalculoPresupuestoResponseDTO
        +guardarEstimacion(String emailUsuario, CalculoPresupuestoRequestDTO request) EstimacionPresupuesto
        +listarEstimacionesUsuario(String emailUsuario) List~EstimacionPresupuesto~
        +compararDestinos(List~Long~ destinoIds) List~ComparacionDestinoDTO~
    }
    class ElegibilidadService {
        +evaluarPerfil(EvaluacionElegibilidadRequestDTO request) EvaluacionElegibilidadResponseDTO
        +evaluarUsuarioAutenticado(String emailUsuario, BigDecimal presupuestoUsd) EvaluacionElegibilidadResponseDTO
    }
    class PostulacionService {
        +crearPostulacion(String emailEstudiante, PostulacionRequestDTO request) Postulacion
        +enviarPostulacion(Long postulacionId, String emailEstudiante) Postulacion
        +subsanarPostulacion(Long postulacionId, String emailEstudiante, String respuesta) Postulacion
        +revisarPostulacion(Long postulacionId, String emailEvaluador, RevisionPostulacionDTO revision) Postulacion
        +listarPorEstudiante(String emailEstudiante) List~Postulacion~
        +listarTodas() List~Postulacion~
        +ordenarPorMeritoDesempate(Long convocatoriaId) List~Postulacion~
    }
    class ExpedienteService {
        +subirDocumento(Long postulacionId, String emailEstudiante, String tipoDocumento, MultipartFile archivo) DocumentoExpediente
        +listarDocumentosPorPostulacion(Long postulacionId, String emailSolicitante) List~DocumentoExpediente~
        +listarDocumentosPorEstudiante(String emailEstudiante) List~DocumentoExpediente~
        +validarDocumento(Long documentoId, EstadoDocumento nuevoEstado, String observacion, String emailEvaluador) DocumentoExpediente
    }
    class HomologacionService {
        +evaluarPorcentaje(int totalCursosUai, int cursosEquivalentes) HomologacionResultadoDTO
        +crearSolicitud(String emailEstudiante, HomologacionRequestDTO request) SolicitudHomologacion
        +listarPorEstudiante(String emailEstudiante) List~SolicitudHomologacion~
        +listarProgramasDobleTitulacion() List~DestinoPrograma~
    }
    class DestinoService {
        +listarDestinosActivos() List~DestinoPrograma~
        +filtrarDestinos(String pais, Modalidad modalidad) List~DestinoPrograma~
        +obtenerPorId(Long id) DestinoPrograma
        +guardarDestino(DestinoPrograma destino, String actorEmail) DestinoPrograma
    }
    class EstadisticaService {
        +obtenerEstadisticasInstitucionales() EstadisticasInstitucionalesDTO
        +exportarResumenCsv() String
    }
    class ChatbotAiProvider {
        <<interface>>
        +estaDisponible() boolean
        +generarRespuestaContextual(String promptSistema, String consultaUsuario) Optional~String~
    }
    class ChatbotService {
        +procesarConsulta(ChatRequestDTO request) ChatResponseDTO
    }
    class AuditoriaService {
        +registrarEvento(String email, String rol, String accion, String entidad, String entidadId, String detalle, String ip) AuditoriaLog
        +listarUltimosEventos() List~AuditoriaLog~
        +obtenerParametro(String clave, String valorPorDefecto) String
        +listarParametros() List~ParametroSistema~
        +actualizarParametro(String clave, String valor, String actorEmail) ParametroSistema
    }

    %% ================= CONTROLLERS (controller.web / controller.api) =================
    class PortalWebController {
        +inicio(Model model) String
        +login() String
        +registroForm(Model model) String
        +perfil(Authentication auth, Model model) String
    }
    class MovilidadWebController {
        +convenios(FiltroConvenioDTO filtro, Model model) String
        +convocatorias(FiltroConvocatoriaDTO filtro, Model model) String
        +destinos(String pais, Modalidad modalidad, Model model) String
        +calculadora(Model model) String
        +elegibilidad(Model model) String
        +postulaciones(Authentication auth, Model model) String
        +expediente(Authentication auth, Model model) String
        +homologacion(Authentication auth, Model model) String
        +notificaciones(Authentication auth, Model model) String
        +admin(Model model) String
        +estadisticas(Model model) String
        +auditoria(Model model) String
    }
    class HealthApiController {
        +health() HealthStatusDTO
    }
    class ChatbotApiController {
        +chat(ChatRequestDTO request) ChatResponseDTO
    }
    class CalculadoraApiController {
        +calcular(CalculoPresupuestoRequestDTO request) CalculoPresupuestoResponseDTO
        +comparar(List~Long~ destinoIds) List~ComparacionDestinoDTO~
    }
    class ElegibilidadApiController {
        +evaluar(EvaluacionElegibilidadRequestDTO request) EvaluacionElegibilidadResponseDTO
    }
    class MovilidadApiController {
        +listarConvenios(FiltroConvenioDTO filtro) List~Convenio~
        +listarConvocatorias(FiltroConvocatoriaDTO filtro) List~Convocatoria~
        +listarDestinos(String pais, Modalidad modalidad) List~DestinoPrograma~
        +obtenerEstadisticas() EstadisticasInstitucionalesDTO
        +exportarCsv() ResponseEntity~String~
        +crearPostulacion(PostulacionRequestDTO request, Authentication auth) Postulacion
        +evaluarHomologacion(int totalCursos, int equivalentes) HomologacionResultadoDTO
    }

    %% ================= RELACIONES DE DOMINIO Y CARDINALIDAD =================
    Usuario --> Rol
    Usuario --> Sede
    Usuario --> NivelIngles
    Convenio --> AlcanceConvenio
    Convenio --> EstadoConvenio
    Convenio "1" --> "0..*" DestinoPrograma : ofrece
    Convenio "1" --> "0..*" Convocatoria : respalda
    DestinoPrograma "0..1" <-- "0..*" Convocatoria : referencia
    DestinoPrograma --> Modalidad
    DestinoPrograma --> NivelIngles
    Convocatoria --> Modalidad
    Convocatoria --> PeriodoSemestral
    Convocatoria --> EstadoConvocatoria
    Usuario "1" --> "0..*" Postulacion : registra
    Convocatoria "1" --> "0..*" Postulacion : recibe
    Postulacion --> EstadoPostulacion
    Postulacion "1" --> "0..*" DocumentoExpediente : adjunta
    DocumentoExpediente --> EstadoDocumento
    Usuario "1" --> "0..*" EstimacionPresupuesto : guarda
    DestinoPrograma "0..1" <-- "0..*" EstimacionPresupuesto : estima
    Usuario "1" --> "0..*" SolicitudHomologacion : solicita
    Convenio "1" --> "0..*" SolicitudHomologacion : evaluaEn
    Postulacion "0..1" <-- "0..*" SolicitudHomologacion : vinculadaA
    Usuario "1" --> "0..*" Notificacion : recibe

    %% Dependencias de Arquitectura en Capas
    PortalWebController ..> PortalService
    PortalWebController ..> UsuarioService
    MovilidadWebController ..> ConvenioService
    MovilidadWebController ..> ConvocatoriaService
    MovilidadWebController ..> DestinoService
    MovilidadWebController ..> CalculadoraService
    MovilidadWebController ..> ElegibilidadService
    MovilidadWebController ..> PostulacionService
    MovilidadWebController ..> ExpedienteService
    MovilidadWebController ..> HomologacionService
    MovilidadWebController ..> NotificacionService
    MovilidadWebController ..> EstadisticaService
    MovilidadWebController ..> AuditoriaService
    ChatbotApiController ..> ChatbotService
    ChatbotService ..> ChatbotAiProvider
    CalculadoraApiController ..> CalculadoraService
    ElegibilidadApiController ..> ElegibilidadService
    MovilidadApiController ..> ConvenioService
    MovilidadApiController ..> ConvocatoriaService
    MovilidadApiController ..> DestinoService
    MovilidadApiController ..> EstadisticaService
    MovilidadApiController ..> PostulacionService
    MovilidadApiController ..> HomologacionService
    PostulacionService ..> MovilidadValidator
    ElegibilidadService ..> MovilidadValidator
    CalculadoraService ..> MovilidadValidator
    ExpedienteService ..> MovilidadValidator
    HomologacionService ..> MovilidadValidator
```

---

## 4. Diagrama Entidad-Relación (PostgreSQL / Flyway `V1__init_schema.sql`)

```mermaid
erDiagram
    USUARIOS ||--o{ POSTULACIONES : "estudiante_id"
    USUARIOS ||--o{ POSTULACIONES : "evaluador_id"
    USUARIOS ||--o{ DOCUMENTOS_EXPEDIENTE : "estudiante_id"
    USUARIOS ||--o{ ESTIMACIONES_PRESUPUESTO : "usuario_id"
    USUARIOS ||--o{ SOLICITUDES_HOMOLOGACION : "estudiante_id"
    USUARIOS ||--o{ NOTIFICACIONES : "usuario_id"
    CONVENIOS ||--o{ DESTINOS_PROGRAMA : "convenio_id"
    CONVENIOS ||--o{ CONVOCATORIAS : "convenio_id"
    CONVENIOS ||--o{ SOLICITUDES_HOMOLOGACION : "convenio_id"
    DESTINOS_PROGRAMA ||--o{ CONVOCATORIAS : "destino_programa_id"
    DESTINOS_PROGRAMA ||--o{ ESTIMACIONES_PRESUPUESTO : "destino_programa_id"
    CONVOCATORIAS ||--o{ POSTULACIONES : "convocatoria_id"
    POSTULACIONES ||--o{ DOCUMENTOS_EXPEDIENTE : "postulacion_id"
    POSTULACIONES ||--o{ SOLICITUDES_HOMOLOGACION : "postulacion_id"

    USUARIOS {
        BIGINT id PK
        VARCHAR codigo_estudiante UK
        VARCHAR nombres
        VARCHAR apellidos
        VARCHAR email UK
        VARCHAR password_hash
        VARCHAR rol
        VARCHAR sede
        VARCHAR facultad
        VARCHAR carrera
        INTEGER ciclo_actual
        NUMERIC promedio_ponderado
        INTEGER creditos_aprobados
        VARCHAR nivel_ingles
        VARCHAR telefono
        BOOLEAN activo
        TIMESTAMP fecha_registro
    }

    CONVENIOS {
        BIGINT id PK
        VARCHAR codigo UK
        VARCHAR universidad_socia
        VARCHAR pais
        VARCHAR ciudad
        VARCHAR alcance
        VARCHAR estado
        VARCHAR carreras_aplicables
        VARCHAR modalidades_permitidas
        BOOLEAN permite_doble_titulacion
        BOOLEAN permite_coil
        DATE fecha_inicio
        DATE fecha_fin
        TEXT beneficios
        TEXT descripcion
        VARCHAR sitio_web
        VARCHAR contacto_institucional
        TIMESTAMP creado_en
    }

    DESTINOS_PROGRAMA {
        BIGINT id PK
        BIGINT convenio_id FK
        VARCHAR nombre_programa
        VARCHAR pais
        VARCHAR ciudad
        VARCHAR modalidad
        INTEGER duracion_meses
        VARCHAR idioma_requerido
        VARCHAR nivel_ingles_minimo
        NUMERIC pension_uai_mensual
        NUMERIC pension_destino_mensual
        NUMERIC costo_pasajes_ref
        NUMERIC costo_alojamiento_mensual_ref
        NUMERIC costo_alimentacion_mensual_ref
        NUMERIC costo_transporte_mensual_ref
        NUMERIC costo_seguro_ref
        NUMERIC costo_visa_ref
        NUMERIC costo_otros_ref
        VARCHAR tipo_alojamiento
        TEXT descripcion_academica
        BOOLEAN activo
    }

    CONVOCATORIAS {
        BIGINT id PK
        VARCHAR codigo UK
        VARCHAR titulo
        BIGINT convenio_id FK
        BIGINT destino_programa_id FK
        VARCHAR modalidad
        VARCHAR periodo_semestral
        INTEGER anio
        VARCHAR carreras_elegibles
        INTEGER ciclo_minimo
        NUMERIC promedio_minimo
        INTEGER creditos_minimos
        VARCHAR nivel_ingles_minimo
        NUMERIC porcentaje_homologacion_minimo
        INTEGER vacantes_totales
        INTEGER vacantes_disponibles
        DATE fecha_apertura
        DATE fecha_cierre
        VARCHAR estado
        TEXT requisitos_texto
        TEXT documentos_requeridos
        BOOLEAN destacada
        TIMESTAMP creado_en
    }

    ESTIMACIONES_PRESUPUESTO {
        BIGINT id PK
        BIGINT usuario_id FK
        BIGINT destino_programa_id FK
        VARCHAR pais
        VARCHAR ciudad
        VARCHAR modalidad
        INTEGER meses
        NUMERIC pasajes
        NUMERIC alojamiento_mensual
        NUMERIC alimentacion_mensual
        NUMERIC transporte_local_mensual
        NUMERIC seguro_internacional
        NUMERIC visa
        NUMERIC otros_gastos
        NUMERIC pension_uai_mensual
        NUMERIC pension_destino_mensual
        NUMERIC costo_total_viaje
        NUMERIC ahorro_academico_convenio
        TIMESTAMP fecha_calculo
    }

    POSTULACIONES {
        BIGINT id PK
        VARCHAR codigo_postulacion UK
        BIGINT estudiante_id FK
        BIGINT convocatoria_id FK
        VARCHAR estado
        NUMERIC promedio_al_postular
        INTEGER ciclo_al_postular
        NUMERIC porcentaje_homologacion_estimado
        TEXT carta_motivacion
        TEXT observaciones_coordinador
        TEXT respuesta_subsanacion
        BIGINT evaluador_id FK
        TIMESTAMP fecha_creacion
        TIMESTAMP fecha_envio
        TIMESTAMP fecha_actualizacion
    }

    DOCUMENTOS_EXPEDIENTE {
        BIGINT id PK
        BIGINT postulacion_id FK
        BIGINT estudiante_id FK
        VARCHAR tipo_documento
        VARCHAR nombre_archivo
        VARCHAR ruta_archivo
        VARCHAR tipo_mime
        BIGINT tamano_bytes
        VARCHAR estado
        TEXT observacion_validacion
        TIMESTAMP fecha_subida
        TIMESTAMP fecha_validacion
    }

    SOLICITUDES_HOMOLOGACION {
        BIGINT id PK
        VARCHAR codigo_solicitud UK
        BIGINT estudiante_id FK
        BIGINT convenio_id FK
        BIGINT postulacion_id FK
        VARCHAR modalidad
        VARCHAR carrera_uai
        VARCHAR programa_destino
        INTEGER total_cursos_uai
        INTEGER cursos_equivalentes
        NUMERIC porcentaje_homologacion
        BOOLEAN cumple_minimo_70
        TEXT detalle_equivalencias_json
        VARCHAR estado
        TEXT observacion_academica
        TIMESTAMP fecha_solicitud
        TIMESTAMP fecha_evaluacion
    }

    NOTIFICACIONES {
        BIGINT id PK
        BIGINT usuario_id FK
        VARCHAR titulo
        TEXT mensaje
        VARCHAR tipo
        VARCHAR enlace_destino
        BOOLEAN leida
        TIMESTAMP fecha_creacion
    }

    AUDITORIA_LOGS {
        BIGINT id PK
        VARCHAR usuario_email
        VARCHAR rol_usuario
        VARCHAR accion
        VARCHAR entidad
        VARCHAR entidad_id
        TEXT detalle
        VARCHAR ip_origen
        TIMESTAMP fecha_evento
    }

    PARAMETROS_SISTEMA {
        BIGINT id PK
        VARCHAR clave UK
        TEXT valor
        VARCHAR descripcion
        VARCHAR categoria
        TIMESTAMP actualizado_en
    }
```

---

## 5. Seguridad: Roles, Cuentas Demo y Matriz de Rutas (Spring Security)

### 5.1 Cuentas Ficticias de Demostración (Precargadas en `V2__seed_data.sql`)

> Todas las contraseñas demo están almacenadas con **BCrypt** en BD y son únicamente para demostración local/hackathon.

| Rol | Correo Institucional Demo | Contraseña Demo | Sede | Perfil Académico Demo |
|---|---|---|---|---|
| `ESTUDIANTE` | `estudiante@uai.edu.pe` | `Uai2026!` | `CHINCHA` | Ing. de Sistemas · 7.º ciclo · Promedio 15.80 · 132 créditos · Inglés `B1` |
| `COORDINADOR` | `coordinador@uai.edu.pe` | `Uai2026!` | `ICA` | Coordinador de Movilidad y Convenios — Vinculación UAI |
| `ADMIN` | `admin@uai.edu.pe` | `Uai2026!` | `CHINCHA` | Director / Administrador de Plataforma UAI Global |

### 5.2 Matriz de Rutas Públicas vs. Protegidas

| Nivel de Acceso | Rutas Web (Thymeleaf) | Rutas API REST / Monitoreo | Roles Permitidos |
|---|---|---|---|
| **Público** | `/`, `/index`, `/convenios/**`, `/convocatorias/**`, `/destinos/**`, `/calculadora/**`, `/elegibilidad/**`, `/login`, `/registro`, `/css/**`, `/js/**`, `/images/**` | `GET /api/health`, `GET /actuator/health`, `POST /api/chat`, `GET /api/convenios/**`, `GET /api/convocatorias/**`, `GET /api/destinos/**`, `POST /api/calculadora/**`, `GET /api/calculadora/**`, `POST /api/elegibilidad/**`, `/h2-console/**` (solo local) | Cualquiera (`permitAll`) |
| **Autenticado** | `/perfil/**`, `/postulaciones/**`, `/expediente/**`, `/homologacion/**`, `/notificaciones/**` | `/api/postulaciones/**`, `/api/expediente/**`, `/api/homologacion/**`, `/api/notificaciones/**` | `ESTUDIANTE`, `COORDINADOR`, `ADMIN` |
| **Gestión Académica** | `/admin/**`, `/estadisticas/**` | `/api/estadisticas/**`, `/api/admin/**` | `COORDINADOR`, `ADMIN` |
| **Administración Crítica** | `/auditoria/**`, `/admin/usuarios/**` | `/api/auditoria/**` | `ADMIN` |

---

## 6. Territorios Estrictos del Equipo y Protocolo de Cambios Aditivos

### 6.1 Asignación de Territorios (Cero Conflictos de Merge)

| Integrante | SO | Territorio Exclusivo tras Fase 0 | Responsabilidades Clave |
|---|---|---|---|
| **Martín** | Windows | `pom.xml`, `Dockerfile`, `render.yaml`, `.github/`, `docs/CONTRATO.md`, `src/main/java/com/uai/global/model/`, `dto/`, `service/`, `controller/api/` | Lógica de negocio en `@Service`, algoritmos Big-O, endpoints REST, chatbot, despliegue Render/Docker y mantenimiento aditivo del contrato. |
| **Yeferson** | Windows | `src/main/resources/db/migration/`, `src/main/resources/application*.properties`, `src/main/java/com/uai/global/config/SecurityConfig.java`, `repository/`, `validator/`, `src/test/` | Esquema Flyway + seeds reales Supabase/H2, seguridad RBAC, consultas JPA, validadores de reglas UAI y suite de pruebas JUnit 5 / Mockito / MockMvc. |
| **Luciana** | macOS | `src/main/java/com/uai/global/controller/web/`, `src/main/resources/templates/`, `src/main/resources/static/`, `docs/diagrama-clases.md`, `docs/PRUEBAS.md`, `docs/evidencias/`, `README.md` | Vistas Thymeleaf + Bootstrap 5 + Chart.js, widget flotante de chatbot, pruebas funcionales/Postman, capturas de evidencia y documentación final de presentación. |

### 6.2 Protocolo de Cambios Aditivos (Regla de Oro)
1. **Nunca renombrar ni eliminar** campos, columnas SQL, enumeraciones, métodos de `@Service` ni campos de DTOs ya publicados en `v1.0.0`.
2. **Solo agregar** nuevos métodos, columnas opcionales (via nueva migración `V3__*.sql` en Flyway, nunca editando `V1` o `V2` tras aplicar en Supabase) o nuevos DTOs.
3. Todo cambio aditivo que afecte más de un territorio debe actualizar la versión en la cabecera de `docs/CONTRATO.md` (`v1.0.x`) y notificarse al equipo antes del `git pull --rebase`.
4. **Escudo Windows + macOS:** Prohibido usar `\` en rutas Java/HTML; usar siempre `/` o `Path.of(...)`. Nunca commitear `.env`, `.DS_Store`, `._*` ni `target/`.
