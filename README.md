# UAI Global — *Movilidad a un Clic*

> **1.er Hackathon de Sistemas UAI 2026 — Categoría CODE JUNIOR**  
> **Institución:** Dirección de Vinculación Universidad-Empresa y Bolsa de Trabajo — Universidad Autónoma de Ica (UAI)  
> **Sedes atendidas:** Chincha (Campus Principal), Ica y Huacho  
> **Demo en Producción (Render + Supabase):** [https://uai-global.onrender.com](https://uai-global.onrender.com) · [Health Check (`/api/health`)](https://uai-global.onrender.com/api/health)  
> **Stack:** Java 21 LTS · Spring Boot 3.4.3 · Thymeleaf + Bootstrap 5 + Chart.js · Spring Security 6 · Spring Data JPA · Flyway · PostgreSQL (Supabase) / H2 · JUnit 5 + Mockito + MockMvc · Docker + Render

---

## 1. Descripción del Problema y Propuesta de Solución

Actualmente, la participación estudiantil en programas de movilidad académica e intercambio en la Universidad Autónoma de Ica se encuentra por debajo de una **línea base histórica del 5%**, debido principalmente a:

1. **Desconocimiento del beneficio financiero del convenio UAI:** muchos estudiantes creen que deben pagar la pensión de la universidad extranjera (7x a 8x superior), cuando en realidad **mantienen el pago regular de su pensión en la UAI** y solo asumen los gastos logísticos del viaje.
2. **Falta de visibilidad sobre alternativas sin viaje (COIL):** estudiantes con presupuesto ajustado desconocen la modalidad *Collaborative Online International Learning* (100% virtual, costo de viaje **USD 0.00** y certificación internacional).
3. **Incertidumbre académica y riesgo de perder el ciclo:** ausencia de herramientas ágiles para verificar requisitos (6.º a 10.º ciclo en pregrado, promedio, créditos, inglés) y validar previamente el mínimo obligatorio de **≥ 70.0% de homologación curricular**.
4. **Seguimiento manual y descentralizado:** postulaciones, expedientes digitales y métricas dispersas entre las sedes **Chincha, Ica y Huacho**.

**UAI Global — *Movilidad a un Clic*** centraliza todo el ciclo de vida de la movilidad nacional e internacional en una plataforma web responsive, con **15 módulos integrados**, motor algorítmico de elegibilidad y ranking multicriterio, calculadora financiera real, seguimiento de 7 estados, panel administrativo con estadísticas en vivo desde base de datos y un asistente virtual orientativo de solo lectura.

---

## 2. Los 15 Módulos Implementados (RF-01 a RF-15)

| Módulo | Nombre | Rutas Web / API | Funcionalidad Implementada |
|---|---|---|---|
| **M01** | **Portal Institucional** | `/` | Hero institucional, anuncio en vivo desde BD, cifras reales de impacto, red de convenios nacionales/internacionales, convocatorias destacadas (Marzo y Junio), próximas fechas límite, FAQ y contacto oficial. |
| **M02** | **Usuarios, Autenticación y Perfiles** | `/login`, `/registro`, `/perfil` | Registro de estudiantes, login/logout con Spring Security (`BCrypt` + CSRF), panel rápido de cuentas demo para evaluación, y edición de perfil académico (sede Chincha/Ica/Huacho, carrera, ciclo, promedio, créditos, inglés). |
| **M03** | **Gestión de Convenios Académicos** | `/convenios`, `GET /api/convenios` | Catálogo de convenios nacionales (UNSLG, UCH, UTEA, Red Norte del Perú) e internacionales (Chile, México, Colombia, Ecuador, El Salvador, Paraguay, Brasil, España) con filtros combinables y badges `ACTIVO`, `COIL` y `DOBLE TITULACIÓN`. |
| **M04** | **Convocatorias y Oportunidades** | `/convocatorias`, `GET /api/convocatorias` | Exploración de convocatorias de periodos semestrales **Marzo** y **Junio** con filtros por país, carrera, modalidad (`PRESENCIAL`, `COIL`, `POSGRADO`, `DOBLE_TITULACION`) y estado (`ABIERTA`, `PROXIMA_A_VENCER`, `CERRADA`). |
| **M05** | **Notificaciones y Alertas Automáticas** | `/notificaciones` | Centro de notificaciones con contador de no leídas en el navbar, alertas por cierre próximo de convocatorias, cambios de estado de postulación y marcado individual/masivo como leídas. |
| **M06** | **Calculadora Integral de Movilidad** | `/calculadora`, `/api/calculadora/**` | Simulación orientativa en USD (pasajes, alojamiento, alimentación, transporte, seguro, visa, otros × meses), regla automática **COIL = USD 0.00**, cálculo de **ahorro de pensión UAI**, aviso orientativo obligatorio, comparador de destinos e historial guardado. |
| **M07** | **Evaluación de Elegibilidad y Ranking** | `/elegibilidad`, `POST /api/elegibilidad/evaluar` | Evaluación automática del perfil contra convocatorias vigentes, checklist verde/rojo de requisitos cumplidos vs. pendientes, recomendación automática de COIL por presupuesto y ranking multicriterio `O(n log n)`. |
| **M08** | **Postulaciones y Seguimiento** | `/postulaciones`, `POST /api/postulaciones` | Registro con código único (`POST-2026-XXXXXX`), validación de requisitos y homologación ≥ 70%, línea de tiempo visual de los **7 estados** (`BORRADOR` → `ENVIADA` → `EN_REVISION` → `OBSERVADA` → `SUBSANADA` → `APROBADA` / `RECHAZADA`) y respuesta de subsanación. |
| **M09** | **Expediente Digital Seguro** | `/expediente` | Carga multiplataforma (`Path.of(...)`) de PDF/PNG/JPG/DOCX (máx. 10 MB), descarga de 3 formatos institucionales oficiales (Carta de Motivación, Plan de Homologación ≥ 70%, Carta de Compromiso), control estricto de acceso y validación staff (`PENDIENTE`, `VALIDADO`, `OBSERVADO`). |
| **M10** | **Doble Titulación y Homologación ≥ 70%** | `/homologacion`, `POST /api/homologacion/evaluar` | Catálogo de programas de Doble Titulación, simulador interactivo de equivalencia curricular aplicando la regla obligatoria **≥ 70.0%** y registro/seguimiento de solicitudes formales. |
| **M11** | **Programas y Destinos** | `/destinos`, `GET /api/destinos` | Catálogo detallado de programas por país, modalidad, duración, idioma, tipo de alojamiento y costos referenciales, con **comparador financiero lado a lado**. |
| **M12** | **Panel Administrativo Institucional** | `/admin` | Bandeja de revisión de postulaciones con validación de transiciones de estado, cálculo de orden de mérito de desempate `O(n log n)`, CRUD de convenios y convocatorias, generación automática de alertas y gestión de roles (`ADMIN`). |
| **M13** | **Estadísticas e Indicadores Reales** | `/estadisticas`, `/api/estadisticas/**` | Dashboard interactivo **Chart.js** 100% en tiempo real desde la BD (postulaciones por sede Chincha/Ica/Huacho, convenios por país, embudo vs. línea base < 5%, participación por carrera y destinos top) + exportación **CSV**. |
| **M14** | **Chatbot de Orientación Académica** | `POST /api/chat` + Widget flotante | Asistente virtual presente en toda la web con botones rápidos, conectado en **solo lectura** a los `@Service` reales (con puerto extensible `ChatbotAiProvider`). **Nunca aprueba ni modifica expedientes** y deriva al contacto oficial ante consultas fuera de alcance. |
| **M15** | **Configuración, Auditoría y Monitoreo** | `/auditoria`, `/api/health`, `/actuator/health` | Edición en vivo de parámetros institucionales (`ParametroSistema`), bitácora filtrable de operaciones críticas (`AuditoriaLog`) y monitoreo de salud de aplicación y BD (exclusivo `ADMIN`). |

---

## 3. Algoritmos Principales y Análisis de Eficiencia (Big-O)

### 3.1 Algoritmo Principal 1: Motor de Elegibilidad y Ranking Multicriterio (`ElegibilidadService`)
Dado el perfil académico y financiero de un estudiante y las $n$ convocatorias vigentes:

1. **Evaluación de criterios por convocatoria — $O(n)$:**  
   Cada convocatoria se evalúa en tiempo constante $O(1)$ verificando 6 dimensiones ponderadas (total 100 pts + bono de afinidad):
   - Ciclo académico pregrado (6.º a 10.º ciclo): **25 pts**
   - Compatibilidad de carrera: **20 pts**
   - Promedio ponderado mínimo: **20 pts**
   - Créditos aprobados mínimos: **15 pts**
   - Nivel de inglés (orden ordinal `NINGUNO` a `C1`): **10 pts**
   - Compatibilidad presupuestaria (integrando `CalculadoraService` con regla `COIL = 0`): **10 pts** (+5 pts de afinidad de modalidad, tope 100)
   - Detección automática de recomendación **COIL** si el costo presencial excede el presupuesto del estudiante.
2. **Ordenamiento determinístico del ranking — $O(n \log n)$:**  
   Se ordena la lista mediante `Comparator` compuesto (TimSort de Java):
   1. `elegible` (`true` primero)
   2. `puntajeCompatibilidad` (descendente)
   3. `costoEstimadoUsd` (ascendente)

- **Complejidad temporal total:** $O(n \log n)$
- **Complejidad espacial:** $O(n)$

### 3.2 Algoritmo Principal 2: Orden de Mérito y Desempate de Vacantes (`PostulacionService`)
Cuando existen más postulantes que vacantes disponibles en una convocatoria ($p$ postulaciones), `ordenarPorMeritoDesempate` aplica un ordenamiento determinístico en **$O(p \log p)$**:
1. Mayor `porcentajeHomologacionEstimado` (DESC)
2. Mayor `promedioAlPostular` (DESC)
3. Mayor `cicloAlPostular` (DESC)
4. Menor `fechaEnvio` / orden de llegada (ASC)

### 3.3 Resumen Big-O de Operaciones Clave

| Servicio / Validador | Operación | Complejidad Temporal | Complejidad Espacial |
|---|---|---|---|
| `ElegibilidadService` | Evaluación de perfil + ranking multicriterio | $O(n \log n)$ | $O(n)$ |
| `PostulacionService` | Desempate y orden de mérito por convocatoria | $O(p \log p)$ | $O(p)$ |
| `MovilidadValidator` | Validación de transición de 7 estados (`Map`/`Set`) | $O(1)$ | $O(1)$ |
| `CalculadoraService` | Cálculo de costos, regla COIL y ahorro UAI | $O(1)$ | $O(1)$ |
| `CalculadoraService` | Comparador ordenado de $k$ destinos | $O(k \log k)$ | $O(k)$ |
| `HomologacionService` | Evaluación de equivalencia curricular ($\ge 70\%$) | $O(1)$ | $O(1)$ |
| `ConvenioService` / `ConvocatoriaService` | Filtrado combinable + ordenamiento | $O(n \log n)$ | $O(n)$ |
| `EstadisticaService` | Agregación en tiempo real con `groupingBy` | $O(c + p + k \log k)$ | $O(k)$ |
| `ChatbotService` | Detección de intención, salvaguarda y consulta BD | $O(m + n)$ | $O(n)$ |

---

## 4. Stack Tecnológico y Requisitos

- **Lenguaje y Runtime:** Java 21 LTS
- **Framework Backend:** Spring Boot 3.4.3 (Web MVC, REST, Validation, Security 6, Data JPA, Actuator)
- **Frontend:** Thymeleaf + `thymeleaf-extras-springsecurity6` + Bootstrap 5.3 + Bootstrap Icons + Chart.js 4.4 + JavaScript ES6 (`fetch`)
- **Base de Datos y Migraciones:** Flyway (`V1__init_schema.sql`, `V2__seed_data.sql`) compatible dualmente con **PostgreSQL (Supabase)** en producción y **H2 (`MODE=PostgreSQL`)** en desarrollo local / pruebas / respaldo offline
- **Pruebas y CI/CD:** JUnit 5, Mockito, Spring MockMvc, Spring Security Test, GitHub Actions (`.github/workflows/ci.yml`), Docker multi-stage (`Dockerfile`) y Render (`render.yaml`)

### Requisitos previos
- **Java 21 LTS (JDK 21)** instalado y configurado en `JAVA_HOME` / `PATH`.
- No requiere instalar Maven globalmente: el repositorio incluye **Maven Wrapper** (`./mvnw` para macOS/Linux y `mvnw.cmd` para Windows).

---

## 5. Ejecución Local (Windows y macOS) y Pruebas

### 5.1 Ejecución en macOS / Linux (Base de datos H2 local automática)
```bash
chmod +x ./mvnw ./ejecutar.sh
./ejecutar.sh
```
O directamente con Maven Wrapper:
```bash
./mvnw spring-boot:run
```

### 5.2 Ejecución en Windows
Hacer doble clic en `ejecutar.bat` o ejecutar en terminal:
```bat
ejecutar.bat
```
O directamente con Maven Wrapper:
```bat
mvnw.cmd spring-boot:run
```

Una vez iniciado el servidor, abrir en el navegador:
- **Portal Web:** `http://localhost:8080`
- **Health Check REST:** `http://localhost:8080/api/health`
- **Consola H2 (solo local):** `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:uaiglobal`, usuario: `sa`, contraseña vacía)

