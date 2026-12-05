-- ============================================================
-- ARCHIVO: 04_seguridad_auditoria_backup.sql
-- PROYECTO: Sistema de Gestión de Citas Médicas — MEDNUR
-- OBJETIVO: Usuarios MySQL, roles, triggers de auditoría, backup
-- ============================================================

USE db_mednur_equipetrol;
SET NAMES utf8mb4;

-- ============================================================
-- 1. USUARIOS MySQL CON PRIVILEGIOS ACOTADOS
-- ============================================================

-- Eliminar usuarios si existen (para re-ejecución)
DROP USER IF EXISTS 'mednur_admin'@'localhost';
DROP USER IF EXISTS 'mednur_app'@'localhost';
DROP USER IF EXISTS 'mednur_readonly'@'localhost';

-- Usuario Administrador de BD (solo para mantenimiento)
CREATE USER 'mednur_admin'@'localhost'
    IDENTIFIED BY 'MednurAdm2024$SCZ'
    PASSWORD EXPIRE INTERVAL 90 DAY;

GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, DROP, INDEX, ALTER,
      CREATE VIEW, SHOW VIEW, TRIGGER, REFERENCES
    ON db_mednur_equipetrol.*
    TO 'mednur_admin'@'localhost';

-- Usuario Aplicación (JDBC — lectura/escritura sin DDL)
CREATE USER 'mednur_app'@'localhost'
    IDENTIFIED BY 'MednurApp2024#SCZ'
    PASSWORD EXPIRE NEVER;

GRANT SELECT, INSERT, UPDATE, DELETE
    ON db_mednur_equipetrol.*
    TO 'mednur_app'@'localhost';

-- Usuario Solo Lectura (para reportes / auditoría externa)
CREATE USER 'mednur_readonly'@'localhost'
    IDENTIFIED BY 'MednurRO2024@SCZ'
    PASSWORD EXPIRE INTERVAL 180 DAY;

GRANT SELECT ON db_mednur_equipetrol.* TO 'mednur_readonly'@'localhost';

FLUSH PRIVILEGES;

SELECT 'Usuarios MySQL creados con privilegios acotados.' AS resultado;

-- ============================================================
-- 2. TRIGGERS DE AUDITORÍA EN LogAuditoria
-- ============================================================

-- Trigger: Auditar INSERT en tabla CITA
DROP TRIGGER IF EXISTS trg_cita_after_insert;
DELIMITER $$
CREATE TRIGGER trg_cita_after_insert
AFTER INSERT ON cita
FOR EACH ROW
BEGIN
    INSERT INTO log_auditoria (usuario_responsable, tabla_afectada, operacion, registro_id, datos_anteriores, datos_nuevos, fecha_hora)
    VALUES (
        CURRENT_USER(),
        'cita',
        'INSERT',
        NEW.id_cita,
        NULL,
        CONCAT(
            'id_cita=', NEW.id_cita,
            ', id_paciente=', NEW.id_paciente,
            ', id_medico=', NEW.id_medico,
            ', fecha_cita=', NEW.fecha_cita,
            ', hora_cita=', NEW.hora_cita,
            ', id_estado=', NEW.id_estado
        ),
        NOW()
    );
END$$
DELIMITER ;

-- Trigger: Auditar UPDATE en tabla CITA
DROP TRIGGER IF EXISTS trg_cita_after_update;
DELIMITER $$
CREATE TRIGGER trg_cita_after_update
AFTER UPDATE ON cita
FOR EACH ROW
BEGIN
    INSERT INTO log_auditoria (usuario_responsable, tabla_afectada, operacion, registro_id, datos_anteriores, datos_nuevos, fecha_hora)
    VALUES (
        CURRENT_USER(),
        'cita',
        'UPDATE',
        NEW.id_cita,
        CONCAT(
            'id_estado=', OLD.id_estado,
            ', motivo=', IFNULL(OLD.motivo_consulta, 'NULL')
        ),
        CONCAT(
            'id_estado=', NEW.id_estado,
            ', motivo=', IFNULL(NEW.motivo_consulta, 'NULL')
        ),
        NOW()
    );
END$$
DELIMITER ;

-- Trigger: Auditar DELETE en tabla CITA
DROP TRIGGER IF EXISTS trg_cita_after_delete;
DELIMITER $$
CREATE TRIGGER trg_cita_after_delete
AFTER DELETE ON cita
FOR EACH ROW
BEGIN
    INSERT INTO log_auditoria (usuario_responsable, tabla_afectada, operacion, registro_id, datos_anteriores, datos_nuevos, fecha_hora)
    VALUES (
        CURRENT_USER(),
        'cita',
        'DELETE',
        OLD.id_cita,
        CONCAT(
            'id_paciente=', OLD.id_paciente,
            ', id_medico=', OLD.id_medico,
            ', fecha_cita=', OLD.fecha_cita,
            ', id_estado=', OLD.id_estado
        ),
        NULL,
        NOW()
    );
