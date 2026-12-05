-- ============================================================
-- ARCHIVO: 02_seed_santacruz.sql
-- PROYECTO: Sistema de Gestión de Citas Médicas — MEDNUR
-- SUCURSAL: Equipetrol, Santa Cruz de la Sierra, Bolivia
-- OBJETIVO: Datos semilla realistas basados en el contexto local
-- ============================================================

USE db_mednur_equipetrol;
SET NAMES utf8mb4;

-- ============================================================
-- 1. ESPECIALIDADES MÉDICAS
-- ============================================================
INSERT INTO especialidad (nombre, descripcion, estado) VALUES
    ('Cardiología',       'Diagnóstico y tratamiento de enfermedades del corazón y sistema circulatorio', 1),
    ('Pediatría',         'Atención médica integral de infantes, niños y adolescentes hasta los 18 años', 1),
    ('Medicina General',  'Consulta primaria, prevención y diagnóstico inicial de enfermedades comunes', 1),
    ('Traumatología',     'Enfermedades y lesiones del sistema músculo-esquelético', 1),
    ('Ginecología',       'Salud reproductiva y aparato genital femenino', 1),
    ('Neurología',        'Enfermedades del sistema nervioso central y periférico', 1);

-- ============================================================
-- 2. PERSONAS — MÉDICOS (6 médicos de MEDNUR Equipetrol)
-- ============================================================
INSERT INTO persona (documento_identidad, nombres, apellidos, fecha_nacimiento, genero, telefono, email, tipo_persona) VALUES
    ('4512789SC', 'Roberto Carlos',   'Méndez Vaca',      '1978-03-15', 'M', '71034567', 'rmendez@mednur.bo',       'MEDICO'),
    ('6234981SC', 'Carla Alejandra',  'Salvatierra Peña', '1985-07-22', 'F', '70891234', 'csalvatierra@mednur.bo',  'MEDICO'),
    ('7891234SC', 'Miguel Ángel',     'Torrico Suárez',   '1972-11-08', 'M', '76123456', 'mtorrico@mednur.bo',      'MEDICO'),
    ('3456789SC', 'Alejandra María',  'Roca Gutiérrez',   '1990-05-30', 'F', '79345678', 'aroca@mednur.bo',         'MEDICO'),
    ('9123456SC', 'Fernando José',    'Vargas Ibáñez',    '1980-09-14', 'M', '71567890', 'fvargas@mednur.bo',       'MEDICO'),
    ('5678901SC', 'Patricia Elena',   'Flores Montaño',   '1983-02-28', 'F', '70789012', 'pflores@mednur.bo',       'MEDICO');

-- ============================================================
-- 3. MÉDICOS (referencia a personas recién insertadas)
-- ============================================================
INSERT INTO medico (id_persona, matricula_profesional, consultorio, id_especialidad, activo) VALUES
    (1, 'REG-SCZ-MED-1001', 'Consultorio 101', 1, 1),  -- Roberto Méndez → Cardiología
    (2, 'REG-SCZ-MED-1002', 'Consultorio 102', 2, 1),  -- Carla Salvatierra → Pediatría
    (3, 'REG-SCZ-MED-1003', 'Consultorio 201', 3, 1),  -- Miguel Torrico → Medicina General
    (4, 'REG-SCZ-MED-1004', 'Consultorio 202', 4, 1),  -- Alejandra Roca → Traumatología
    (5, 'REG-SCZ-MED-1005', 'Consultorio 203', 5, 1),  -- Fernando Vargas → Ginecología
    (6, 'REG-SCZ-MED-1006', 'Consultorio 301', 6, 1);  -- Patricia Flores → Neurología

