-- ============================================================
-- ARCHIVO: 00_evolucion_normalizacion_0fn_a_bcnf.sql
-- PROYECTO: Sistema de Gestión de Citas Médicas — MEDNUR
-- SUCURSAL: Equipetrol, Santa Cruz de la Sierra, Bolivia
-- OBJETIVO: Documentar la evolución de normalización 0FN → BCNF
-- ============================================================

-- ============================================================
-- ETAPA 0FN — TABLA DESNORMALIZADA (Forma No Normal)
-- Todos los datos de una cita médica en una sola tabla
-- Problemas: grupos repetitivos, redundancia total
-- ============================================================
/*
CREATE TABLE IF NOT EXISTS citas_desnormalizada_0fn (
    id_registro        INT,
    -- Datos del Paciente (repetidos en cada cita)
    nombre_paciente    VARCHAR(200),
    apellido_paciente  VARCHAR(200),
    ci_paciente        VARCHAR(20),
    fecha_nac_paciente DATE,
    genero_paciente    VARCHAR(10),
    telefono_paciente  VARCHAR(30),
    email_paciente     VARCHAR(100),
    direccion_paciente VARCHAR(200),
    nro_historia       VARCHAR(50),
    contacto_emergencia VARCHAR(200),
    seguro_medico      VARCHAR(100),
    -- Datos del Médico (repetidos en cada cita)
    nombre_medico      VARCHAR(200),
    apellido_medico    VARCHAR(200),
    ci_medico          VARCHAR(20),
    matricula_prof     VARCHAR(50),
    consultorio        VARCHAR(50),
    especialidad       VARCHAR(100),  -- Dato no atómico: "Cardiología, Medicina Interna"
    horario_lun        VARCHAR(50),   -- Grupos repetitivos: horario_lun, horario_mar, ...
    horario_mar        VARCHAR(50),
    horario_mie        VARCHAR(50),
    -- Datos de la Cita
    fecha_cita         DATE,
    hora_cita          TIME,
    motivo_consulta    TEXT,
    estado_cita        VARCHAR(30),
    -- Datos de Consulta (opcionales, en la misma fila)
    sintomas           TEXT,
    diagnostico        TEXT,
    tratamiento        TEXT,
    observaciones      TEXT,
    -- Datos de Cobro (múltiples conceptos en un campo)
    conceptos_cobro    VARCHAR(500),  -- "Consulta:350;Examen:200" NO ATÓMICO
    monto_total        DECIMAL(10,2),
    saldo_pendiente    DECIMAL(10,2),
    estado_pago        VARCHAR(30),
    metodo_pago        VARCHAR(50),   -- Puede ser múltiple: "EFECTIVO,TARJETA"
    fecha_pago         DATETIME,
    comprobante        VARCHAR(100)
);
*/

-- ============================================================
-- ETAPA 1FN — PRIMERA FORMA NORMAL
-- Reglas: eliminar grupos repetitivos, valores atómicos,
--         identificar clave primaria, eliminar multivaluados
-- Problema resuelto: especialidades múltiples → tabla separada
--                    horarios → tabla separada
--                    conceptos_cobro → tabla separada
-- Problema pendiente: dependencias parciales
-- ============================================================
/*
CREATE TABLE IF NOT EXISTS citas_1fn (
    id_registro         INT PRIMARY KEY,
    ci_paciente         VARCHAR(20),
    nombre_paciente     VARCHAR(100),
    apellido_paciente   VARCHAR(100),
    fecha_nac_paciente  DATE,
    genero_paciente     VARCHAR(10),
    telefono_paciente   VARCHAR(30),
    email_paciente      VARCHAR(100),
    nro_historia        VARCHAR(50),
    ci_medico           VARCHAR(20),
    nombre_medico       VARCHAR(100),
    apellido_medico     VARCHAR(100),
    matricula_prof      VARCHAR(50),
    consultorio         VARCHAR(50),
    id_especialidad     INT,          -- FK separada (atómica)
    nombre_especialidad VARCHAR(100),
    id_horario          INT,
    dia_semana          VARCHAR(15),
    hora_inicio         TIME,
    hora_fin            TIME,
    duracion_min        INT,
    fecha_cita          DATE,
    hora_cita           TIME,
    motivo_consulta     TEXT,
    estado_cita         VARCHAR(30),
    sintomas            TEXT,
    diagnostico         TEXT,
    tratamiento         TEXT,
    observaciones       TEXT,
    id_concepto         INT,
    nombre_concepto     VARCHAR(150),
    monto_base          DECIMAL(10,2),
    monto_total         DECIMAL(10,2),
    saldo_pendiente     DECIMAL(10,2),
    estado_pago         VARCHAR(30),
    metodo_pago         VARCHAR(30),  -- Ahora atómico (un solo método)
    fecha_pago          DATETIME,
    comprobante         VARCHAR(100)
);
*/

