-- =====================================================================
-- UAI GLOBAL - Migracion V2: Datos Iniciales Reales (UAI 2026)
-- Nota: Password de todas las cuentas demo: Uai2026! (hash BCrypt)
-- =====================================================================

-- 1. USUARIOS DEMO (ESTUDIANTE, COORDINADOR, ADMIN)
INSERT INTO usuarios (
    codigo_estudiante, nombres, apellidos, email, password_hash, rol, sede,
    facultad, carrera, ciclo_actual, promedio_ponderado, creditos_aprobados,
    nivel_ingles, telefono, activo
) VALUES
(
    'UAI2023001', 'Andrea', 'Quispe Morales', 'estudiante@uai.edu.pe',
    '$2a$10$7wz2fsePw6dQaWw5gIwBy.kkD3mENwl9W4lyJG3.yOCBStMkwrM3O',
    'ESTUDIANTE', 'CHINCHA', 'Facultad de Ingenieria, Ciencias y Administracion',
    'Ingenieria de Sistemas', 7, 15.80, 132, 'B1', '+51 956 100 201', TRUE
),
(
    NULL, 'Carlos', 'Mendoza Salazar', 'coordinador@uai.edu.pe',
    '$2a$10$7wz2fsePw6dQaWw5gIwBy.kkD3mENwl9W4lyJG3.yOCBStMkwrM3O',
    'COORDINADOR', 'ICA', 'Direccion de Vinculacion Universidad-Empresa',
    'Gestion de Movilidad Academica', NULL, NULL, NULL, 'B2', '+51 956 200 301', TRUE
),
(
    NULL, 'Patricia', 'Rojas Navarro', 'admin@uai.edu.pe',
    '$2a$10$7wz2fsePw6dQaWw5gIwBy.kkD3mENwl9W4lyJG3.yOCBStMkwrM3O',
    'ADMIN', 'CHINCHA', 'Direccion de Vinculacion Universidad-Empresa y Bolsa de Trabajo',
    'Administracion Institucional', NULL, NULL, NULL, 'C1', '+51 956 300 401', TRUE
);

-- 2. PARAMETROS DEL SISTEMA (M01 / M12 / M14 / M15)
INSERT INTO parametros_sistema (clave, valor, descripcion, categoria) VALUES
('CORREO_VINCULACION', 'vinculacion@autonomadeica.edu.pe', 'Correo oficial de la Direccion de Vinculacion UAI', 'CONTACTO'),
('TELEFONO_VINCULACION', '+51 (056) 261-234 Anexo 118', 'Telefono de atencion de Movilidad Academica UAI', 'CONTACTO'),
('SEDES_ATENCION', 'Chincha (Campus Principal), Ica y Huacho', 'Sedes habilitadas para orientacion presencial', 'CONTACTO'),
('ANUNCIO_PORTAL', 'Convocatorias de Movilidad Academica 2026 abiertas (Periodos Marzo y Junio). Recuerda: mantienes tu pension UAI gracias al convenio!', 'Banner institucional del portal', 'ANUNCIO'),
('CICLO_MINIMO_PREGRADO', '6', 'Ciclo minimo obligatorio para movilidad de pregrado', 'REGLA_NEGOCIO'),
('HOMOLOGACION_MINIMA_PCT', '70.00', 'Porcentaje minimo de equivalencia curricular para no perder el ciclo', 'REGLA_NEGOCIO'),
('PENSION_UAI_MENSUAL_USD', '200.00', 'Pension mensual referencial promedio en UAI expresada en USD', 'REGLA_NEGOCIO');