END$$
DELIMITER ;

-- Trigger: Auditar INSERT en tabla PAGO
DROP TRIGGER IF EXISTS trg_pago_after_insert;
DELIMITER $$
CREATE TRIGGER trg_pago_after_insert
AFTER INSERT ON pago
FOR EACH ROW
BEGIN
    -- Actualizar saldo pendiente en cuenta_por_cobrar
    UPDATE cuenta_por_cobrar
    SET saldo_pendiente = saldo_pendiente - NEW.monto_pagado
    WHERE id_cuenta = NEW.id_cuenta;

    -- Actualizar estado de cuenta según saldo
    UPDATE cuenta_por_cobrar
    SET id_estado_pago = CASE
        WHEN saldo_pendiente <= 0 THEN (SELECT id_estado FROM estado_cuenta WHERE nombre = 'PAGADO')
        WHEN saldo_pendiente < monto_total THEN (SELECT id_estado FROM estado_cuenta WHERE nombre = 'PAGADO_PARCIAL')
        ELSE (SELECT id_estado FROM estado_cuenta WHERE nombre = 'PENDIENTE')
    END
    WHERE id_cuenta = NEW.id_cuenta;

    -- Auditoría del pago
    INSERT INTO log_auditoria (usuario_responsable, tabla_afectada, operacion, registro_id, datos_anteriores, datos_nuevos, fecha_hora)
    VALUES (
        CURRENT_USER(),
        'pago',
        'INSERT',
        NEW.id_pago,
        NULL,
        CONCAT(
            'id_cuenta=', NEW.id_cuenta,
            ', monto=', NEW.monto_pagado,
            ', metodo=', NEW.id_metodo_pago,
            ', comprobante=', IFNULL(NEW.numero_comprobante, 'NULL')
        ),
        NOW()
    );
END$$
DELIMITER ;

-- Trigger: Auditar INSERT en tabla PACIENTE
DROP TRIGGER IF EXISTS trg_paciente_after_insert;
DELIMITER $$
CREATE TRIGGER trg_paciente_after_insert
AFTER INSERT ON paciente
FOR EACH ROW
BEGIN
    -- Crear automáticamente la historia clínica al registrar un paciente
    INSERT INTO historia_clinica (id_paciente, fecha_creacion)
    VALUES (NEW.id_persona, NOW())
    ON DUPLICATE KEY UPDATE id_paciente = NEW.id_persona;

    INSERT INTO log_auditoria (usuario_responsable, tabla_afectada, operacion, registro_id, datos_anteriores, datos_nuevos, fecha_hora)
    VALUES (
        CURRENT_USER(),
        'paciente',
        'INSERT',
        NEW.id_persona,
        NULL,
        CONCAT('nro_historia=', NEW.numero_historia_clinica, ', seguro=', IFNULL(NEW.seguro_medico, 'NULL')),
        NOW()
    );
END$$
DELIMITER ;

SELECT 'Triggers de auditoría creados exitosamente.' AS resultado;
SHOW TRIGGERS FROM db_mednur_equipetrol;

-- ============================================================
-- 3. PROCEDIMIENTOS ALMACENADOS
-- ============================================================