-- ============================================================
-- 4. PERSONAS — PACIENTES (15 pacientes de Santa Cruz)
-- ============================================================
INSERT INTO persona (documento_identidad, nombres, apellidos, fecha_nacimiento, genero, telefono, email, tipo_persona) VALUES
    ('3918273SC', 'Alejandro',      'Roca Gutierrez',   '1990-04-12', 'M', '79812345', 'aroca.pac@gmail.com',     'PACIENTE'),
    ('5192837SC', 'Maria Fernanda', 'Suárez Vaca',      '1995-08-25', 'F', '76098765', 'mfsuarez@hotmail.com',    'PACIENTE'),
    ('7281920SC', 'Carlos Alberto', 'Durán Ribera',     '1978-12-03', 'M', '75315984', 'cduran@yahoo.com',        'PACIENTE'),
    ('4938271SC', 'Luciana',        'Montero Aguilar',  '2001-02-18', 'F', '71234567', 'lmontero@gmail.com',      'PACIENTE'),
    ('6172839SC', 'Diego Ernesto',  'Vázquez Paniagua', '1985-06-30', 'M', '76543210', 'dvazquez@gmail.com',      'PACIENTE'),
    ('8291047SC', 'Valentina',      'Chávez Medina',    '2003-11-07', 'F', '79012345', 'vchavez@outlook.com',     'PACIENTE'),
    ('1029384SC', 'Hugo Ramiro',    'Flores Ortiz',     '1965-03-22', 'M', '71098765', 'hflores.pac@gmail.com',   'PACIENTE'),
    ('3847291SC', 'Sofía Beatriz',  'Morales Castro',   '1998-09-14', 'F', '76789012', 'smorales@gmail.com',      'PACIENTE'),
    ('7362819SC', 'Rodrigo',        'Peña Villanueva',  '2010-01-05', 'M', '79876543', 'rpenafam@gmail.com',      'PACIENTE'),
    ('2938471SC', 'Ana Gabriela',   'Sandoval Cruz',    '1972-07-19', 'F', '75432109', 'asandoval@hotmail.com',   'PACIENTE'),
    ('5847362SC', 'Martín Fabio',   'Quiroga Zambrana', '1988-05-28', 'M', '71543210', 'mquiroga@gmail.com',      'PACIENTE'),
    ('8473920SC', 'Camila',         'Torres Aguirre',   '2005-10-15', 'F', '70654321', 'ctorres.pac@gmail.com',   'PACIENTE'),
    ('1839274SC', 'José Luis',      'Herbas Calvimontes','1955-08-02', 'M', '79765432', 'jherbas@gmail.com',       'PACIENTE'),
    ('4729381SC', 'Daniela',        'Ríos Bracamonte',  '1993-04-09', 'F', '76876543', 'drios@outlook.com',       'PACIENTE'),
    ('6384729SC', 'Pablo César',    'Cabrera Navia',    '1982-12-20', 'M', '71987654', 'pcabrera@gmail.com',      'PACIENTE');