### 5.3 Ejecución de Pruebas Automatizadas
```bash
# macOS / Linux
./mvnw clean test

# Windows
mvnw.cmd clean test
```

---

## 6. Despliegue en Producción (Supabase PostgreSQL + Render + Docker)

La aplicación se encuentra desplegada y operativa en **Render** conectada a **Supabase PostgreSQL**:

- **URL Pública del Portal:** https://uai-global.onrender.com
- **Acceso / Cuentas Demo:** https://uai-global.onrender.com/login
- **Monitoreo de Salud (M15):** https://uai-global.onrender.com/api/health

> *Nota del plan gratuito de Render:* Si el servicio estuvo inactivo unos minutos, la primera carga puede tardar ~30–50 segundos mientras despierta el contenedor.

El proyecto utiliza el perfil `prod` (`application-prod.properties`) y el blueprint `render.yaml` + `Dockerfile` multi-stage con usuario no-root. **Ningún secreto o credencial se almacena en Git** (`.env` está bloqueado en `.gitignore`).

### Variables de Entorno Requeridas (referencia en `.env.example`)

| Variable | Descripción | Valor de Ejemplo / Nota |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | Activa el perfil de producción | `prod` (vacío en local para usar H2) |
| `SUPABASE_DB_URL` | URL JDBC de Supabase PostgreSQL (Pooler IPv4 recomendado) | `jdbc:postgresql://<host-pooler>:6543/postgres?prepareThreshold=0&sslmode=require` |
| `SUPABASE_DB_USER` | Usuario de conexión Supabase | Configurar como secreto en Render / `.env` |
| `SUPABASE_DB_PASS` | Contraseña de conexión Supabase | Configurar como secreto en Render / `.env` |
| `PORT` | Puerto HTTP de escucha | `8080` (Render lo inyecta automáticamente) |
| `UAI_AI_ENABLED` | Habilita proveedor IA opcional para M14 | `false` (el chatbot funciona 100% sin API key) |
| `UAI_AI_API_KEY` | Clave opcional del proveedor IA | Opcional; dejar vacío en modo determinístico |

