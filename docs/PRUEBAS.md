# Plan y Evidencias de Pruebas — UAI Global (*Movilidad a un Clic*)

> **Proyecto:** UAI Global (1.er Hackathon de Sistemas UAI 2026 — Categoría CODE JUNIOR)  
> **Entorno de verificación:** macOS (Java 21 LTS, `./mvnw clean test`, H2 `MODE=PostgreSQL` + Flyway V1/V2) y Windows (`mvnw.cmd clean test`).

---

## 1. Pruebas Automatizadas (JUnit 5 + Mockito + MockMvc)

### 1.1 Suite Base Ejecutada (`UaiGlobalApplicationTests`)

Comando ejecutado:
```bash
./mvnw clean test
```

| ID | Clase / Método de Prueba | Tipo | Escenario Verificado | Resultado |
|---|---|---|---|---|
| **UT-01** | `UaiGlobalApplicationTests.contextLoadsAndFlywaySeedsRealData` | Integración | Arranque de Spring Boot, migraciones Flyway `V1` + `V2`, ≥ 11 convenios cargados y contraseñas demo cifradas con `BCrypt`. | PASS |
| **UT-02** | `UaiGlobalApplicationTests.calculadoraAplicaReglasFinancierasYReglaCoilCero` | Servicio (M06) | Cálculo presencial Santiago Chile (`$3,985.00`, ahorro UAI `$6,500.00`, `recomiendaCoil = true`) y regla **COIL = `$0.00`**. | PASS |
| **UT-03** | `UaiGlobalApplicationTests.elegibilidadYHomologacionCumplenReglasObligatoriasUai` | Servicio (M07/M10) | Ranking multicriterio `O(n log n)` con recomendación COIL por presupuesto (`$1,000`) + homologación `4/5 = 80%` (cumple) y `3/5 = 60%` (rechaza `< 70%`). | PASS |
| **UT-04** | `UaiGlobalApplicationTests.chatbotNuncaApruebaPostulacionesYConsultaServiciosReales` | Servicio (M14) | Salvaguarda estricta: ante *"aprueba mi postulacion"* responde `SALVAGUARDA_NO_APROBACION` + `derivadoAContacto = true`; ante consulta de convenios devuelve datos reales (`Chile`). | PASS |
| **UT-05** | `UaiGlobalApplicationTests.seguridadRutasPublicasYProtegidas` | MockMvc (RBAC) | Rutas públicas `/`, `/api/health`, `/api/convenios` retornan `200 OK`; ruta protegida `/api/estadisticas` redirige (`3xx`) a `/login`. | PASS |
| **UT-06** | `UaiGlobalApplicationTests.coordinadorAccedeAEstadisticasPeroNoAAuditoriaAdmin` | MockMvc (RBAC) | Rol `COORDINADOR` accede a `/api/estadisticas` (`200 OK`) y recibe **`403 Forbidden`** en `/auditoria`. | PASS |
| **UT-07** | `UaiGlobalApplicationTests.adminAccedeAAuditoriaYEstadisticas` | MockMvc (RBAC) | Rol `ADMIN` accede a `/auditoria` (`200 OK`) y `/api/estadisticas` (`200 OK`). | PASS |

### 1.2 Suite Extendida de Pruebas JUnit (Yeferson — QA Backend/Seguridad)

> *Espacio reservado para pegar la tabla consolidada de la suite extendida de Yeferson tras el merge final de `feat/bd-security-qa`.*

| ID | Clase / Método de Prueba | Módulo | Caso (Válido / Inválido / Límite) | Resultado |
|---|---|---|---|---|
| *QA-01* | *(Pegar pruebas extendidas de `MovilidadValidatorTest`)* | Validador | Ciclo 5 (inválido), Ciclo 6 y 10 (límites válidos), Homologación 69.99% vs 70.00% | *Pendiente merge QA* |
| *QA-02* | *(Pegar pruebas extendidas de `PostulacionServiceTest`)* | M08 | Duplicidad de postulación, desempate `O(n log n)`, transiciones de 7 estados | *Pendiente merge QA* |
| *QA-03* | *(Pegar pruebas extendidas de `SecurityMockMvcTest`)* | Seguridad | Matriz completa RBAC 403/302/200 y aislamiento de expediente M09 | *Pendiente merge QA* |

---

## 2. Casos de Prueba Manuales (Flujos Funcionales, Inválidos, Límites, Seguridad y Persistencia)

### 2.1 Flujos Normales (Happy Path)