-- Procedimiento: Agendar cita con validación de solapamiento
DROP PROCEDURE IF EXISTS sp_agendar_cita;
DELIMITER $$
CREATE PROCEDURE sp_agendar_cita(
    IN p_id_paciente    INT,
    IN p_id_medico      INT,
    IN p_id_horario     INT,
    IN p_fecha_cita     DATE,
    IN p_hora_cita      TIME,
    IN p_motivo         TEXT,
    IN p_registrado_por INT,
    OUT p_id_cita       INT,
    OUT p_mensaje       VARCHAR(200)
)
BEGIN
    DECLARE v_solapamiento INT DEFAULT 0;
    DECLARE v_id_estado_prog INT;
    DECLARE v_id_costo INT;

    -- Verificar solapamiento de horario del médico
    SELECT COUNT(*) INTO v_solapamiento
    FROM cita c
    JOIN estado_cita ec ON c.id_estado = ec.id_estado
    WHERE c.id_medico = p_id_medico
      AND c.fecha_cita = p_fecha_cita
      AND c.hora_cita = p_hora_cita
      AND ec.nombre NOT IN ('CANCELADA', 'NO_ASISTIO');

    IF v_solapamiento > 0 THEN
        SET p_id_cita = -1;
        SET p_mensaje = 'ERROR: El médico ya tiene una cita agendada en ese horario.';
    ELSE
        -- Obtener estado PROGRAMADA
        SELECT id_estado INTO v_id_estado_prog FROM estado_cita WHERE nombre = 'PROGRAMADA';

        -- Insertar la cita
        INSERT INTO cita (id_paciente, id_medico, id_horario, id_estado, fecha_cita, hora_cita, motivo_consulta, registrado_por)
        VALUES (p_id_paciente, p_id_medico, p_id_horario, v_id_estado_prog, p_fecha_cita, p_hora_cita, p_motivo, p_registrado_por);

        SET p_id_cita = LAST_INSERT_ID();

        -- Crear cuenta por cobrar automáticamente
        SELECT id_costo INTO v_id_costo
        FROM catalogo_costo cc
        JOIN medico m ON m.id_especialidad IN (SELECT id_especialidad FROM especialidad)
        WHERE m.id_persona = p_id_medico
          AND cc.estado = 1
        LIMIT 1;

        IF v_id_costo IS NOT NULL THEN
            INSERT INTO cuenta_por_cobrar (id_cita, id_costo, id_paciente, monto_total, saldo_pendiente, id_estado_pago)
            SELECT p_id_cita, cc.id_costo, p_id_paciente, cc.monto_base, cc.monto_base,
                   (SELECT id_estado FROM estado_cuenta WHERE nombre = 'PENDIENTE')
            FROM catalogo_costo cc
            JOIN medico m ON m.id_persona = p_id_medico
            JOIN especialidad e ON m.id_especialidad = e.id_especialidad
            WHERE cc.estado = 1
            ORDER BY CASE WHEN cc.nombre_concepto LIKE CONCAT('%', LEFT(e.nombre, 6), '%') THEN 0 ELSE 1 END, cc.id_costo
            LIMIT 1;
        END IF;

        SET p_mensaje = CONCAT('OK: Cita agendada con ID=', p_id_cita);
    END IF;
END$$
DELIMITER ;

-- Procedimiento: Cancelar cita
DROP PROCEDURE IF EXISTS sp_cancelar_cita;
DELIMITER $$
CREATE PROCEDURE sp_cancelar_cita(
    IN p_id_cita    INT,
    IN p_motivo     TEXT,
    OUT p_mensaje   VARCHAR(200)
)
BEGIN
    DECLARE v_estado_actual VARCHAR(20);
    DECLARE v_id_cancelada INT;

    SELECT ec.nombre INTO v_estado_actual
    FROM cita c JOIN estado_cita ec ON c.id_estado = ec.id_estado
    WHERE c.id_cita = p_id_cita;

    IF v_estado_actual = 'ATENDIDA' THEN
        SET p_mensaje = 'ERROR: No se puede cancelar una cita ya atendida.';
    ELSEIF v_estado_actual IN ('CANCELADA', 'NO_ASISTIO') THEN
        SET p_mensaje = 'ERROR: La cita ya está cancelada o marcada como no asistió.';
    ELSE
        SELECT id_estado INTO v_id_cancelada FROM estado_cita WHERE nombre = 'CANCELADA';
        UPDATE cita SET id_estado = v_id_cancelada WHERE id_cita = p_id_cita;
        -- Anular cuenta por cobrar
        UPDATE cuenta_por_cobrar
        SET id_estado_pago = (SELECT id_estado FROM estado_cuenta WHERE nombre = 'ANULADO'),
            saldo_pendiente = 0
        WHERE id_cita = p_id_cita;
        SET p_mensaje = CONCAT('OK: Cita ID=', p_id_cita, ' cancelada. ', IFNULL(p_motivo,''));
    END IF;
END$$
DELIMITER ;

SELECT 'Procedimientos almacenados creados exitosamente.' AS resultado;

-- ============================================================
-- 4. CONSULTAS DE MONITOREO
-- ============================================================

-- Ver auditoría reciente
SELECT '-- Últimos 20 registros del log de auditoría:' AS info;
SELECT
    la.id_log,
    la.fecha_hora,
    la.usuario_responsable,
    la.tabla_afectada,
    la.operacion,
    la.registro_id,
    LEFT(la.datos_nuevos, 100) AS datos_nuevos_breve
FROM log_auditoria la
ORDER BY la.fecha_hora DESC
LIMIT 20;

-- Usuarios activos
SELECT '-- Usuarios activos del sistema:' AS info;
SELECT
    u.username,
    ru.nombre AS rol,
    u.activo,
    u.ultimo_acceso,
    u.created_at
FROM usuario u
JOIN rol_usuario ru ON u.id_rol = ru.id_rol
ORDER BY ru.nombre, u.username;

-- Verificar triggers activos
SELECT '-- Triggers de auditoría activos:' AS info;
SELECT TRIGGER_NAME, EVENT_MANIPULATION, EVENT_OBJECT_TABLE, ACTION_TIMING
FROM information_schema.TRIGGERS
WHERE TRIGGER_SCHEMA = 'db_mednur_equipetrol';

SELECT 'Seguridad, auditoría y configuración completados exitosamente.' AS resultado;
