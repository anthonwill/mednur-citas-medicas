-- ============================================================
-- ARCHIVO: 01_schema_bcnf.sql
-- PROYECTO: Sistema de Gestión de Citas Médicas — MEDNUR
-- SUCURSAL: Equipetrol, Santa Cruz de la Sierra, Bolivia
-- MODELO: BCNF (Boyce-Codd Normal Form)
-- MOTOR: MySQL 8.0.46  |  localhost:3306
-- ============================================================

SET NAMES utf8mb4;
SET time_zone = '-04:00';

-- Crear y seleccionar la base de datos
DROP DATABASE IF EXISTS db_mednur_equipetrol;
CREATE DATABASE db_mednur_equipetrol
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE db_mednur_equipetrol;

-- Desactivar FK checks durante creación inicial
SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- CAPA 1: SEGURIDAD Y AUDITORÍA
-- ============================================================

-- Tabla: rol_usuario (catálogo para enum RolUsuario)
CREATE TABLE rol_usuario (
    id_rol   INT          NOT NULL AUTO_INCREMENT,
    nombre   VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_rol_usuario PRIMARY KEY (id_rol),
    CONSTRAINT uq_rol_nombre  UNIQUE (nombre),
    CONSTRAINT ck_rol_nombre  CHECK  (nombre IN ('ADMINISTRADOR','RECEPCION','MEDICO'))
) COMMENT='Catálogo de roles del sistema (BCNF: cada rol es único determinante)';

INSERT INTO rol_usuario (nombre) VALUES
    ('ADMINISTRADOR'),
    ('RECEPCION'),
    ('MEDICO');

-- Tabla: usuario
-- Vinculado opcionalmente a persona (médico o recepcionista real)
-- BCNF: username determina todas las demás columnas (clave candidata)
CREATE TABLE usuario (
    id_usuario     INT          NOT NULL AUTO_INCREMENT,
    username       VARCHAR(50)  NOT NULL,
    password_hash  VARCHAR(255) NOT NULL COMMENT 'SHA-256 con salt hexadecimal',
    salt           VARCHAR(64)  NOT NULL COMMENT 'Salt aleatorio para hash',
    id_rol         INT          NOT NULL,
    id_persona     INT          NULL     COMMENT 'Vínculo opcional a Persona real',
    activo         TINYINT(1)   NOT NULL DEFAULT 1,
    ultimo_acceso  DATETIME     NULL,
    created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_usuario   PRIMARY KEY (id_usuario),
    CONSTRAINT uq_username  UNIQUE (username),
    CONSTRAINT fk_usr_rol   FOREIGN KEY (id_rol) REFERENCES rol_usuario(id_rol)
) COMMENT='Usuarios del sistema con autenticación segura (SHA-256+salt)';

-- Tabla: log_auditoria
-- Registra TODAS las operaciones INSERT/UPDATE/DELETE del sistema
-- BCNF: id_log es la única clave; sin dependencias transitivas
CREATE TABLE log_auditoria (
    id_log              INT           NOT NULL AUTO_INCREMENT,
    id_usuario          INT           NULL     COMMENT 'Usuario que realizó la operación',
    usuario_responsable VARCHAR(50)   NULL     COMMENT 'username en el momento del log',
    tabla_afectada      VARCHAR(60)   NOT NULL,
    operacion           VARCHAR(10)   NOT NULL COMMENT 'INSERT, UPDATE, DELETE, LOGIN',
    registro_id         INT           NULL     COMMENT 'PK del registro afectado',
    datos_anteriores    TEXT          NULL     COMMENT 'Estado antes de la operación',
    datos_nuevos        TEXT          NULL     COMMENT 'Estado después de la operación',
    ip_cliente          VARCHAR(45)   NULL,
    fecha_hora          DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_log_auditoria PRIMARY KEY (id_log),
    CONSTRAINT ck_log_operacion CHECK (operacion IN ('INSERT','UPDATE','DELETE','LOGIN','LOGOUT')),
    CONSTRAINT fk_log_usuario   FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario) ON DELETE SET NULL
) COMMENT='Log de auditoría completo según diagrama UML MEDNUR';

-- ============================================================
-- CAPA 2: DOMINIO — PERSONAS
-- ============================================================