### Ejecución con Docker
```bash
docker build -t uai-global:latest .
docker run -p 8080:8080 uai-global:latest
```

---

## 7. Cuentas de Prueba Ficticias y Roles (Para Evaluación del Jurado)

> Todas las cuentas demo se cargan automáticamente mediante Flyway (`V2__seed_data.sql`) con contraseñas cifradas con **BCrypt**. Son cuentas ficticias exclusivamente para demostración y pruebas del jurado. En `/login` existen botones de autocompletado rápido para cada rol.

| Rol RBAC | Correo Demo | Contraseña Demo | Sede | Perfil y Alcance de Acceso |
|---|---|---|---|---|
| `ESTUDIANTE` | `estudiante@uai.edu.pe` | `Uai2026!` | `CHINCHA` | Andrea Quispe · Ing. de Sistemas · 7.º ciclo · Promedio 15.80 · 132 créditos · Inglés `B1`. Accede a perfil, elegibilidad, calculadora, postulaciones, expediente, homologación y notificaciones. |
| `COORDINADOR` | `coordinador@uai.edu.pe` | `Uai2026!` | `ICA` | Carlos Mendoza · Coordinador de Movilidad. Accede a `/admin` (revisión de postulaciones, convenios, convocatorias, desempate), validación de expedientes y `/estadisticas` (+ exportar CSV). |
| `ADMIN` | `admin@uai.edu.pe` | `Uai2026!` | `CHINCHA` | Patricia Rojas · Administración Institucional. Acceso total, incluyendo gestión de roles (`/admin/usuarios/**`) y módulo M15 (`/auditoria`, parámetros del sistema y monitoreo). |