-- 3. CONVENIOS REALES INTERNACIONALES (8 PAISES) Y NACIONALES (PERU)
INSERT INTO convenios (
    codigo, universidad_socia, pais, ciudad, alcance, estado,
    carreras_aplicables, modalidades_permitidas, permite_doble_titulacion, permite_coil,
    fecha_inicio, fecha_fin, beneficios, descripcion, sitio_web, contacto_institucional
) VALUES
-- Internacionales (8 paises: Chile, Mexico, Colombia, Ecuador, El Salvador, Paraguay, Brasil, Espana)
(
    'CONV-INT-CHL-01', 'Universidad Bernardo O''Higgins (UBO)', 'Chile', 'Santiago', 'INTERNACIONAL', 'ACTIVO',
    'TODAS', 'PRESENCIAL,COIL,DOBLE_TITULACION', TRUE, TRUE,
    '2024-01-15', '2028-12-31',
    'Exoneracion del 100% de pension en destino (pagas tu pension normal UAI), acceso a laboratorios y programa de doble titulacion.',
    'Convenio marco y especifico con la UBO de Santiago de Chile para movilidad estudiantil presencial, proyectos COIL y doble titulacion.',
    'https://www.ubo.cl', 'relaciones.internacionales@ubo.cl'
),
(
    'CONV-INT-MEX-01', 'Universidad Autonoma de Guadalajara (UAG)', 'Mexico', 'Guadalajara', 'INTERNACIONAL', 'ACTIVO',
    'Ingenieria de Sistemas,Administracion,Contabilidad,Derecho,Psicologia,Enfermeria', 'PRESENCIAL,COIL,POSGRADO', FALSE, TRUE,
    '2024-03-01', '2027-12-31',
    'Mantiene pension UAI sin pagar colegiatura mexicana, tutoria de bienvenida y certificacion internacional COIL.',
    'Intercambio semestral presencial y colaboracion virtual COIL con universidad mexicana referente en innovacion y salud.',
    'https://www.uag.mx', 'movilidad@uag.mx'
),
(
    'CONV-INT-COL-01', 'Universidad Cooperativa de Colombia (UCC)', 'Colombia', 'Medellin', 'INTERNACIONAL', 'ACTIVO',
    'TODAS', 'PRESENCIAL,COIL,DOBLE_TITULACION', TRUE, TRUE,
    '2024-02-10', '2028-06-30',
    'Exoneracion de matricula y pension en Colombia, acceso a red multicampus y proyectos virtuales COIL gratuitos.',
    'Alianza estrategica de movilidad estudiantil y docente entre UAI y UCC con enfoque en sistemas, gestion empresarial y derecho.',
    'https://www.ucc.edu.co', 'internacionalizacion@ucc.edu.co'
),
(
    'CONV-INT-ECU-01', 'Universidad Tecnica Particular de Loja (UTPL)', 'Ecuador', 'Loja', 'INTERNACIONAL', 'ACTIVO',
    'Ingenieria de Sistemas,Administracion,Derecho,Psicologia', 'PRESENCIAL,COIL,POSGRADO', FALSE, TRUE,
    '2024-04-01', '2027-12-31',
    'Pago exclusivo de pension UAI, validacion de creditos con enfoque en innovacion y opcion 100% virtual COIL.',
    'Convenio andino de movilidad academica e investigacion aplicada con la UTPL de Ecuador.',
    'https://www.utpl.edu.ec', 'movilidad@utpl.edu.ec'
),
(
    'CONV-INT-SLV-01', 'Universidad Tecnologica de El Salvador (UTEC)', 'El Salvador', 'San Salvador', 'INTERNACIONAL', 'ACTIVO',
    'Ingenieria de Sistemas,Administracion,Derecho,Contabilidad', 'PRESENCIAL,COIL', FALSE, TRUE,
    '2024-05-15', '2027-11-30',
    'Exoneracion de pension en destino y cursos espejo COIL con certificado internacional.',
    'Cooperacion academica centroamericana para intercambio semestral y clases espejo internacionales.',
    'https://www.utec.edu.sv', 'relaciones.internacionales@utec.edu.sv'
),
(
    'CONV-INT-PRY-01', 'Universidad Autonoma de Asuncion (UAA)', 'Paraguay', 'Asuncion', 'INTERNACIONAL', 'ACTIVO',
    'Administracion,Contabilidad,Ingenieria de Sistemas,Derecho', 'PRESENCIAL,COIL', FALSE, TRUE,
    '2024-06-01', '2028-05-31',
    'Conservas tu pension regular UAI, orientacion de alojamiento estudiantil y certificacion COIL.',
    'Convenio de intercambio academico con Paraguay orientado a negocios, tecnologia y ciencias juridicas.',
    'https://www.uaa.edu.py', 'internacional@uaa.edu.py'
),
(
    'CONV-INT-BRA-01', 'Universidade Estadual Paulista (UNESP)', 'Brasil', 'Sao Paulo', 'INTERNACIONAL', 'ACTIVO',
    'Ingenieria de Sistemas,Enfermeria,Psicologia,Administracion', 'PRESENCIAL,COIL,POSGRADO', FALSE, TRUE,
    '2024-07-01', '2028-07-01',
    'Exoneracion total de tasas academicas en Brasil, inmersion en investigacion y cursos de portugues para extranjeros.',
    'Movilidad internacional en el ecosistema universitario de Sao Paulo con oportunidades de pregrado y posgrado.',
    'https://www.unesp.br', 'arex@unesp.br'
),
(
    'CONV-INT-ESP-01', 'Universidad de Salamanca - Alianza Iberica (Proximamente)', 'Espana', 'Salamanca', 'INTERNACIONAL', 'INACTIVO',
    'TODAS', 'PRESENCIAL,POSGRADO,DOBLE_TITULACION', TRUE, TRUE,
    '2026-09-01', '2030-09-01',
    'Convenio europeo en fase final de suscripcion para movilidad presencial, posgrado y doble titulacion.',
    'Proximo convenio internacional UAI con Espana para ampliar la movilidad hacia Europa a partir del siguiente ciclo.',
    'https://www.usal.es', 'vinculacion@autonomadeica.edu.pe'
),