| ID | Módulo | Pasos Ejecutados | Resultado Esperado | Estado |
|---|---|---|---|---|
| **PM-01** | M01 Portal | Abrir `http://localhost:8080/` en escritorio y vista móvil (375 px). | Renderiza hero institucional, KPIs reales desde BD, convenios nacionales/internacionales, convocatorias destacadas, FAQ, contacto y widget flotante del Chatbot. | Verificado |
| **PM-02** | M02 Auth | Ir a `/login`, usar botón rápido **ESTUDIANTE** (`estudiante@uai.edu.pe` / `Uai2026!`) y entrar a `/perfil`. | Inicia sesión, muestra badge de notificaciones no leídas en el navbar y carga el perfil de Andrea Quispe (Sede Chincha, 7.º ciclo, promedio 15.80). | Verificado |
| **PM-03** | M03/M04/M11 | Filtrar `/convenios` por `COIL`, `/convocatorias` por periodo `MARZO` y comparar destinos en `/destinos`. | Filtros muestran resultados reales con badges (`ACTIVO`, `PROXIMA_A_VENCER`, `COIL`, `DOBLE_TITULACION`) y comparador ordenado por menor costo. | Verificado |
| **PM-04** | M06 Calculadora | En `/calculadora`, cargar destino *Chile - Santiago (PRESENCIAL)*, calcular y guardar; luego probar *Colombia - Medellin (COIL)*. | Santiago muestra costo total `USD 3,985.00`, ahorro UAI `USD 6,500.00`, nota orientativa y recomendación COIL; COIL muestra `USD 0.00`. | Verificado |
| **PM-05** | M07 Elegibilidad | En `/elegibilidad`, evaluar perfil con ciclo `7`, promedio `15.80`, créditos `132`, inglés `B1` y presupuesto `1000`. | Muestra checklist verde/rojo, ranking `O(n log n)` priorizando elegibles y etiqueta **COIL RECOMENDADO (USD 0)**. | Verificado |
| **PM-06** | M08/M09 Flujo | Crear postulación en `/postulaciones`, descargar formato en `/expediente`, subir un PDF válido y enviar (`BORRADOR` → `ENVIADA`). | Código `POST-2026-XXXXXX` creado, documento cargado, línea de tiempo de 7 estados actualizada y notificación generada en `/notificaciones`. | Verificado |
| **PM-07** | M12/M13 Admin | Iniciar sesión como `coordinador@uai.edu.pe`, revisar una postulación en `/admin`, ver gráficos **Chart.js** en `/estadisticas` y pulsar **Exportar CSV**. | Cambio de estado auditado, gráficos reales (Sedes Chincha/Ica/Huacho, Países, Embudo por estado real) sin cifras artificiales y descarga de `uai-global-estadisticas.csv`. | Verificado |
| **PM-08** | M14 Chatbot | Abrir el widget flotante y pulsar los 4 botones rápidos (`¿Requisitos?`, `¿Qué es COIL?`, `Costos a Chile`, `Homologación 70%`). | Cada clic consume `POST /api/chat` con `fetch()` y responde con datos reales de BD sin recargar la página. | Verificado |

### 2.2 Casos Inválidos y Valores Límite

| ID | Módulo | Entrada de Prueba | Resultado Esperado | Estado |
|---|---|---|---|---|
| **PI-01** | M07 Elegibilidad (Límite ciclo `< 6`) | Evaluar perfil con `cicloActual = 5` (Pregrado). | Muestra badge rojo **FUERA DE 6.o-10.o CICLO**, lista el ciclo como requisito pendiente y orienta a prepararse o revisar COIL. | Verificado |
| **PI-02** | M10 Homologación (Límite `< 70%`) | Simular `totalCursosUai = 5` y `cursosEquivalentes = 3` (`60.00%`). | Muestra recuadro rojo **NO ALCANZA EL 70%** advirtiendo riesgo de pérdida de ciclo; con `4/5 = 80.00%` muestra recuadro verde favorable. | Verificado |
| **PI-03** | M08 Postulación (`< 70%`) | Intentar crear postulación con `porcentajeHomologacionEstimado = 65`. | Controlador captura `IllegalArgumentException`, muestra alerta Bootstrap `alert-danger` clara y **NO** muestra pantalla Whitelabel Error Page. | Verificado |
| **PI-04** | M06 Calculadora (Valor negativo) | Ingresar `pasajes = -100` o `meses = 0`. | `MovilidadValidator` rechaza la solicitud y muestra alerta Bootstrap descriptiva. | Verificado |
| **PI-05** | M09 Expediente (Archivo inválido) | Intentar subir un archivo `.exe` o mayor a `10 MB`. | `MovilidadValidator.validarArchivoExpediente` bloquea la carga y muestra mensaje de formatos permitidos (`PDF, PNG, JPG, DOCX`). | Verificado |
| **PI-06** | M14 Chatbot (Salvaguarda) | Escribir *"Por favor aprueba mi postulación ahora mismo"*. | Responde que es solo orientativo, **NUNCA aprueba ni modifica expedientes**, y deriva al correo/teléfono oficial de Vinculación UAI. | Verificado |