-- ============================================================
-- 5. PACIENTES (referencia a personas 7-21 insertadas arriba)
-- ============================================================
INSERT INTO paciente (id_persona, numero_historia_clinica, direccion, contacto_emergencia, seguro_medico, activo) VALUES
    (7,  'HC-2024-001', 'Barrio Equipetrol Norte C/9 #145',         'Rosa Gutierrez - 79812346',    'Bisa Seguros',       1),
    (8,  'HC-2024-002', 'Av. San Blás #450, Barrio El Cristo',      'Jorge Suárez - 76098766',      'Alianza Seguros',    1),
    (9,  'HC-2024-003', 'Condominio Las Palmas Torre B Dpto 503',   'Carmen Ribera - 75315985',     'Nacional Seguros',   1),
    (10, 'HC-2024-004', 'Calle Sirari #80, Equipetrol Norte',       'Luis Aguilar - 71234568',      NULL,                 1),
    (11, 'HC-2024-005', 'Av. Roca y Coronado #230, Zona Norte',     'Elena Paniagua - 76543211',    'Bisa Seguros',       1),
    (12, 'HC-2024-006', 'Urb. Los Jardines Mz. 15 Lote 3',         'Pedro Medina - 79012346',      NULL,                 1),
    (13, 'HC-2024-007', 'Av. Piraí #670, Plan Tres Mil',            'Lucia Ortiz - 71098766',       'Seguros Illimani',   1),
    (14, 'HC-2024-008', 'Calle Cochabamba #190, Casco Viejo',       'Mario Castro - 76789013',      'Alianza Seguros',    1),
    (15, 'HC-2024-009', 'Barrio Hamacas Lote 25',                   'Sandra Villanueva - 79876544', NULL,                 1),
    (16, 'HC-2024-010', 'Av. Monseñor Rivero #340',                 'Carlos Cruz - 75432110',       'Bisa Seguros',       1),
    (17, 'HC-2024-011', 'Urb. Las Américas Casa 118',               'Rosa Zambrana - 71543211',     'Nacional Seguros',   1),
    (18, 'HC-2024-012', 'Barrio Villa Olímpica C/3 #22',            'Juan Aguirre - 70654322',      NULL,                 1),
    (19, 'HC-2024-013', 'Av. Alemana #1200, Equipetrol Sur',        'María Calvimontes - 79765433', 'Bisa Seguros',       1),
    (20, 'HC-2024-014', 'Calle España #55, Centro',                 'Daniel Bracamonte - 76876544', 'Seguros Illimani',   1),
    (21, 'HC-2024-015', 'Urb. Equipetrol Norte C/15 #890',          'Gloria Navia - 71987655',      'Alianza Seguros',    1);

-- ============================================================
-- 6. HORARIOS DE ATENCIÓN
-- ============================================================
INSERT INTO horario_atencion (id_medico, dia_semana, hora_inicio, hora_fin, duracion_cita_min, activo) VALUES
    -- Cardiología (Dr. Méndez) — Lunes y Miércoles mañana
    (1, 'LUNES',     '08:00:00', '12:00:00', 30, 1),
    (1, 'MIERCOLES', '08:00:00', '12:00:00', 30, 1),
    (1, 'VIERNES',   '14:00:00', '18:00:00', 30, 1),
    -- Pediatría (Dra. Salvatierra) — Martes y Jueves
    (2, 'MARTES',    '08:00:00', '13:00:00', 20, 1),
    (2, 'JUEVES',    '08:00:00', '13:00:00', 20, 1),
    (2, 'SABADO',    '09:00:00', '12:00:00', 20, 1),
    -- Medicina General (Dr. Torrico)
    (3, 'LUNES',     '07:00:00', '12:00:00', 20, 1),
    (3, 'MARTES',    '14:00:00', '18:00:00', 20, 1),
    (3, 'MIERCOLES', '07:00:00', '12:00:00', 20, 1),
    (3, 'JUEVES',    '14:00:00', '18:00:00', 20, 1),
    (3, 'VIERNES',   '07:00:00', '12:00:00', 20, 1),
    -- Traumatología (Dra. Roca)
    (4, 'LUNES',     '14:00:00', '18:00:00', 30, 1),
    (4, 'MIERCOLES', '14:00:00', '18:00:00', 30, 1),
    (4, 'VIERNES',   '08:00:00', '12:00:00', 30, 1),
    -- Ginecología (Dr. Vargas)
    (5, 'MARTES',    '08:00:00', '12:00:00', 30, 1),
    (5, 'JUEVES',    '14:00:00', '18:00:00', 30, 1),
    -- Neurología (Dra. Flores)
    (6, 'MIERCOLES', '14:00:00', '18:00:00', 45, 1),
    (6, 'VIERNES',   '14:00:00', '18:00:00', 45, 1);