-- Nacionales (Peru: UNSLG, UCH, UTEA y Universidades del Norte del Peru)
(
    'CONV-NAC-PER-01', 'Universidad Nacional San Luis Gonzaga (UNSLG)', 'Peru', 'Ica', 'NACIONAL', 'ACTIVO',
    'TODAS', 'PRESENCIAL,COIL', FALSE, TRUE,
    '2024-01-10', '2028-12-31',
    'Movilidad interuniversitaria regional en Ica sin costo adicional de pension y uso compartido de laboratorios.',
    'Convenio nacional estrategico dentro de la region Ica para pasantias, investigacion y homologacion de asignaturas.',
    'https://www.unica.edu.pe', 'cooperacion@unica.edu.pe'
),
(
    'CONV-NAC-PER-02', 'Universidad de Ciencias y Humanidades (UCH)', 'Peru', 'Lima', 'NACIONAL', 'ACTIVO',
    'Ingenieria de Sistemas,Enfermeria,Psicologia,Contabilidad,Administracion', 'PRESENCIAL,COIL', FALSE, TRUE,
    '2024-02-01', '2027-12-31',
    'Intercambio semestral en Lima manteniendo la pension UAI y pasantias clinicas/tecnologicas.',
    'Convenio de movilidad nacional con la UCH para fortalecer competencias profesionales y redes en Lima.',
    'https://www.uch.edu.pe', 'vinculacion@uch.edu.pe'
),
(
    'CONV-NAC-PER-03', 'Universidad Tecnologica de los Andes (UTEA)', 'Peru', 'Abancay', 'NACIONAL', 'ACTIVO',
    'Ingenieria de Sistemas,Derecho,Contabilidad,Enfermeria', 'PRESENCIAL,COIL', FALSE, TRUE,
    '2024-03-15', '2027-12-31',
    'Exoneracion de pension en destino y movilidad cultural/academica en la macroregion sur.',
    'Convenio interuniversitario nacional con la UTEA para intercambio semestral y proyectos de responsabilidad social.',
    'https://www.utea.edu.pe', 'relaciones@utea.edu.pe'
),
(
    'CONV-NAC-PER-04', 'Red de Universidades del Norte del Peru (UNT / UPAO)', 'Peru', 'Trujillo', 'NACIONAL', 'ACTIVO',
    'TODAS', 'PRESENCIAL,COIL,POSGRADO', FALSE, TRUE,
    '2024-04-20', '2028-04-20',
    'Movilidad academica en el norte del Peru conservando tu pension UAI y pasantias de investigacion.',
    'Convenio marco con universidades aliadas del norte peruano (Trujillo y Piura) para intercambio estudiantil.',
    'https://www.unitru.edu.pe', 'movilidad.norte@autonomadeica.edu.pe'
);

