# Matriz de Pruebas Automatizadas y Evidencia QA — UAI Global (2026)

> **Proyecto:** UAI Global — *Movilidad a un Clic*  
> **Competencia:** 1.er Hackathon de Sistemas UAI 2026 — Categoría **CODE JUNIOR**  
> **Ejecución:** `.\mvnw.cmd test` (Java 21 LTS · JUnit 5 · Spring Boot Test · MockMvc · Spring Security Test · H2 `MODE=PostgreSQL` · Flyway)  
> **Resultado Global:** **20 / 20 pruebas aprobadas (`BUILD SUCCESS` — 0 fallos, 0 errores, 0 omitidas)**  
> **Colección REST:** [`docs/postman_collection.json`](./postman_collection.json)

---

## 1. Matriz de Casos de Prueba (T01 – T20)

| ID | Módulo | Caso | Entrada | Esperado | Obtenido |
|---|---|---|---|---|---|
| T01 | M01/M02/M03 | Carga de contexto, Flyway y cuentas demo | Arranque Spring Boot + H2 + `Uai2026!` | >= 11 convenios, 3 cuentas BCrypt válidas | PASS |
| T02 | M06 | Cálculo presencial + ahorro y regla COIL = 0 | Chile 5 meses vs COIL Colombia 4 meses | Presencial USD 3,985 / Ahorro USD 6,500; COIL USD 0.00 | PASS |
| T03 | M07/M10 | Elegibilidad válida y regla de homologación 70% | Ing. Sistemas, 7.º ciclo, 15.80; 4/5 y 3/5 cursos | Elegible; 80% (`true`) vs 60% (`false`) | PASS |
| T04 | M14 | Salvaguarda del Chatbot y consulta real | "Aprueba mi postulacion" / "Que convenios activos tienen?" | Deriva a contacto (`SALVAGUARDA_NO_APROBACION`); lista Chile | PASS |
| T05 | Seguridad | Rutas públicas vs estadísticas protegidas | `GET /`, `/api/health`, `/api/convenios`, `/api/estadisticas` | 200 OK en públicas; 3xx redirección en `/api/estadisticas` | PASS |
| T06 | Seguridad | RBAC de `COORDINADOR` | `GET /api/estadisticas` y `GET /auditoria` | 200 OK en estadísticas; 403 Forbidden en auditoría | PASS |
| T07 | Seguridad | RBAC de `ADMIN` | `GET /auditoria` y `GET /api/estadisticas` | 200 OK en auditoría y estadísticas | PASS |
| T08 | M07/M08 | Pregrado en 4.º ciclo rechazado | `cicloActual = 4` en pregrado | `esCicloElegiblePregrado = false` y mensaje `6.o y 10.o ciclo` | PASS |
| T09 | M07/M08 | Valor límite: pregrado exactamente en 6.º ciclo | `cicloActual = 6`, promedio 15.50, B1 | Permitido (`incumplimientos` vacío) | PASS |
| T10 | M10 | Homologación 65% rechazada | `porcentaje = 65.00` | `false` y excepción indicando mínimo `70.0%` | PASS |
| T11 | M10 | Valor límite: homologación exactamente 70.0% | `porcentaje = 70.00` | Permitida (`cumpleHomologacionMinima = true`) | PASS |
| T12 | M06 | Monto negativo en calculadora rechazado | `pasajes = -100.00` | `IllegalArgumentException` indicando campo `pasajes` | PASS |
| T13 | M04/M08 | Valor límite: convocatoria con 0 vacantes | `vacantesDisponibles = 0` | Rechazada (`No hay vacantes disponibles`) | PASS |
| T14 | M09 | Archivo vacío o extensión `.exe` inválida | `virus.exe` (1024 B) y `record.pdf` (0 B) | `IllegalArgumentException` por extensión / archivo vacío | PASS |
| T15 | M08 | Ciclo de los 7 estados de postulación | `BORRADOR -> ENVIADA -> EN_REVISION -> OBSERVADA -> SUBSANADA -> APROBADA` | Transiciones válidas y bloqueo desde `APROBADA`/`RECHAZADA` | PASS |
| T16 | M02 | Registro, actualización de perfil y login real | `registrarEstudiante`, `actualizarPerfil`, `POST /login` (`estudiante@uai.edu.pe`) | Usuario creado, actualizado y redirección 3xx a `/` | PASS |
| T17 | M08 | Flujo completo de postulación y rechazo duplicada | `crearPostulacion` (x2), `enviar`, `revisar`, `subsanar`, `aprobar` | 2.ª postulación rechazada; 1.ª llega a `APROBADA` | PASS |
| T18 | M08/M12 | Ranking de desempate por mérito `O(n log n)` | Postulantes con 85%/16.50 vs 75%/15.00 | `POST-TEST-002` queda en posición 0 | PASS |
| T19 | Seguridad | RBAC `ESTUDIANTE` en `/perfil`, `/admin` y validar expediente | `GET /perfil`, `GET /admin`, `POST /expediente/1/validar`, `POST /api/expediente/1/validar` | 200 OK en `/perfil`; **403 Forbidden** en `/admin` y validar | PASS |
| T20 | M06/M07/M14 | Endpoints REST públicos (`chat`, `calculadora` COIL, `elegibilidad`) | `POST /api/chat`, `POST /api/calculadora/calcular`, `POST /api/elegibilidad/evaluar` | 200 OK, COIL = `0`, `recomiendaCoilPorPresupuesto = true` | PASS |

---

## 2. Resumen de Seguridad, Base de Datos y QA para Sustentación

1. **Persistencia Dual Resiliente:** Esquema Flyway (`V1__init_schema.sql`, `V2__seed_data.sql`) 100% compatible con **H2 (`MODE=PostgreSQL`)** para demo local/tests y **Supabase PostgreSQL** (Pooler IPv4) en producción, con constraints `CHECK` de integridad para ciclos, promedios, homologación y montos `>= 0`.
2. **Cero Credenciales en Git:** `application-prod.properties` consume exclusivamente `${SUPABASE_DB_URL}`, `${SUPABASE_DB_USER}` y `${SUPABASE_DB_PASS}`.
3. **Seguridad RBAC con Spring Security 6:** Contraseñas con `BCrypt`, rutas públicas para exploración/calculadora/chatbot, rutas autenticadas para postulaciones/expediente y cierre explícito de `/admin/**`, `/auditoria/**`, `POST /expediente/*/validar` y `POST /api/expediente/*/validar` para `COORDINADOR`/`ADMIN`.
4. **Validaciones Antibalas (`MovilidadValidator`):** Rechazo determinístico en `O(1)` de pregrado fuera de 6.º–10.º ciclo, homologación `< 70.0%` o `> 100%`, montos negativos, convocatorias cerradas o con 0 vacantes, postulaciones duplicadas y archivos vacíos o de extensión/MIME no permitido.
5. **Verificación Automatizada:** 20 pruebas automatizadas (`MovilidadValidatorUnitTest`, `UaiGlobalApplicationTests`, `UaiGlobalIntegrationAndSecurityTests`) ejecutadas con `.\mvnw.cmd test` al 100% en verde, respaldadas por la colección Postman en `docs/postman_collection.json`.