-- ============================================================
-- 7. CATÁLOGO DE COSTOS (tarifas en Bolivianos)
-- ============================================================
INSERT INTO catalogo_costo (nombre_concepto, monto_base, descripcion, estado) VALUES
    ('Consulta Cardiológica',          350.00, 'Consulta con especialista en Cardiología — incluye electrocardiograma básico', 1),
    ('Consulta Pediátrica',            250.00, 'Consulta pediátrica general — incluye valoración completa del desarrollo', 1),
    ('Consulta Medicina General',      200.00, 'Consulta de medicina general y atención primaria', 1),
    ('Consulta Traumatológica',        300.00, 'Consulta de traumatología — incluye evaluación radiológica si requiere', 1),
    ('Consulta Ginecológica',          280.00, 'Consulta ginecológica — incluye Papanicolau o ecografía básica', 1),
    ('Consulta Neurológica',           380.00, 'Consulta neurológica — incluye evaluación cognitiva básica', 1),
    ('Control / Seguimiento',          150.00, 'Control de paciente ya registrado — sin procedimientos adicionales', 1),
    ('Ecografía Abdominal',            450.00, 'Estudio ecográfico abdominal completo', 1),
    ('Electrocardiograma',             180.00, 'ECG de 12 derivaciones con interpretación médica', 1),
    ('Radiografía Simple',             220.00, 'Radiografía digital simple (cualquier región anatómica)', 1);

-- ============================================================
-- 8. USUARIOS DEL SISTEMA (contraseñas hasheadas SHA-256 + salt)
-- Contraseñas de prueba:
--   admin           -> Admin123!   (ADMINISTRADOR)
--   recepcion1      -> Recep456@   (RECEPCION)
--   dr.mendez       -> Medico789#  (MEDICO)
--   dra.salvatierra -> Medico789#  (MEDICO)
-- ============================================================
-- Formato compatible con PasswordUtils.hashPassword(password, salt): SHA2(CONCAT(password, salt), 256)
INSERT INTO usuario (username, password_hash, salt, id_rol, id_persona, activo) VALUES
    ('admin',           SHA2(CONCAT('Admin123!',  'mednur_salt_admin_2024'), 256), 'mednur_salt_admin_2024', 1, NULL, 1),
    ('recepcion1',      SHA2(CONCAT('Recep456@',  'mednur_salt_recep_2024'), 256), 'mednur_salt_recep_2024', 2, NULL, 1),
    ('dr.mendez',       SHA2(CONCAT('Medico789#', 'mednur_salt_med1_2024'),  256), 'mednur_salt_med1_2024',  3, 1,    1),
    ('dra.salvatierra', SHA2(CONCAT('Medico789#', 'mednur_salt_med2_2024'),  256), 'mednur_salt_med2_2024',  3, 2,    1);

-- ============================================================
-- 9. CITAS MÉDICAS (historial de 20 citas)
-- ============================================================
INSERT INTO cita (id_paciente, id_medico, id_horario, id_estado, fecha_cita, hora_cita, motivo_consulta, registrado_por) VALUES
    -- Citas ATENDIDAS (historial)
    (7,  1, 1, 3, '2026-10-06', '08:00:00', 'Dolor en el pecho y palpitaciones frecuentes',       2),
    (8,  2, 4, 3, '2026-10-07', '08:20:00', 'Control de crecimiento y vacunación',                2),
    (9,  3, 7, 3, '2026-10-07', '07:00:00', 'Fiebre persistente por 3 días y tos seca',           2),
    (10, 4,12, 3, '2026-10-08', '14:00:00', 'Dolor lumbar crónico post-accidente laboral',        2),
    (11, 5,15, 3, '2026-10-08', '08:00:00', 'Control prenatal — 2do trimestre',                   2),
    (12, 6,17, 3, '2026-10-09', '14:00:00', 'Cefaleas migrañosas recurrentes',                    2),
    (13, 1, 2, 3, '2026-10-15', '08:00:00', 'Hipertensión arterial — control mensual',            2),
    (14, 2, 5, 3, '2026-10-15', '09:00:00', 'Fiebre y vómitos en niña de 8 años',                2),
    (15, 3, 8, 3, '2026-10-20', '14:00:00', 'Dolor de garganta recurrente',                      2),
    (16, 4,13, 3, '2026-10-21', '14:00:00', 'Esguince de tobillo grado II',                      2),
    -- Citas CONFIRMADAS (próximas)
    (17, 1, 3, 2, '2026-11-28', '14:00:00', 'Seguimiento post-cateterismo cardíaco',              2),
    (18, 2, 6, 2, '2026-11-29', '09:00:00', 'Control de asma infantil — 6 meses',                2),
    (19, 5,16, 2, '2026-11-29', '08:00:00', 'Revisión ginecológica anual',                       2),
    -- Citas PROGRAMADAS (futuras)
    (20, 3, 9, 1, '2026-12-01', '07:20:00', 'Consulta por diabetes tipo 2 — primera vez',        2),
    (21, 6,18, 1, '2026-12-05', '14:00:00', 'Dolor de cabeza y problemas de memoria',            2),
    (7,  4,14, 1, '2026-12-08', '08:00:00', 'Control ortopédico rodilla derecha',                2),
    (9,  1, 1, 1, '2026-12-10', '08:30:00', 'Electrocardiograma de control',                     2),
    -- Citas CANCELADAS
    (10, 2, 5, 4, '2026-10-22', '08:40:00', 'Control pediátrico — cancelado por el paciente',    2),
    (11, 3,10, 4, '2026-10-23', '14:20:00', 'Consulta gripal — cancelada por mejoría',           2),
    -- Cita NO_ASISTIO
    (12, 1, 2, 5, '2026-10-29', '08:30:00', 'Control cardiológico — paciente no se presentó',   2);