-- 4. DESTINOS Y PROGRAMAS CON COSTOS REFERENCIALES EN USD (M06 / M10 / M11)
INSERT INTO destinos_programa (
    convenio_id, nombre_programa, pais, ciudad, modalidad, duracion_meses,
    idioma_requerido, nivel_ingles_minimo, pension_uai_mensual, pension_destino_mensual,
    costo_pasajes_ref, costo_alojamiento_mensual_ref, costo_alimentacion_mensual_ref,
    costo_transporte_mensual_ref, costo_seguro_ref, costo_visa_ref, costo_otros_ref,
    tipo_alojamiento, descripcion_academica, activo
) VALUES
(
    (SELECT id FROM convenios WHERE codigo = 'CONV-INT-CHL-01'),
    'Intercambio Semestral UBO Santiago - Pregrado', 'Chile', 'Santiago', 'PRESENCIAL', 5,
    'Espanol / Ingles Basico', 'A2', 200.00, 1500.00,
    420.00, 340.00, 220.00, 65.00, 180.00, 110.00, 150.00,
    'Residencia universitaria o habitacion compartida',
    'Semestre presencial con homologacion minima del 70% en Santiago de Chile.', TRUE
),
(
    (SELECT id FROM convenios WHERE codigo = 'CONV-INT-CHL-01'),
    'Doble Titulacion Internacional UAI - UBO', 'Chile', 'Santiago', 'DOBLE_TITULACION', 10,
    'Espanol / Ingles Intermedio', 'B1', 200.00, 1600.00,
    450.00, 340.00, 220.00, 65.00, 320.00, 140.00, 220.00,
    'Residencia universitaria',
    'Programa anual de doble grado academico con reconocimiento mutuo de creditos entre UAI y UBO.', TRUE
),
(
    (SELECT id FROM convenios WHERE codigo = 'CONV-INT-MEX-01'),
    'Intercambio Semestral UAG Guadalajara', 'Mexico', 'Guadalajara', 'PRESENCIAL', 5,
    'Espanol / Ingles Basico', 'A2', 200.00, 1600.00,
    620.00, 300.00, 200.00, 55.00, 200.00, 90.00, 160.00,
    'Casa de familia anfitriona / Departamento compartido',
    'Movilidad academica en Guadalajara con acceso a laboratorios de tecnologia y ciencias de la salud.', TRUE
),
(
    (SELECT id FROM convenios WHERE codigo = 'CONV-INT-COL-01'),
    'Programa COIL Internacional UCC Medellin (100% Virtual)', 'Colombia', 'Medellin', 'COIL', 4,
    'Espanol', 'NINGUNO', 200.00, 1400.00,
    0.00, 0.00, 0.00, 0.00, 0.00, 0.00, 0.00,
    'No aplica (Modalidad 100% virtual)',
    'Intercambio virtual colaborativo con certificacion internacional y costo de viaje cero.', TRUE
),
(
    (SELECT id FROM convenios WHERE codigo = 'CONV-INT-COL-01'),
    'Intercambio Presencial UCC Medellin', 'Colombia', 'Medellin', 'PRESENCIAL', 5,
    'Espanol', 'A1', 200.00, 1450.00,
    380.00, 260.00, 180.00, 45.00, 160.00, 75.00, 120.00,
    'Habitacion estudiantil cerca al campus',
    'Semestre presencial en Medellin con alta compatibilidad curricular para carreras UAI.', TRUE
),
(
    (SELECT id FROM convenios WHERE codigo = 'CONV-INT-BRA-01'),
    'Movilidad de Investigacion y Posgrado UNESP Sao Paulo', 'Brasil', 'Sao Paulo', 'POSGRADO', 6,
    'Portugues / Ingles Intermedio', 'B1', 200.00, 1650.00,
    540.00, 320.00, 210.00, 60.00, 210.00, 100.00, 180.00,
    'Moradia estudiantil / Pension universitaria',
    'Estancia academica en Sao Paulo orientada a proyectos de investigacion y posgrado.', TRUE
),
(
    (SELECT id FROM convenios WHERE codigo = 'CONV-INT-ECU-01'),
    'COIL Andino de Innovacion UTPL Loja', 'Ecuador', 'Loja', 'COIL', 4,
    'Espanol', 'NINGUNO', 200.00, 1400.00,
    0.00, 0.00, 0.00, 0.00, 0.00, 0.00, 0.00,
    'No aplica (Modalidad 100% virtual)',
    'Curso colaborativo internacional en linea con equipos mixtos Peru-Ecuador y costo de viaje cero.', TRUE
),
(
    (SELECT id FROM convenios WHERE codigo = 'CONV-NAC-PER-02'),
    'Movilidad Nacional UCH Lima', 'Peru', 'Lima', 'PRESENCIAL', 5,
    'Espanol', 'NINGUNO', 200.00, 480.00,
    40.00, 180.00, 140.00, 45.00, 40.00, 0.00, 60.00,
    'Habitacion universitaria en Lima Norte',
    'Intercambio nacional en Lima conservando la pension UAI.', TRUE
);