-- Tabla: persona (abstracta en UML → tabla base en BD)
-- BCNF: documento_identidad es clave candidata; id_persona es PK artificial
CREATE TABLE persona (
    id_persona          INT          NOT NULL AUTO_INCREMENT,
    documento_identidad VARCHAR(20)  NOT NULL COMMENT 'CI boliviano (ej: 4512789SC)',
    nombres             VARCHAR(100) NOT NULL,
    apellidos           VARCHAR(100) NOT NULL,
    fecha_nacimiento    DATE         NULL,
    genero              CHAR(1)      NULL     COMMENT 'M=Masculino, F=Femenino, O=Otro',
    telefono            VARCHAR(30)  NULL,
    email               VARCHAR(100) NULL,
    tipo_persona        VARCHAR(10)  NOT NULL COMMENT 'PACIENTE o MEDICO',
    CONSTRAINT pk_persona           PRIMARY KEY (id_persona),
    CONSTRAINT uq_documento_id      UNIQUE (documento_identidad),
    CONSTRAINT ck_genero            CHECK  (genero IN ('M','F','O') OR genero IS NULL),
    CONSTRAINT ck_tipo_persona      CHECK  (tipo_persona IN ('PACIENTE','MEDICO'))
) COMMENT='Superclase abstracta Persona del diagrama UML MEDNUR';

-- Tabla: especialidad
-- BCNF: nombre determina descripcion → es superclave (junto con id)
CREATE TABLE especialidad (
    id_especialidad INT          NOT NULL AUTO_INCREMENT,
    nombre          VARCHAR(100) NOT NULL,
    descripcion     TEXT         NULL,
    estado          TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '1=activo, 0=inactivo',
    CONSTRAINT pk_especialidad   PRIMARY KEY (id_especialidad),
    CONSTRAINT uq_espec_nombre   UNIQUE (nombre)
) COMMENT='Especialidades médicas (Cardiología, Pediatría, etc.)';

-- Tabla: medico (hereda de Persona — tabla separada BCNF)
-- Atributos propios de Medico: matricula_profesional, consultorio, especialidad
CREATE TABLE medico (
    id_persona            INT         NOT NULL,
    matricula_profesional VARCHAR(50) NOT NULL,
    consultorio           VARCHAR(50) NULL,
    id_especialidad       INT         NOT NULL,
    activo                TINYINT(1)  NOT NULL DEFAULT 1,
    CONSTRAINT pk_medico       PRIMARY KEY (id_persona),
    CONSTRAINT uq_matricula    UNIQUE (matricula_profesional),
    CONSTRAINT fk_med_persona  FOREIGN KEY (id_persona)      REFERENCES persona(id_persona) ON DELETE CASCADE,
    CONSTRAINT fk_med_espec    FOREIGN KEY (id_especialidad)  REFERENCES especialidad(id_especialidad)
) COMMENT='Médicos de la clínica MEDNUR Equipetrol';

-- Tabla: paciente (hereda de Persona — tabla separada BCNF)
-- Atributos propios de Paciente: numero_historia_clinica, direccion, etc.
CREATE TABLE paciente (
    id_persona              INT          NOT NULL,
    numero_historia_clinica VARCHAR(50)  NOT NULL,
    direccion               VARCHAR(200) NULL,
    contacto_emergencia     VARCHAR(200) NULL,
    seguro_medico           VARCHAR(100) NULL,
    activo                  TINYINT(1)   NOT NULL DEFAULT 1,
    CONSTRAINT pk_paciente      PRIMARY KEY (id_persona),
    CONSTRAINT uq_nro_historia  UNIQUE (numero_historia_clinica),
    CONSTRAINT fk_pac_persona   FOREIGN KEY (id_persona) REFERENCES persona(id_persona) ON DELETE CASCADE
) COMMENT='Pacientes de la clínica MEDNUR Equipetrol';