---

## 8. Documentación Técnica, UML y Evidencias

- **Contrato Técnico y Arquitectura:** [`docs/CONTRATO.md`](docs/CONTRATO.md)
- **Diagrama de Clases UML (Mermaid):** [`docs/diagrama-clases.md`](docs/diagrama-clases.md)
- **Plan y Evidencias de Pruebas (JUnit + Manuales):** [`docs/PRUEBAS.md`](docs/PRUEBAS.md)
- **Capturas de Pantalla del Sistema:** [`docs/evidencias/`](docs/evidencias/)
- **Colección Postman (Endpoints REST):** [`docs/postman_collection.json`](docs/postman_collection.json)

---

## 9. Declaración de Recursos e Inteligencia Artificial

En cumplimiento con la **Guía del Participante del 1.er Hackathon de Sistemas UAI 2026**, el equipo declara de manera transparente los recursos utilizados:

- **Asistencia de IA utilizada:** Se empleó **Google Antigravity** como asistente de ingeniería para acelerar la generación de vistas repetitivas, documentación técnica, revisión de consultas y pruebas automatizadas bajo supervisión continua del equipo.
- **Bibliotecas y frameworks Open Source:** Spring Boot 3.4.3, Spring Security 6, Spring Data JPA, Hibernate, Thymeleaf, Flyway, PostgreSQL JDBC Driver, H2 Database, Bootstrap 5.3, Bootstrap Icons 1.11, Chart.js 4.4, JUnit 5 y Mockito.
- **Verificación y autoría humana:** Todo el código fuente, las reglas de negocio UAI (6.º-10.º ciclo, homologación ≥ 70%, pensión UAI, COIL USD 0, 7 estados de postulación, salvaguarda del chatbot), la arquitectura en capas, los algoritmos Big-O y las pruebas fueron **revisados, ejecutados, validados y comprendidos al 100% por los tres integrantes del equipo**.