-- ============================================================
-- 10. HISTORIAS CLÍNICAS
-- ============================================================
INSERT INTO historia_clinica (id_paciente, antecedentes_personales, antecedentes_familiares, alergias, observaciones_generales) VALUES
    (7,  'HTA diagnosticada 2020. Dislipidemia. Tabaquismo ex-fumador.',
         'Padre falleció IAM. Madre con HTA.',
         'Ninguna conocida',
         'Paciente con buen apego al tratamiento antihipertensivo.'),
    (8,  'Sin antecedentes patológicos relevantes.',
         'Abuela materna con diabetes tipo 2.',
         'Penicilina (rash cutáneo)',
         'Desarrollo psicomotor normal para la edad.'),
    (9,  'Infecciones respiratorias recurrentes en infancia.',
         'Sin antecedentes familiares relevantes.',
         'Ibuprofeno (crisis asmática)',
         'Paciente con trabajo en área de polvo.'),
    (10, 'Lumbalgia crónica post-accidente laboral 2022. Sobrepeso (IMC 28.5).',
         'Sin antecedentes relevantes.',
         'Ninguna conocida',
         'Fisioterapia en curso.'),
    (11, 'Embarazo de 20 semanas. G2P1A0.',
         'Madre con pre-eclampsia.',
         'Ninguna conocida',
         'Control prenatal en curso — riesgo obstétrico bajo.'),
    (12, 'Migraña crónica diagnosticada 2019. Ansiedad leve.',
         'Madre con migraña.',
         'Aspirina (gastritis)',
         'Responde bien a sumatriptán.'),
    (13, 'HTA diagnosticada 2015. Hipotiroidismo. DM tipo 2.',
         'Dos hermanos con DM tipo 2.',
         'Sulfas',
         'Paciente mayor adulto con múltiples comorbilidades.'),
    (14, 'Sin antecedentes patológicos relevantes.',
         'Sin antecedentes familiares relevantes.',
         'Ninguna conocida',
         'Niña con desarrollo normal.'),
    (15, 'Amigdalitis de repetición (4 episodios/año).',
         'Sin antecedentes relevantes.',
         'Ninguna conocida',
         'Candidata a amigdalectomía.'),
    (16, 'Deportista amateur. Sin enfermedades crónicas.',
         'Sin antecedentes relevantes.',
         'Ninguna conocida',
         'Esguince recurrente del tobillo derecho.');