-- Tabla: horario_atencion
-- BCNF: (id_medico, dia_semana) es superclave para las horas
-- Un médico puede tener varios horarios por día (mañana/tarde)
CREATE TABLE horario_atencion (
    id_horario       INT         NOT NULL AUTO_INCREMENT,
    id_medico        INT         NOT NULL,
    dia_semana       VARCHAR(12) NOT NULL,
    hora_inicio      TIME        NOT NULL,
    hora_fin         TIME        NOT NULL,
    duracion_cita_min INT        NOT NULL DEFAULT 30 COMMENT 'Duración de cada cita en minutos',
    activo           TINYINT(1)  NOT NULL DEFAULT 1,
    CONSTRAINT pk_horario      PRIMARY KEY (id_horario),
    CONSTRAINT fk_hor_medico   FOREIGN KEY (id_medico) REFERENCES medico(id_persona),
    CONSTRAINT ck_dia_semana   CHECK (dia_semana IN ('LUNES','MARTES','MIERCOLES','JUEVES','VIERNES','SABADO')),
    CONSTRAINT ck_hora_valida  CHECK (hora_fin > hora_inicio),
    CONSTRAINT ck_duracion_min CHECK (duracion_cita_min > 0 AND duracion_cita_min <= 120)
) COMMENT='Horarios de atención de médicos (cardinalidad 1 médico → 1..* horarios)';

-- ============================================================
-- CAPA 3: DOMINIO — CITAS Y CONSULTAS
-- ============================================================

-- Tabla: estado_cita (catálogo para enum EstadoCita)
CREATE TABLE estado_cita (
    id_estado INT         NOT NULL AUTO_INCREMENT,
    nombre    VARCHAR(20) NOT NULL,
    CONSTRAINT pk_estado_cita PRIMARY KEY (id_estado),
    CONSTRAINT uq_est_cita    UNIQUE (nombre),
    CONSTRAINT ck_est_cita    CHECK  (nombre IN ('PROGRAMADA','CONFIRMADA','ATENDIDA','CANCELADA','NO_ASISTIO'))
) COMMENT='Catálogo enum EstadoCita del diagrama UML';

INSERT INTO estado_cita (nombre) VALUES
    ('PROGRAMADA'),('CONFIRMADA'),('ATENDIDA'),('CANCELADA'),('NO_ASISTIO');

-- Tabla: cita
-- BCNF: id_cita es la única superclave; no hay dependencias transitivas
-- Cardinalidades del diagrama: Paciente 1→0..* Cita, Medico 1→0..* Cita
CREATE TABLE cita (
    id_cita         INT          NOT NULL AUTO_INCREMENT,
    id_paciente     INT          NOT NULL COMMENT 'FK → paciente',
    id_medico       INT          NOT NULL COMMENT 'FK → medico',
    id_horario      INT          NULL     COMMENT 'FK → horario_atencion (opcional)',
    id_estado       INT          NOT NULL,
    fecha_cita      DATE         NOT NULL,
    hora_cita       TIME         NOT NULL,
    motivo_consulta TEXT         NULL,
    fecha_registro  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    registrado_por  INT          NULL     COMMENT 'FK → usuario (quién agendó)',
    CONSTRAINT pk_cita         PRIMARY KEY (id_cita),
    CONSTRAINT fk_cita_pac     FOREIGN KEY (id_paciente)   REFERENCES paciente(id_persona),
    CONSTRAINT fk_cita_med     FOREIGN KEY (id_medico)     REFERENCES medico(id_persona),
    CONSTRAINT fk_cita_hor     FOREIGN KEY (id_horario)    REFERENCES horario_atencion(id_horario) ON DELETE SET NULL,
    CONSTRAINT fk_cita_estado  FOREIGN KEY (id_estado)     REFERENCES estado_cita(id_estado),
    CONSTRAINT fk_cita_usr     FOREIGN KEY (registrado_por) REFERENCES usuario(id_usuario) ON DELETE SET NULL
) COMMENT='Citas médicas — entidad central del sistema MEDNUR';

-- Tabla: historia_clinica
-- BCNF: id_paciente determina la historia (relación 1:1 con Paciente)
-- Separada de ConsultaMedica para cumplir BCNF
CREATE TABLE historia_clinica (
    id_historia             INT       NOT NULL AUTO_INCREMENT,
    id_paciente             INT       NOT NULL,
    fecha_creacion          DATETIME  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    antecedentes_personales TEXT      NULL,
    antecedentes_familiares TEXT      NULL,
    alergias                TEXT      NULL,
    observaciones_generales TEXT      NULL,
    CONSTRAINT pk_historia         PRIMARY KEY (id_historia),
    CONSTRAINT uq_hist_paciente    UNIQUE (id_paciente) COMMENT 'Un paciente → una historia clínica',
    CONSTRAINT fk_hist_paciente    FOREIGN KEY (id_paciente) REFERENCES paciente(id_persona)
) COMMENT='Historia clínica (BCNF: separada de ConsultaMedica para evitar transitivas)';