-- 5. CONVOCATORIAS 2026 (PERIODOS MARZO Y JUNIO)
INSERT INTO convocatorias (
    codigo, titulo, convenio_id, destino_programa_id, modalidad, periodo_semestral, anio,
    carreras_elegibles, ciclo_minimo, promedio_minimo, creditos_minimos, nivel_ingles_minimo,
    porcentaje_homologacion_minimo, vacantes_totales, vacantes_disponibles,
    fecha_apertura, fecha_cierre, estado, requisitos_texto, documentos_requeridos, destacada
) VALUES
(
    'CONV-2026-MAR-01', 'Movilidad Internacional Presencial - Univ. Bernardo O''Higgins (Chile)',
    (SELECT id FROM convenios WHERE codigo = 'CONV-INT-CHL-01'),
    (SELECT id FROM destinos_programa WHERE nombre_programa = 'Intercambio Semestral UBO Santiago - Pregrado'),
    'PRESENCIAL', 'MARZO', 2026,
    'TODAS', 6, 14.00, 100, 'A2', 70.00, 8, 6,
    '2026-01-10', '2026-12-28', 'PROXIMA_A_VENCER',
    'Estar matriculado desde el 6.o ciclo, promedio >= 14.0, minimo 70% de homologacion de cursos.',
    'Record Academico,DNI/Pasaporte,Carta de Motivacion,Propuesta de Homologacion,Certificado de Idioma', TRUE
),
(
    'CONV-2026-JUN-01', 'Intercambio Internacional Presencial - UAG Guadalajara (Mexico)',
    (SELECT id FROM convenios WHERE codigo = 'CONV-INT-MEX-01'),
    (SELECT id FROM destinos_programa WHERE nombre_programa = 'Intercambio Semestral UAG Guadalajara'),
    'PRESENCIAL', 'JUNIO', 2026,
    'Ingenieria de Sistemas,Administracion,Contabilidad,Derecho,Psicologia,Enfermeria', 6, 14.50, 105, 'A2', 70.00, 6, 5,
    '2026-03-01', '2027-02-15', 'ABIERTA',
    'Estudiante regular UAI entre 6.o y 10.o ciclo, buen rendimiento academico y carta de aval de escuela.',
    'Record Academico,Pasaporte Vigente,Carta de Motivacion,Plan de Homologacion (>=70%)', TRUE
),
(
    'CONV-2026-MAR-02', 'Programa COIL Virtual Certificado - UCC Medellin (Costo Viaje USD 0)',
    (SELECT id FROM convenios WHERE codigo = 'CONV-INT-COL-01'),
    (SELECT id FROM destinos_programa WHERE nombre_programa = 'Programa COIL Internacional UCC Medellin (100% Virtual)'),
    'COIL', 'MARZO', 2026,
    'TODAS', 6, 13.00, 90, 'NINGUNO', 70.00, 25, 22,
    '2026-01-15', '2027-01-20', 'ABIERTA',
    'Modalidad 100% virtual colaborativa sin costo de pasajes ni alojamiento. Ideal si buscas experiencia internacional con presupuesto ajustado.',
    'Ficha de Matricula,Record Academico,Carta de Compromiso COIL', TRUE
),
(
    'CONV-2026-JUN-02', 'Programa de Doble Titulacion UAI - UBO (Chile)',
    (SELECT id FROM convenios WHERE codigo = 'CONV-INT-CHL-01'),
    (SELECT id FROM destinos_programa WHERE nombre_programa = 'Doble Titulacion Internacional UAI - UBO'),
    'DOBLE_TITULACION', 'JUNIO', 2026,
    'Ingenieria de Sistemas,Administracion,Contabilidad', 7, 15.00, 130, 'B1', 75.00, 4, 4,
    '2026-04-01', '2027-03-10', 'ABIERTA',
    'Cursar 7.o ciclo en adelante, promedio minimo 15.0, ingles B1 y plan de homologacion >= 75%.',
    'Record Academico,Pasaporte,Certificado Ingles B1,Malla de Homologacion,Carta de Motivacion', TRUE
),
(
    'CONV-2026-JUN-03', 'Intercambio Presencial Medellin - UCC (Colombia)',
    (SELECT id FROM convenios WHERE codigo = 'CONV-INT-COL-01'),
    (SELECT id FROM destinos_programa WHERE nombre_programa = 'Intercambio Presencial UCC Medellin'),
    'PRESENCIAL', 'JUNIO', 2026,
    'TODAS', 6, 13.50, 100, 'A1', 70.00, 8, 7,
    '2026-03-10', '2027-01-30', 'ABIERTA',
    'Estudiante regular desde 6.o ciclo, promedio >= 13.5 y equivalencia curricular >= 70%.',
    'Record Academico,Pasaporte/DNI,Carta de Motivacion,Plan de Homologacion', FALSE
),
(
    'CONV-2026-MAR-03', 'Movilidad Nacional Presencial - UCH Lima (Peru)',
    (SELECT id FROM convenios WHERE codigo = 'CONV-NAC-PER-02'),
    (SELECT id FROM destinos_programa WHERE nombre_programa = 'Movilidad Nacional UCH Lima'),
    'PRESENCIAL', 'MARZO', 2026,
    'Ingenieria de Sistemas,Enfermeria,Psicologia,Contabilidad,Administracion', 6, 13.00, 95, 'NINGUNO', 70.00, 10, 9,
    '2026-01-20', '2026-12-26', 'PROXIMA_A_VENCER',
    'Movilidad nacional para estudiantes desde el 6.o ciclo en cualquiera de las sedes Chincha, Ica o Huacho.',
    'Record Academico,DNI,Carta de Motivacion,Propuesta de Homologacion', FALSE
);