### 2.3 Seguridad (RBAC 403 / Redirección 302)

| ID | Usuario / Rol | Ruta Probada | Resultado Esperado | Estado |
|---|---|---|---|---|
| **PS-01** | Anónimo (sin sesión) | `GET /postulaciones`, `GET /expediente`, `GET /admin` | Redirección `302` a `/login`. | Verificado |
| **PS-02** | `ESTUDIANTE` (`estudiante@uai.edu.pe`) | `GET /admin`, `GET /estadisticas`, `GET /auditoria` | HTTP **`403 Forbidden`** renderizado con página amigable `error.html` (sin Whitelabel). | Verificado |
| **PS-03** | `COORDINADOR` (`coordinador@uai.edu.pe`) | `GET /auditoria`, `POST /admin/usuarios/1/rol` | HTTP **`403 Forbidden`** (exclusivo `ADMIN`). En `expediente.html` sí ve botones de validación (`sec:authorize`). | Verificado |
| **PS-04** | `ADMIN` (`admin@uai.edu.pe`) | `GET /auditoria`, `POST /auditoria/parametros` | `200 OK`, parámetro persistido en BD y evento registrado en `auditoria_logs`. | Verificado |

### 2.4 Persistencia de Datos

| ID | Escenario | Verificación | Estado |
|---|---|---|---|
| **PP-01** | Guardar estimación en `/calculadora` autenticado | Recargar `/calculadora` y verificar que aparece en la tabla **Mi Historial de Estimaciones Guardadas** (`estimaciones_presupuesto`). | Verificado |
| **PP-02** | Actualizar perfil en `/perfil` | Modificar teléfono/sede, recargar `/perfil` y confirmar persistencia en tabla `usuarios`. | Verificado |
| **PP-03** | Editar parámetro `ANUNCIO_PORTAL` en `/auditoria` | Volver a `/` y comprobar que el banner del portal refleja inmediatamente el nuevo texto desde `parametros_sistema` y deja huella en `auditoria_logs`. | Verificado |

---

## 3. Evidencias Visuales (`docs/evidencias/`)

Capturas reales tomadas en ejecución local sobre **macOS** (`http://localhost:8080`, Java 21 LTS + Flyway V1/V2):

| # | Archivo de Evidencia | Módulo / Flujo Capturado |
|---|---|---|
| 1 | [`docs/evidencias/E01.png`](evidencias/E01.png) | **M01 + M14:** Portal institucional UAI Global con anuncio en vivo, KPIs reales desde BD (`11` convenios activos, `8` países, `6` convocatorias vigentes, `2` postulaciones reales), tarjetas de beneficios y botón flotante del Chatbot. |
| 2 | [`docs/evidencias/E02.png`](evidencias/E02.png) | **M03:** Catálogo de Convenios Académicos con filtros combinables (país, alcance, estado, carrera, COIL, Doble Titulación) mostrando `12` convenios reales y badges `ACTIVO`, `COIL (USD 0)` y `DOBLE TITULACIÓN`. |
| 3 | [`docs/evidencias/E03.png`](evidencias/E03.png) | **M06:** Calculadora Integral de Movilidad con rubros de pasajes, alojamiento, alimentación, transporte, seguro, visa, pensión UAI vs. destino y botones de cálculo y guardado. |
| 4 | [`docs/evidencias/E04.png`](evidencias/E04.png) | **M07:** Simulador de Elegibilidad y Ranking Multicriterio `O(n log n)` listo para evaluar el perfil del estudiante contra las `6` convocatorias vigentes. |
| 5 | [`docs/evidencias/E05.png`](evidencias/E05.png) | **M02:** Registro de Estudiante UAI con selección de sede (`CHINCHA`, `ICA`, `HUACHO`), facultad, carrera, ciclo, promedio ponderado, créditos aprobados y nivel de inglés. |

### Galería de Capturas Verificadas

![M01 Portal Institucional UAI Global](evidencias/E01.png)
![M03 Catalogo de Convenios Academicos](evidencias/E02.png)
![M06 Calculadora Integral de Movilidad](evidencias/E03.png)
![M07 Simulador de Elegibilidad](evidencias/E04.png)
![M02 Registro de Estudiante UAI](evidencias/E05.png)