-- Tabla: consulta_medica
-- BCNF: id_cita es clave candidata (1:1 con cita)
-- Referencia historia_clinica para acceso a antecedentes del paciente
CREATE TABLE consulta_medica (
    id_consulta          INT      NOT NULL AUTO_INCREMENT,
    id_cita              INT      NOT NULL,
    id_historia_clinica  INT      NOT NULL COMMENT 'FK → historia_clinica',
    fecha_atencion       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    sintomas             TEXT     NOT NULL,
    diagnostico          TEXT     NOT NULL,
    tratamiento_recetado TEXT     NULL,
    observaciones        TEXT     NULL,
    CONSTRAINT pk_consulta          PRIMARY KEY (id_consulta),
    CONSTRAINT uq_consulta_cita     UNIQUE (id_cita) COMMENT 'Una cita genera máximo una consulta',
    CONSTRAINT fk_cons_cita         FOREIGN KEY (id_cita)             REFERENCES cita(id_cita),
    CONSTRAINT fk_cons_historia     FOREIGN KEY (id_historia_clinica) REFERENCES historia_clinica(id_historia)
) COMMENT='Consulta médica generada al atender una cita';

-- ============================================================
-- CAPA 4: CONTABILIDAD Y COBROS
-- ============================================================

-- Tabla: catalogo_costo
-- BCNF: nombre_concepto determina monto_base → es superclave
CREATE TABLE catalogo_costo (
    id_costo        INT            NOT NULL AUTO_INCREMENT,
    nombre_concepto VARCHAR(150)   NOT NULL,
    monto_base      DECIMAL(10,2)  NOT NULL,
    descripcion     TEXT           NULL,
    estado          TINYINT(1)     NOT NULL DEFAULT 1,
    CONSTRAINT pk_catalogo     PRIMARY KEY (id_costo),
    CONSTRAINT uq_cat_concepto UNIQUE (nombre_concepto),
    CONSTRAINT ck_monto_base   CHECK (monto_base >= 0)
) COMMENT='Catálogo de costos y tarifas de servicios médicos (en Bolivianos)';

-- Tabla: estado_cuenta (catálogo para enum EstadoCuenta)
CREATE TABLE estado_cuenta (
    id_estado INT         NOT NULL AUTO_INCREMENT,
    nombre    VARCHAR(20) NOT NULL,
    CONSTRAINT pk_estado_cuenta PRIMARY KEY (id_estado),
    CONSTRAINT uq_est_cuenta    UNIQUE (nombre),
    CONSTRAINT ck_est_cuenta    CHECK  (nombre IN ('PENDIENTE','PAGADO_PARCIAL','PAGADO','ANULADO'))
) COMMENT='Catálogo enum EstadoCuenta del diagrama UML';

INSERT INTO estado_cuenta (nombre) VALUES
    ('PENDIENTE'),('PAGADO_PARCIAL'),('PAGADO'),('ANULADO');

-- Tabla: metodo_pago (catálogo para enum MetodoPago)
CREATE TABLE metodo_pago (
    id_metodo INT         NOT NULL AUTO_INCREMENT,
    nombre    VARCHAR(30) NOT NULL,
    CONSTRAINT pk_metodo_pago PRIMARY KEY (id_metodo),
    CONSTRAINT uq_met_nombre  UNIQUE (nombre),
    CONSTRAINT ck_met_nombre  CHECK  (nombre IN ('EFECTIVO','TARJETA_DEBITO','TARJETA_CREDITO','TRANSFERENCIA','SEGURO_MEDICO'))
) COMMENT='Catálogo enum MetodoPago del diagrama UML';

INSERT INTO metodo_pago (nombre) VALUES
    ('EFECTIVO'),('TARJETA_DEBITO'),('TARJETA_CREDITO'),('TRANSFERENCIA'),('SEGURO_MEDICO');