---

## 10. Limitaciones Conocidas y Mejoras Futuras

### Limitaciones actuales del MVP
1. **Estimaciones financieras referenciales:** Los montos de pasajes, alojamiento y manutención en la calculadora son valores orientativos en USD precargados en BD, no cotizaciones en tiempo real de aerolíneas o agencias.
2. **Almacenamiento local de archivos en entorno efímero:** En despliegues gratuitos sin disco persistente (ej. Render Free), los archivos subidos en `uploads/expedientes` se reinician al redesplegar el contenedor.
3. **Chatbot en modo determinístico por defecto:** El asistente M14 responde con datos reales de BD mediante motor de intenciones en Java; la integración con LLM externo (`ChatbotAiProvider`) queda lista pero desactivada por defecto (`UAI_AI_ENABLED=false`) para garantizar cero dependencia de claves externas en la evaluación.

### Hoja de ruta de mejoras futuras
- Integración con **Supabase Storage / S3** para almacenamiento persistente de expedientes digitales en la nube.
- Conexión con el **ERP / Sistema Académico UAI** (SSO institucional) para sincronizar automáticamente ciclo, promedio y récord de créditos.
- Envío automatizado de **correos electrónicos y alertas WhatsApp/push** al cambiar el estado de una postulación o acercarse el cierre de una convocatoria.
- Activación de **Spring AI + RAG** sobre el puerto `ChatbotAiProvider` manteniendo intactas las reglas de solo lectura.
- Módulo de **convalidación detallada curso por curso** con firma digital de los Directores de Escuela.

---

## 11. Equipo de Desarrollo — Categoría CODE JUNIOR

| Integrante | Entorno | Responsabilidades Principales |
|---|---|---|
| **Martín Almeyda** | Windows | Arquitectura base, `model/`, `dto/`, lógica de negocio y algoritmos Big-O en `service/`, API REST (`controller/api/`), Chatbot M14, Docker/Render y mantenimiento del contrato técnico. |
| **Yeferson Bautista** | Windows | Esquema y migraciones Flyway (`V1`/`V2`), compatibilidad dual Supabase PostgreSQL + H2, `SecurityConfig` (RBAC/BCrypt), consultas `repository/`, `MovilidadValidator` y suite de pruebas JUnit 5 / MockMvc. |
| **Luciana Saavedra** | macOS | Controladores web (`controller/web/`), vistas responsive Bootstrap 5 + Thymeleaf para los 15 módulos, dashboard Chart.js, widget flotante del Chatbot, diagrama UML final, pruebas manuales/evidencias y `README.md`. |