-- 6. POSTULACION Y REGISTROS INICIALES REALES (PARA DEMOSTRAR KPIs REALES DESDE BD)
INSERT INTO postulaciones (
    codigo_postulacion, estudiante_id, convocatoria_id, estado,
    promedio_al_postular, ciclo_al_postular, porcentaje_homologacion_estimado,
    carta_motivacion, observaciones_coordinador, fecha_envio
) VALUES
(
    'POST-2026-0001',
    (SELECT id FROM usuarios WHERE email = 'estudiante@uai.edu.pe'),
    (SELECT id FROM convocatorias WHERE codigo = 'CONV-2026-MAR-01'),
    'EN_REVISION',
    15.80, 7, 80.00,
    'Deseo cursar un semestre en la Universidad Bernardo O''Higgins para fortalecer mi formacion en arquitectura de software y representacion estudiantil UAI.',
    'Expediente recibido correctamente. En evaluacion de malla de homologacion.',
    CURRENT_TIMESTAMP
),
(
    'POST-2026-0002',
    (SELECT id FROM usuarios WHERE email = 'estudiante@uai.edu.pe'),
    (SELECT id FROM convocatorias WHERE codigo = 'CONV-2026-MAR-02'),
    'APROBADA',
    15.80, 7, 100.00,
    'Postulo al programa COIL con la Universidad Cooperativa de Colombia para colaborar en proyectos internacionales de software.',
    'Aprobada por cumplir el 100% de requisitos academicos.',
    CURRENT_TIMESTAMP
);