-- Tabla: cuenta_por_cobrar
-- BCNF: id_cita es clave candidata (relación 1:1 con Cita)
-- Cardinalidad diagrama: Cita 1→1 CuentaPorCobrar, CatalogoCosto 1→0..* CuentaPorCobrar
CREATE TABLE cuenta_por_cobrar (
    id_cuenta       INT           NOT NULL AUTO_INCREMENT,
    id_cita         INT           NOT NULL,
    id_costo        INT           NOT NULL COMMENT 'FK → catalogo_costo (define tarifa)',
    id_paciente     INT           NOT NULL COMMENT 'FK → paciente (asume deuda)',
    monto_total     DECIMAL(10,2) NOT NULL,
    saldo_pendiente DECIMAL(10,2) NOT NULL,
    id_estado_pago  INT           NOT NULL,
    fecha_emision   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_cxc            PRIMARY KEY (id_cuenta),
    CONSTRAINT uq_cxc_cita       UNIQUE (id_cita),
    CONSTRAINT fk_cxc_cita       FOREIGN KEY (id_cita)        REFERENCES cita(id_cita),
    CONSTRAINT fk_cxc_costo      FOREIGN KEY (id_costo)       REFERENCES catalogo_costo(id_costo),
    CONSTRAINT fk_cxc_paciente   FOREIGN KEY (id_paciente)    REFERENCES paciente(id_persona),
    CONSTRAINT fk_cxc_estado     FOREIGN KEY (id_estado_pago) REFERENCES estado_cuenta(id_estado),
    CONSTRAINT ck_monto_total    CHECK (monto_total >= 0),
    CONSTRAINT ck_saldo_pend     CHECK (saldo_pendiente >= 0)
) COMMENT='Cuenta por cobrar generada por cada cita médica';

-- Tabla: pago
-- BCNF: numero_comprobante es clave candidata; id_pago es PK artificial
-- Cardinalidad: CuentaPorCobrar 1→0..* Pago
CREATE TABLE pago (
    id_pago            INT           NOT NULL AUTO_INCREMENT,
    id_cuenta          INT           NOT NULL COMMENT 'FK → cuenta_por_cobrar',
    monto_pagado       DECIMAL(10,2) NOT NULL,
    id_metodo_pago     INT           NOT NULL,
    fecha_pago         DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    numero_comprobante VARCHAR(100)  NULL,
    registrado_por     INT           NULL     COMMENT 'FK → usuario',
    CONSTRAINT pk_pago          PRIMARY KEY (id_pago),
    CONSTRAINT uq_comprobante   UNIQUE (numero_comprobante),
    CONSTRAINT fk_pago_cuenta   FOREIGN KEY (id_cuenta)       REFERENCES cuenta_por_cobrar(id_cuenta),
    CONSTRAINT fk_pago_metodo   FOREIGN KEY (id_metodo_pago)  REFERENCES metodo_pago(id_metodo),
    CONSTRAINT fk_pago_usr      FOREIGN KEY (registrado_por)  REFERENCES usuario(id_usuario) ON DELETE SET NULL,
    CONSTRAINT ck_monto_pagado  CHECK (monto_pagado > 0)
) COMMENT='Pagos realizados sobre cuentas por cobrar';

-- ============================================================
-- FK TARDÍA: usuario → persona (vínculo opcional)
-- ============================================================
ALTER TABLE usuario
    ADD CONSTRAINT fk_usr_persona FOREIGN KEY (id_persona) REFERENCES persona(id_persona) ON DELETE SET NULL;

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================
-- ÍNDICES ESTRATÉGICOS
-- ============================================================
-- Búsquedas frecuentes por documento de identidad
CREATE INDEX idx_persona_doc   ON persona(documento_identidad);
-- Búsquedas de citas por fecha
CREATE INDEX idx_cita_fecha    ON cita(fecha_cita);
-- Búsquedas de citas por paciente y estado
CREATE INDEX idx_cita_pac_est  ON cita(id_paciente, id_estado);
-- Búsquedas de citas por médico y fecha
CREATE INDEX idx_cita_med_fecha ON cita(id_medico, fecha_cita);
-- Cuentas con saldo pendiente
CREATE INDEX idx_cxc_saldo     ON cuenta_por_cobrar(saldo_pendiente, id_estado_pago);
-- Log de auditoría por tabla y fecha
CREATE INDEX idx_log_tabla_fecha ON log_auditoria(tabla_afectada, fecha_hora);
-- Horarios por médico
CREATE INDEX idx_horario_medico ON horario_atencion(id_medico, dia_semana);

-- ============================================================
-- VISTAS UTILITARIAS
-- ============================================================