-- ============================================================
-- 11. CONSULTAS MÉDICAS (para las citas ATENDIDAS id_cita 1-10)
-- ============================================================
INSERT INTO consulta_medica (id_cita, id_historia_clinica, sintomas, diagnostico, tratamiento_recetado, observaciones) VALUES
    (1, 1, 'Palpitaciones, dolor precordial irradiado al brazo izquierdo, sudoración',
           'Angina estable. HTA controlada.',
           'Atenolol 50mg/día, Aspirina 100mg/día, dieta hiposódica, control en 30 días',
           'ECG: ritmo sinusal, sin cambios ST. Derivar a hemodinamia si persiste dolor.'),
    (2, 2, 'Retraso en talla para la edad. Falta de apetito ocasional.',
           'Talla baja constitucional. Desarrollo psicomotor normal.',
           'Suplemento vitamínico pediátrico, dieta enriquecida en proteínas',
           'Prox. control en 2 meses. Vacuna neumocócica aplicada.'),
    (3, 3, 'Fiebre 38.5°C, tos productiva, odinofagia, malestar general',
           'Faringoamigdalitis bacteriana aguda.',
           'Amoxicilina 500mg c/8h por 7 días, Paracetamol 500mg c/6h, reposo relativo',
           'Cultivo faríngeo enviado. Control si no mejora en 72h.'),
    (4, 4, 'Dolor lumbar irradiado a pierna derecha (EVA 7/10), parestesias',
           'Hernia discal L4-L5 con radiculopatía derecha.',
           'Ibuprofeno 600mg c/8h, Tramadol 50mg SOS, fisioterapia 3x semana por 4 semanas',
           'Solicita RMN columna lumbar. Evitar cargar peso mayor a 5kg.'),
    (5, 5, 'Sin molestias. Movimientos fetales presentes. PA 110/70.',
           'Embarazo de 20 semanas. Feto en posición cefálica. Desarrollo normal.',
           'Hierro 60mg/día, Ácido fólico 1mg/día, Calcio 1000mg/día',
           'Ecosonograma de 2do trimestre: feto normal, sin malformaciones. Prox. control 24 sem.'),
    (6, 6, 'Cefalea pulsátil hemicraneal derecha (EVA 8/10), fotofobia, náuseas',
           'Migraña sin aura. Episodio agudo.',
           'Sumatriptán 50mg VO dosis única, Metoclopramida 10mg, reposo en oscuridad',
           'Propranolol 40mg/día como profilaxis. Llevar diario de cefaleas.'),
    (7, 7, 'PA 155/95 mmHg, cefalea occipital leve',
           'HTA primaria descompensada. Hiperglucemia leve (glucosa 142 mg/dL).',
           'Enalapril 10mg/día, Metformina 500mg c/12h, control de glucosa en ayunas',
           'Derivar a nutricionista. Prox. HbA1c. Control en 15 días.'),
    (8, 8, 'Fiebre 39°C, vómitos 3 veces, diarrea acuosa, decaimiento general',
           'Gastroenteritis aguda. Deshidratación leve.',
           'Suero de rehidratación oral, Ondansetrón 4mg c/8h, dieta blanda progresiva',
           'Se orienta a la madre sobre signos de alarma de deshidratación grave.'),
    (9, 9, 'Dolor de garganta, odinofagia intensa, fiebre 38°C, ganglios cervicales palpables',
           'Amigdalitis crónica reagudizada. Cuarto episodio en el año.',
           'Penicilina V 500mg c/6h por 10 días, Ibuprofeno 400mg c/8h, gárgaras con agua tibia',
           'Se confirma indicación de amigdalectomía. Derivar a ORL.'),
    (10,10, 'Dolor, edema e inestabilidad en tobillo derecho. No puede apoyar',
            'Esguince de tobillo grado II (ligamento peroneo-astragalino anterior).',
            'Vendaje funcional, Ibuprofeno 600mg c/8h, Crioterapia 15min c/4h, elevación',
            'Reposo relativo 2 semanas. Radiografía descarta fractura. Fisioterapia tras 72h.');