-- 7. NOTIFICACIONES INICIALES REALES (M05)
INSERT INTO notificaciones (usuario_id, titulo, mensaje, tipo, enlace_destino, leida) VALUES
(
    (SELECT id FROM usuarios WHERE email = 'estudiante@uai.edu.pe'),
    'Convocatoria UBO Chile proxima a vencer',
    'La convocatoria CONV-2026-MAR-01 cierra pronto. Verifica tu expediente digital y tu homologacion minima del 70%.',
    'FECHA_LIMITE', '/convocatorias', FALSE
),
(
    (SELECT id FROM usuarios WHERE email = 'estudiante@uai.edu.pe'),
    'Postulacion POST-2026-0002 APROBADA',
    'Tu postulacion al Programa COIL Internacional UCC Medellin fue aprobada por la Coordinacion de Movilidad UAI.',
    'CAMBIO_ESTADO', '/postulaciones', FALSE
);

-- 8. SOLICITUD DE HOMOLOGACION INICIAL (M10)
INSERT INTO solicitudes_homologacion (
    codigo_solicitud, estudiante_id, convenio_id, postulacion_id, modalidad,
    carrera_uai, programa_destino, total_cursos_uai, cursos_equivalentes,
    porcentaje_homologacion, cumple_minimo_70, detalle_equivalencias_json,
    estado, observacion_academica
) VALUES
(
    'HOM-2026-0001',
    (SELECT id FROM usuarios WHERE email = 'estudiante@uai.edu.pe'),
    (SELECT id FROM convenios WHERE codigo = 'CONV-INT-CHL-01'),
    (SELECT id FROM postulaciones WHERE codigo_postulacion = 'POST-2026-0001'),
    'PRESENCIAL', 'Ingenieria de Sistemas', 'Ingenieria Civil Informatica - UBO',
    5, 4, 80.00, TRUE,
    '[{"uai":"Arquitectura de Software","destino":"Diseno de Software"},{"uai":"Base de Datos II","destino":"Sistemas de Bases de Datos"},{"uai":"Ingenieria Web","destino":"Desarrollo Web Avanzado"},{"uai":"Gestion de Proyectos TI","destino":"Gestion de Proyectos Informaticos"}]',
    'EN_REVISION',
    'Evaluacion preliminar favorable: cumple el minimo obligatorio del 70%.'
);

-- 9. EVENTO DE AUDITORIA INICIAL (M15)
INSERT INTO auditoria_logs (usuario_email, rol_usuario, accion, entidad, entidad_id, detalle, ip_origen) VALUES
('admin@uai.edu.pe', 'ADMIN', 'INICIALIZACION_SISTEMA', 'SISTEMA', 'V2', 'Carga inicial de convenios, destinos, convocatorias y cuentas demo UAI Global 2026.', '127.0.0.1');