-- Vista: v_citas_completas (une Cita + Paciente + Médico + Estado)
CREATE OR REPLACE VIEW v_citas_completas AS
SELECT
    c.id_cita,
    c.fecha_cita,
    c.hora_cita,
    ec.nombre                                   AS estado_cita,
    CONCAT(pp.nombres, ' ', pp.apellidos)       AS paciente_nombre,
    pp.documento_identidad                      AS paciente_ci,
    CONCAT(pm.nombres, ' ', pm.apellidos)       AS medico_nombre,
    e.nombre                                    AS especialidad,
    m.consultorio,
    c.motivo_consulta,
    c.fecha_registro
FROM cita c
JOIN paciente pa     ON c.id_paciente = pa.id_persona
JOIN persona pp      ON pa.id_persona = pp.id_persona
JOIN medico m        ON c.id_medico   = m.id_persona
JOIN persona pm      ON m.id_persona  = pm.id_persona
JOIN especialidad e  ON m.id_especialidad = e.id_especialidad
JOIN estado_cita ec  ON c.id_estado   = ec.id_estado;

-- Vista: v_cuentas_resumen (cuentas con datos del paciente y estado)
CREATE OR REPLACE VIEW v_cuentas_resumen AS
SELECT
    cxc.id_cuenta,
    CONCAT(pp.nombres, ' ', pp.apellidos)   AS paciente,
    pp.documento_identidad                   AS ci_paciente,
    cc.nombre_concepto                       AS servicio,
    cxc.monto_total,
    cxc.saldo_pendiente,
    ec.nombre                                AS estado_pago,
    cxc.fecha_emision,
    c.fecha_cita
FROM cuenta_por_cobrar cxc
JOIN cita c              ON cxc.id_cita       = c.id_cita
JOIN paciente pa         ON cxc.id_paciente   = pa.id_persona
JOIN persona pp          ON pa.id_persona     = pp.id_persona
JOIN catalogo_costo cc   ON cxc.id_costo      = cc.id_costo
JOIN estado_cuenta ec    ON cxc.id_estado_pago = ec.id_estado;

-- Vista: v_medicos_completos
CREATE OR REPLACE VIEW v_medicos_completos AS
SELECT
    m.id_persona,
    CONCAT(p.nombres, ' ', p.apellidos)  AS nombre_completo,
    p.documento_identidad,
    p.telefono,
    p.email,
    m.matricula_profesional,
    m.consultorio,
    e.nombre                             AS especialidad,
    m.activo
FROM medico m
JOIN persona p      ON m.id_persona = p.id_persona
JOIN especialidad e ON m.id_especialidad = e.id_especialidad;

-- Vista: v_pacientes_completos
CREATE OR REPLACE VIEW v_pacientes_completos AS
SELECT
    pa.id_persona,
    CONCAT(p.nombres, ' ', p.apellidos)  AS nombre_completo,
    p.documento_identidad,
    p.fecha_nacimiento,
    p.genero,
    p.telefono,
    p.email,
    pa.numero_historia_clinica,
    pa.direccion,
    pa.contacto_emergencia,
    pa.seguro_medico,
    TIMESTAMPDIFF(YEAR, p.fecha_nacimiento, CURDATE()) AS edad,
    pa.activo
FROM paciente pa
JOIN persona p ON pa.id_persona = p.id_persona;

-- Vista: v_dashboard_citas_mes (estadística mensual)
CREATE OR REPLACE VIEW v_dashboard_citas_mes AS
SELECT
    YEAR(fecha_cita)   AS anio,
    MONTH(fecha_cita)  AS mes,
    MONTHNAME(fecha_cita) AS nombre_mes,
    COUNT(*)           AS total_citas,
    SUM(CASE WHEN id_estado = (SELECT id_estado FROM estado_cita WHERE nombre='ATENDIDA') THEN 1 ELSE 0 END) AS atendidas,
    SUM(CASE WHEN id_estado = (SELECT id_estado FROM estado_cita WHERE nombre='CANCELADA') THEN 1 ELSE 0 END) AS canceladas
FROM cita
GROUP BY YEAR(fecha_cita), MONTH(fecha_cita), MONTHNAME(fecha_cita)
ORDER BY anio, mes;

SELECT 'Schema BCNF de MEDNUR creado exitosamente.' AS resultado;
SELECT TABLE_NAME, TABLE_COMMENT
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = 'db_mednur_equipetrol'
ORDER BY TABLE_NAME;