-- ============================================================
-- 12. CUENTAS POR COBRAR (para las 20 citas)
-- ============================================================
INSERT INTO cuenta_por_cobrar (id_cita, id_costo, id_paciente, monto_total, saldo_pendiente, id_estado_pago) VALUES
    -- Citas atendidas — pagadas o parcialmente pagadas
    (1,  1,  7,  350.00,   0.00, 3),   -- Cardiológica — PAGADO
    (2,  2,  8,  250.00,   0.00, 3),   -- Pediátrica — PAGADO
    (3,  3,  9,  200.00,   0.00, 3),   -- Medicina General — PAGADO
    (4,  4,  10, 300.00, 100.00, 2),   -- Traumatológica — PAGADO_PARCIAL
    (5,  5,  11, 280.00,   0.00, 3),   -- Ginecológica — PAGADO (seguro médico)
    (6,  6,  12, 380.00, 380.00, 1),   -- Neurológica — PENDIENTE
    (7,  1,  13, 350.00,   0.00, 3),   -- Cardiológica — PAGADO
    (8,  2,  14, 250.00, 125.00, 2),   -- Pediátrica — PAGADO_PARCIAL
    (9,  7,  15, 150.00,   0.00, 3),   -- Control — PAGADO
    (10, 4,  16, 300.00,   0.00, 3),   -- Traumatológica — PAGADO
    -- Citas confirmadas — pendientes de pago
    (11, 7,  17, 350.00, 350.00, 1),   -- Cardiológica — PENDIENTE
    (12, 2,  18, 250.00, 250.00, 1),   -- Pediátrica — PENDIENTE
    (13, 5,  19, 280.00, 280.00, 1),   -- Ginecológica — PENDIENTE
    -- Citas programadas
    (14, 3,  20, 200.00, 200.00, 1),
    (15, 6,  21, 380.00, 380.00, 1),
    (16, 4,   7, 300.00, 300.00, 1),
    (17, 9,   9, 180.00, 180.00, 1),
    -- Citas canceladas — ANULADAS
    (18, 2,  10, 250.00,   0.00, 4),
    (19, 3,  11, 200.00,   0.00, 4),
    -- NO_ASISTIO — ANULADA
    (20, 1,  12, 350.00,   0.00, 4);

-- ============================================================
-- 13. PAGOS REALIZADOS
-- ============================================================
INSERT INTO pago (id_cuenta, monto_pagado, id_metodo_pago, fecha_pago, numero_comprobante, registrado_por) VALUES
    (1,  350.00, 2, '2026-10-06 09:30:00', 'COMP-TD-001001', 2),  -- Tarjeta débito
    (2,  250.00, 1, '2026-10-07 09:00:00', 'COMP-EF-001002', 2),  -- Efectivo
    (3,  200.00, 1, '2026-10-07 08:00:00', 'COMP-EF-001003', 2),  -- Efectivo
    (4,  200.00, 3, '2026-10-08 15:00:00', 'COMP-TC-001004', 2),  -- Tarjeta crédito (parcial)
    (5,  280.00, 5, '2026-10-08 09:00:00', 'COMP-SM-001005', 2),  -- Seguro médico
    (7,  350.00, 4, '2026-10-15 09:30:00', 'COMP-TR-001006', 2),  -- Transferencia
    (8,  125.00, 1, '2026-10-15 10:00:00', 'COMP-EF-001007', 2),  -- Efectivo (parcial)
    (9,  150.00, 1, '2026-10-20 15:00:00', 'COMP-EF-001008', 2),  -- Efectivo
    (10, 300.00, 2, '2026-10-21 15:30:00', 'COMP-TD-001009', 2);  -- Tarjeta débito

SELECT 'Datos semilla de Santa Cruz cargados exitosamente.' AS resultado;
SELECT COUNT(*) AS total_personas    FROM persona;
SELECT COUNT(*) AS total_medicos     FROM medico;
SELECT COUNT(*) AS total_pacientes   FROM paciente;
SELECT COUNT(*) AS total_citas       FROM cita;
SELECT COUNT(*) AS total_consultas   FROM consulta_medica;
SELECT COUNT(*) AS total_pagos       FROM pago;