-- ============================================================
-- ETAPA 2FN — SEGUNDA FORMA NORMAL
-- Reglas: eliminar dependencias parciales de la clave primaria
-- Separamos entidades independientes: Paciente, Médico,
-- Especialidad, HorarioAtencion, CatalogoCosto
-- Problema pendiente: dependencias transitivas
-- ============================================================
/*
-- PK: id_cita (simple, eliminadas las dependencias parciales)
CREATE TABLE paciente_2fn (
    ci_paciente          VARCHAR(20) PRIMARY KEY,
    nombre               VARCHAR(100), apellido VARCHAR(100),
    fecha_nacimiento     DATE,         genero VARCHAR(10),
    telefono             VARCHAR(30),  email VARCHAR(100),
    nro_historia_clinica VARCHAR(50),  contacto_emergencia VARCHAR(200),
    seguro_medico        VARCHAR(100), nombre_especialidad VARCHAR(100) -- transitiva pendiente
);

CREATE TABLE medico_2fn (
    ci_medico            VARCHAR(20) PRIMARY KEY,
    nombre               VARCHAR(100), apellido VARCHAR(100),
    matricula_profesional VARCHAR(50), consultorio VARCHAR(50),
    id_especialidad      INT,          nombre_especialidad VARCHAR(100) -- transitiva pendiente
);

CREATE TABLE cita_2fn (
    id_cita         INT PRIMARY KEY,
    ci_paciente     VARCHAR(20),   -- FK → paciente
    ci_medico       VARCHAR(20),   -- FK → medico
    id_horario      INT,           -- FK → horario
    fecha_cita      DATE,          hora_cita TIME,
    motivo_consulta TEXT,          estado_cita VARCHAR(30),
    fecha_registro  DATETIME
);
*/

-- ============================================================
-- ETAPA 3FN — TERCERA FORMA NORMAL
-- Reglas: eliminar dependencias transitivas
-- Se separa: Especialidad (nombre_especialidad → id_especialidad)
--            ConsultaMedica (separada de Cita)
--            CuentaPorCobrar y Pago (separados)
-- Problema pendiente: posibles determinantes no claves (BCNF)
-- ============================================================
/*
CREATE TABLE especialidad_3fn (
    id_especialidad INT PRIMARY KEY,
    nombre          VARCHAR(100),
    descripcion     TEXT,
    estado          BOOLEAN
);

CREATE TABLE persona_3fn (
    id_persona           INT AUTO_INCREMENT PRIMARY KEY,
    ci                   VARCHAR(20) UNIQUE,
    nombres              VARCHAR(100),
    apellidos            VARCHAR(100),
    fecha_nacimiento     DATE,
    genero               VARCHAR(10),
    telefono             VARCHAR(30),
    email                VARCHAR(100)
);

CREATE TABLE paciente_3fn (
    id_persona           INT PRIMARY KEY,  -- FK → persona
    nro_historia_clinica VARCHAR(50) UNIQUE,
    direccion            VARCHAR(200),
    contacto_emergencia  VARCHAR(200),
    seguro_medico        VARCHAR(100)
);

CREATE TABLE medico_3fn (
    id_persona            INT PRIMARY KEY,  -- FK → persona
    matricula_profesional VARCHAR(50) UNIQUE,
    consultorio           VARCHAR(50),
    id_especialidad       INT  -- FK → especialidad
);

CREATE TABLE cita_3fn (
    id_cita         INT AUTO_INCREMENT PRIMARY KEY,
    id_paciente     INT,  -- FK → paciente
    id_medico       INT,  -- FK → medico
    id_horario      INT,  -- FK → horario_atencion
    fecha_cita      DATE, hora_cita TIME,
    motivo_consulta TEXT, estado_cita VARCHAR(30),
    fecha_registro  DATETIME
);

CREATE TABLE consulta_medica_3fn (
    id_consulta          INT AUTO_INCREMENT PRIMARY KEY,
    id_cita              INT UNIQUE,  -- FK → cita (1:1)
    fecha_atencion       DATETIME,
    sintomas             TEXT,
    diagnostico          TEXT,
    tratamiento_recetado TEXT,
    observaciones        TEXT
    -- pendiente: separar historia_clinica para BCNF
);
*/

-- ============================================================
-- ETAPA BCNF — FORMA NORMAL DE BOYCE-CODD (Modelo Final)
-- Reglas: todo determinante debe ser superclave
-- Cambios respecto a 3FN:
--   1. HistoriaClinica separada (paciente → historia, no transitiva)
--   2. ConsultaMedica referencia HistoriaClinica (no al paciente directamente)
--   3. Tablas de catálogo para enumeraciones (EstadoCita, MetodoPago, etc.)
--   4. Usuario vinculado a Persona (no duplica atributos)
--   5. LogAuditoria completo con datos_anteriores/datos_nuevos
-- Ver implementación completa en: 01_schema_bcnf.sql
-- ============================================================

SELECT 'Evolución 0FN → BCNF documentada. Ver script 01_schema_bcnf.sql para el modelo final.' AS info;
