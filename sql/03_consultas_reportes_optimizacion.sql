-- ============================================================
-- ARCHIVO: 03_consultas_reportes_optimizacion.sql
-- PROYECTO: Sistema de Gestión de Citas Médicas — MEDNUR
-- OBJETIVO: 10 Consultas operativas + 7 Reportes + Optimización
-- ============================================================

USE db_mednur_equipetrol;
SET NAMES utf8mb4;

SELECT '=== 10 CONSULTAS OPERATIVAS OBLIGATORIAS ===' AS seccion;

-- ============================================================
-- CONSULTA 1: Consulta general de todos los registros de citas
-- ============================================================
SELECT '-- CONSULTA 1: Listado general de citas' AS descripcion;
SELECT
    c.id_cita,
    c.fecha_cita,
    c.hora_cita,
    ec.nombre                                    AS estado,
    CONCAT(pp.nombres, ' ', pp.apellidos)        AS paciente,
    CONCAT(pm.nombres, ' ', pm.apellidos)        AS medico,
    e.nombre                                     AS especialidad,
    c.motivo_consulta
FROM cita c
JOIN paciente pa     ON c.id_paciente = pa.id_persona
JOIN persona pp      ON pa.id_persona = pp.id_persona
JOIN medico m        ON c.id_medico   = m.id_persona
JOIN persona pm      ON m.id_persona  = pm.id_persona
JOIN especialidad e  ON m.id_especialidad = e.id_especialidad
JOIN estado_cita ec  ON c.id_estado   = ec.id_estado
ORDER BY c.fecha_cita DESC, c.hora_cita;

-- ============================================================
-- CONSULTA 2: Consulta individual por clave primaria (id_cita)
-- ============================================================
SELECT '-- CONSULTA 2: Detalle de cita por ID' AS descripcion;
SELECT
    c.id_cita,
    c.fecha_cita,
    c.hora_cita,
    ec.nombre                                    AS estado_cita,
    CONCAT(pp.nombres, ' ', pp.apellidos)        AS paciente_nombre,
    pp.documento_identidad                       AS ci_paciente,
    pp.telefono                                  AS telefono_paciente,
    pa.numero_historia_clinica,
    CONCAT(pm.nombres, ' ', pm.apellidos)        AS medico_nombre,
    m.matricula_profesional,
    e.nombre                                     AS especialidad,
    m.consultorio,
    c.motivo_consulta,
    cm.diagnostico,
    cm.tratamiento_recetado,
    cxc.monto_total,
    cxc.saldo_pendiente,
    ec2.nombre                                   AS estado_cuenta
FROM cita c
JOIN paciente pa          ON c.id_paciente      = pa.id_persona
JOIN persona pp           ON pa.id_persona      = pp.id_persona
JOIN medico m             ON c.id_medico        = m.id_persona
JOIN persona pm           ON m.id_persona       = pm.id_persona
JOIN especialidad e       ON m.id_especialidad  = e.id_especialidad
JOIN estado_cita ec       ON c.id_estado        = ec.id_estado
LEFT JOIN consulta_medica cm ON c.id_cita       = cm.id_cita
LEFT JOIN cuenta_por_cobrar cxc ON c.id_cita    = cxc.id_cita
LEFT JOIN estado_cuenta ec2 ON cxc.id_estado_pago = ec2.id_estado
WHERE c.id_cita = 1;

-- ============================================================
-- CONSULTA 3: Consulta por múltiples criterios (filtros dinámicos)
-- ============================================================
SELECT '-- CONSULTA 3: Citas por múltiples criterios (especialidad + estado + rango de fechas)' AS descripcion;
SELECT
    c.id_cita,
    c.fecha_cita,
    c.hora_cita,
    ec.nombre                                    AS estado,
    CONCAT(pp.nombres, ' ', pp.apellidos)        AS paciente,
    CONCAT(pm.nombres, ' ', pm.apellidos)        AS medico,
    e.nombre                                     AS especialidad
FROM cita c
JOIN paciente pa     ON c.id_paciente      = pa.id_persona
JOIN persona pp      ON pa.id_persona      = pp.id_persona
JOIN medico m        ON c.id_medico        = m.id_persona
JOIN persona pm      ON m.id_persona       = pm.id_persona
JOIN especialidad e  ON m.id_especialidad  = e.id_especialidad
JOIN estado_cita ec  ON c.id_estado        = ec.id_estado
WHERE e.nombre = 'Cardiología'
  AND ec.nombre IN ('PROGRAMADA','CONFIRMADA','ATENDIDA')
  AND c.fecha_cita BETWEEN '2026-10-01' AND '2026-12-31'
ORDER BY c.fecha_cita, c.hora_cita;

-- ============================================================
-- CONSULTA 4: Registros ACTIVOS (citas pendientes/confirmadas)
-- ============================================================
SELECT '-- CONSULTA 4: Citas activas (PROGRAMADA o CONFIRMADA)' AS descripcion;
SELECT
    c.id_cita,
    c.fecha_cita,
    c.hora_cita,
    ec.nombre                                    AS estado,
    CONCAT(pp.nombres, ' ', pp.apellidos)        AS paciente,
    pp.telefono                                  AS tel_paciente,
    CONCAT(pm.nombres, ' ', pm.apellidos)        AS medico,
    e.nombre                                     AS especialidad,
    m.consultorio
FROM cita c
JOIN paciente pa     ON c.id_paciente      = pa.id_persona
JOIN persona pp      ON pa.id_persona      = pp.id_persona
JOIN medico m        ON c.id_medico        = m.id_persona
JOIN persona pm      ON m.id_persona       = pm.id_persona
JOIN especialidad e  ON m.id_especialidad  = e.id_especialidad
JOIN estado_cita ec  ON c.id_estado        = ec.id_estado
WHERE ec.nombre IN ('PROGRAMADA', 'CONFIRMADA')
ORDER BY c.fecha_cita, c.hora_cita;

-- ============================================================
-- CONSULTA 5: Registros INACTIVOS (canceladas / no_asistio)
-- ============================================================
SELECT '-- CONSULTA 5: Citas inactivas (CANCELADA o NO_ASISTIO)' AS descripcion;
SELECT
    c.id_cita,
    c.fecha_cita,
    c.hora_cita,
    ec.nombre                                    AS estado,
    CONCAT(pp.nombres, ' ', pp.apellidos)        AS paciente,
    CONCAT(pm.nombres, ' ', pm.apellidos)        AS medico,
    c.motivo_consulta
FROM cita c
JOIN paciente pa     ON c.id_paciente = pa.id_persona
JOIN persona pp      ON pa.id_persona = pp.id_persona
JOIN medico m        ON c.id_medico   = m.id_persona
JOIN persona pm      ON m.id_persona  = pm.id_persona
JOIN estado_cita ec  ON c.id_estado   = ec.id_estado
WHERE ec.nombre IN ('CANCELADA', 'NO_ASISTIO')
ORDER BY c.fecha_cita DESC;

-- ============================================================
-- CONSULTA 6: Consulta con al menos 3 tablas relacionadas
-- (Cita + ConsultaMedica + HistoriaClinica + Paciente + Medico)
-- ============================================================
SELECT '-- CONSULTA 6: Consultas médicas completas (5 tablas)' AS descripcion;
SELECT
    cm.id_consulta,
    cm.fecha_atencion,
    CONCAT(pp.nombres, ' ', pp.apellidos)        AS paciente,
    pp.documento_identidad                       AS ci,
    pa.numero_historia_clinica,
    hc.antecedentes_personales,
    CONCAT(pm.nombres, ' ', pm.apellidos)        AS medico,
    e.nombre                                     AS especialidad,
    cm.sintomas,
    cm.diagnostico,
    cm.tratamiento_recetado
FROM consulta_medica cm
JOIN cita c              ON cm.id_cita              = c.id_cita
JOIN paciente pa         ON c.id_paciente            = pa.id_persona
JOIN persona pp          ON pa.id_persona            = pp.id_persona
JOIN historia_clinica hc ON cm.id_historia_clinica   = hc.id_historia
JOIN medico m            ON c.id_medico              = m.id_persona
JOIN persona pm          ON m.id_persona             = pm.id_persona
JOIN especialidad e      ON m.id_especialidad        = e.id_especialidad
ORDER BY cm.fecha_atencion DESC;

-- ============================================================
-- CONSULTA 7: Funciones agregadas (COUNT, SUM, AVG, MIN, MAX)
-- ============================================================
SELECT '-- CONSULTA 7: Estadísticas agregadas del sistema' AS descripcion;
SELECT
    e.nombre                                      AS especialidad,
    COUNT(c.id_cita)                              AS total_citas,
    COUNT(cm.id_consulta)                         AS consultas_realizadas,
    SUM(cxc.monto_total)                          AS ingresos_brutos_Bs,
    SUM(cxc.saldo_pendiente)                      AS saldo_pendiente_Bs,
    AVG(cxc.monto_total)                          AS promedio_cita_Bs,
    MIN(cxc.monto_total)                          AS tarifa_minima_Bs,
    MAX(cxc.monto_total)                          AS tarifa_maxima_Bs,
    ROUND(AVG(TIMESTAMPDIFF(YEAR, pp.fecha_nacimiento, CURDATE())), 1) AS edad_promedio_pacientes
FROM especialidad e
JOIN medico m             ON e.id_especialidad    = m.id_especialidad
JOIN cita c               ON m.id_persona         = c.id_medico
JOIN persona pp           ON c.id_paciente        = pp.id_persona
LEFT JOIN consulta_medica cm ON c.id_cita         = cm.id_cita
LEFT JOIN cuenta_por_cobrar cxc ON c.id_cita      = cxc.id_cita
GROUP BY e.id_especialidad, e.nombre
ORDER BY total_citas DESC;

-- ============================================================
-- CONSULTA 8: Funciones de fecha
-- ============================================================
SELECT '-- CONSULTA 8: Análisis temporal de citas y pagos' AS descripcion;
SELECT
    c.id_cita,
    c.fecha_cita,
    c.hora_cita,
    DAYNAME(c.fecha_cita)                        AS dia_semana,
    MONTHNAME(c.fecha_cita)                      AS mes_nombre,
    YEAR(c.fecha_cita)                           AS anio,
    WEEK(c.fecha_cita)                           AS semana_anio,
    DATEDIFF(c.fecha_cita, CURDATE())            AS dias_para_cita,
    TIMESTAMPDIFF(YEAR, pp.fecha_nacimiento, CURDATE()) AS edad_paciente,
    CONCAT(pp.nombres, ' ', pp.apellidos)        AS paciente,
    ec.nombre                                    AS estado
FROM cita c
JOIN paciente pa     ON c.id_paciente = pa.id_persona
JOIN persona pp      ON pa.id_persona = pp.id_persona
JOIN estado_cita ec  ON c.id_estado   = ec.id_estado
ORDER BY c.fecha_cita;

-- ============================================================
-- CONSULTA 9: Subconsultas
-- ============================================================
SELECT '-- CONSULTA 9: Pacientes con más citas que el promedio general' AS descripcion;
SELECT
    CONCAT(pp.nombres, ' ', pp.apellidos)        AS paciente,
    pp.documento_identidad,
    pa.numero_historia_clinica,
    COUNT(c.id_cita)                             AS total_citas,
    (SELECT AVG(cnt) FROM
        (SELECT COUNT(*) AS cnt FROM cita GROUP BY id_paciente) AS sub
    )                                            AS promedio_sistema,
    SUM(cxc.saldo_pendiente)                     AS deuda_total_Bs
FROM cita c
JOIN paciente pa   ON c.id_paciente = pa.id_persona
JOIN persona pp    ON pa.id_persona = pp.id_persona
LEFT JOIN cuenta_por_cobrar cxc ON c.id_cita = cxc.id_cita
WHERE c.id_paciente IN (
    SELECT id_paciente
    FROM cita
    GROUP BY id_paciente
    HAVING COUNT(*) > (
        SELECT AVG(conteo) FROM (
            SELECT COUNT(*) AS conteo FROM cita GROUP BY id_paciente
        ) AS sub
    )
)
GROUP BY pp.id_persona, pp.nombres, pp.apellidos, pp.documento_identidad, pa.numero_historia_clinica
ORDER BY total_citas DESC;

-- ============================================================
-- CONSULTA 10: Ordenamientos y filtros avanzados
-- ============================================================
SELECT '-- CONSULTA 10: Top médicos por ingresos y citas — filtros avanzados' AS descripcion;
SELECT
    CONCAT(pm.nombres, ' ', pm.apellidos)        AS medico,
    e.nombre                                     AS especialidad,
    m.consultorio,
    COUNT(DISTINCT c.id_cita)                    AS total_citas,
    COUNT(DISTINCT CASE WHEN ec.nombre='ATENDIDA' THEN c.id_cita END) AS citas_atendidas,
    COUNT(DISTINCT CASE WHEN ec.nombre='CANCELADA' THEN c.id_cita END) AS citas_canceladas,
    COALESCE(SUM(CASE WHEN ec.nombre='ATENDIDA' THEN cxc.monto_total END), 0) AS ingresos_Bs,
    ROUND(COALESCE(SUM(CASE WHEN ec.nombre='ATENDIDA' THEN cxc.monto_total END), 0) /
          NULLIF(COUNT(DISTINCT CASE WHEN ec.nombre='ATENDIDA' THEN c.id_cita END), 0), 2) AS promedio_por_consulta_Bs
FROM medico m
JOIN persona pm      ON m.id_persona        = pm.id_persona
JOIN especialidad e  ON m.id_especialidad   = e.id_especialidad
LEFT JOIN cita c     ON m.id_persona        = c.id_medico
LEFT JOIN estado_cita ec ON c.id_estado     = ec.id_estado
LEFT JOIN cuenta_por_cobrar cxc ON c.id_cita = cxc.id_cita
WHERE m.activo = 1
GROUP BY m.id_persona, pm.nombres, pm.apellidos, e.nombre, m.consultorio
HAVING total_citas > 0
ORDER BY ingresos_Bs DESC, total_citas DESC;

SELECT '=== 7 REPORTES OBLIGATORIOS ===' AS seccion;

-- ============================================================
-- REPORTE 1: Reporte general del sistema
-- ============================================================
SELECT '-- REPORTE 1: Resumen general del sistema MEDNUR' AS descripcion;
SELECT 'INDICADORES GENERALES' AS categoria, '' AS valor
UNION ALL SELECT '---', '---'
UNION ALL SELECT 'Total Médicos Activos',         CAST((SELECT COUNT(*) FROM medico WHERE activo=1) AS CHAR)
UNION ALL SELECT 'Total Pacientes Registrados',   CAST((SELECT COUNT(*) FROM paciente WHERE activo=1) AS CHAR)
UNION ALL SELECT 'Total Especialidades',          CAST((SELECT COUNT(*) FROM especialidad WHERE estado=1) AS CHAR)
UNION ALL SELECT 'Total Citas (todos los estados)',CAST((SELECT COUNT(*) FROM cita) AS CHAR)
UNION ALL SELECT 'Citas Programadas',             CAST((SELECT COUNT(*) FROM cita c JOIN estado_cita ec ON c.id_estado=ec.id_estado WHERE ec.nombre='PROGRAMADA') AS CHAR)
UNION ALL SELECT 'Citas Confirmadas',             CAST((SELECT COUNT(*) FROM cita c JOIN estado_cita ec ON c.id_estado=ec.id_estado WHERE ec.nombre='CONFIRMADA') AS CHAR)
UNION ALL SELECT 'Citas Atendidas',               CAST((SELECT COUNT(*) FROM cita c JOIN estado_cita ec ON c.id_estado=ec.id_estado WHERE ec.nombre='ATENDIDA') AS CHAR)
UNION ALL SELECT 'Citas Canceladas',              CAST((SELECT COUNT(*) FROM cita c JOIN estado_cita ec ON c.id_estado=ec.id_estado WHERE ec.nombre='CANCELADA') AS CHAR)
UNION ALL SELECT 'No Asistieron',                 CAST((SELECT COUNT(*) FROM cita c JOIN estado_cita ec ON c.id_estado=ec.id_estado WHERE ec.nombre='NO_ASISTIO') AS CHAR)
UNION ALL SELECT 'Total Consultas Médicas',       CAST((SELECT COUNT(*) FROM consulta_medica) AS CHAR)
UNION ALL SELECT 'Ingresos Totales (Bs)',         CAST((SELECT COALESCE(SUM(monto_total),0) FROM cuenta_por_cobrar) AS CHAR)
UNION ALL SELECT 'Cobrado (Bs)',                  CAST((SELECT COALESCE(SUM(monto_pagado),0) FROM pago) AS CHAR)
UNION ALL SELECT 'Saldo Pendiente Total (Bs)',    CAST((SELECT COALESCE(SUM(saldo_pendiente),0) FROM cuenta_por_cobrar WHERE id_estado_pago != (SELECT id_estado FROM estado_cuenta WHERE nombre='ANULADO')) AS CHAR);

-- ============================================================
-- REPORTE 2: Reporte filtrado por fechas
-- ============================================================
SELECT '-- REPORTE 2: Citas y cobros del mes de Octubre 2026' AS descripcion;
SELECT
    c.id_cita,
    c.fecha_cita,
    c.hora_cita,
    ec.nombre                                    AS estado_cita,
    CONCAT(pp.nombres, ' ', pp.apellidos)        AS paciente,
    CONCAT(pm.nombres, ' ', pm.apellidos)        AS medico,
    e.nombre                                     AS especialidad,
    cxc.monto_total                              AS monto_Bs,
    cxc.saldo_pendiente                          AS saldo_Bs,
    ec2.nombre                                   AS estado_cuenta
FROM cita c
JOIN paciente pa          ON c.id_paciente    = pa.id_persona
JOIN persona pp           ON pa.id_persona    = pp.id_persona
JOIN medico m             ON c.id_medico      = m.id_persona
JOIN persona pm           ON m.id_persona     = pm.id_persona
JOIN especialidad e       ON m.id_especialidad = e.id_especialidad
JOIN estado_cita ec       ON c.id_estado      = ec.id_estado
LEFT JOIN cuenta_por_cobrar cxc ON c.id_cita  = cxc.id_cita
LEFT JOIN estado_cuenta ec2 ON cxc.id_estado_pago = ec2.id_estado
WHERE c.fecha_cita BETWEEN '2026-10-01' AND '2026-10-31'
ORDER BY c.fecha_cita, c.hora_cita;

-- ============================================================
-- REPORTE 3: Reporte resumido con GROUP BY / HAVING
-- ============================================================
SELECT '-- REPORTE 3: Citas y facturación por especialidad (con HAVING)' AS descripcion;
SELECT
    e.nombre                                     AS especialidad,
    COUNT(c.id_cita)                             AS total_citas,
    SUM(CASE WHEN ec.nombre='ATENDIDA' THEN 1 ELSE 0 END) AS atendidas,
    SUM(CASE WHEN ec.nombre='CANCELADA' THEN 1 ELSE 0 END) AS canceladas,
    COALESCE(SUM(cxc.monto_total), 0)            AS facturado_Bs,
    COALESCE(SUM(p.monto_pagado), 0)             AS cobrado_Bs,
    COALESCE(SUM(cxc.saldo_pendiente), 0)        AS pendiente_Bs,
    ROUND(COALESCE(AVG(cxc.monto_total), 0), 2)  AS promedio_Bs
FROM especialidad e
JOIN medico m             ON e.id_especialidad  = m.id_especialidad
JOIN cita c               ON m.id_persona       = c.id_medico
JOIN estado_cita ec       ON c.id_estado        = ec.id_estado
LEFT JOIN cuenta_por_cobrar cxc ON c.id_cita    = cxc.id_cita
LEFT JOIN pago p          ON cxc.id_cuenta      = p.id_cuenta
GROUP BY e.id_especialidad, e.nombre
HAVING total_citas >= 1
ORDER BY facturado_Bs DESC;

-- ============================================================
-- REPORTE 4: Reporte detallado por entidad principal (Paciente)
-- ============================================================
SELECT '-- REPORTE 4: Historial detallado por paciente' AS descripcion;
SELECT
    pa.numero_historia_clinica                   AS nro_historia,
    CONCAT(pp.nombres, ' ', pp.apellidos)        AS paciente,
    pp.documento_identidad                       AS CI,
    pp.genero,
    TIMESTAMPDIFF(YEAR, pp.fecha_nacimiento, CURDATE()) AS edad,
    pp.telefono,
    pa.seguro_medico,
    COUNT(c.id_cita)                             AS total_citas,
    SUM(CASE WHEN ec.nombre='ATENDIDA' THEN 1 ELSE 0 END) AS consultas_realizadas,
    COALESCE(SUM(cxc.monto_total), 0)            AS total_facturado_Bs,
    COALESCE(SUM(cxc.saldo_pendiente), 0)        AS deuda_total_Bs,
    MAX(c.fecha_cita)                            AS ultima_cita
FROM paciente pa
JOIN persona pp       ON pa.id_persona = pp.id_persona
LEFT JOIN cita c      ON pa.id_persona = c.id_paciente
LEFT JOIN estado_cita ec ON c.id_estado = ec.id_estado
LEFT JOIN cuenta_por_cobrar cxc ON c.id_cita = cxc.id_cita
GROUP BY pa.id_persona, pa.numero_historia_clinica, pp.nombres, pp.apellidos,
         pp.documento_identidad, pp.genero, pp.fecha_nacimiento, pp.telefono, pa.seguro_medico
ORDER BY deuda_total_Bs DESC, total_citas DESC;

-- ============================================================
-- REPORTE 5: Reporte de registros históricos
-- ============================================================
SELECT '-- REPORTE 5: Historial de consultas médicas con diagnósticos' AS descripcion;
SELECT
    cm.id_consulta,
    cm.fecha_atencion,
    CONCAT(pp.nombres, ' ', pp.apellidos)        AS paciente,
    pa.numero_historia_clinica,
    TIMESTAMPDIFF(YEAR, pp.fecha_nacimiento, CURDATE()) AS edad,
    CONCAT(pm.nombres, ' ', pm.apellidos)        AS medico,
    e.nombre                                     AS especialidad,
    cm.sintomas,
    cm.diagnostico,
    cm.tratamiento_recetado,
    hc.antecedentes_personales,
    hc.alergias
FROM consulta_medica cm
JOIN cita c              ON cm.id_cita            = c.id_cita
JOIN paciente pa         ON c.id_paciente         = pa.id_persona
JOIN persona pp          ON pa.id_persona         = pp.id_persona
JOIN historia_clinica hc ON cm.id_historia_clinica = hc.id_historia
JOIN medico m            ON c.id_medico           = m.id_persona
JOIN persona pm          ON m.id_persona          = pm.id_persona
JOIN especialidad e      ON m.id_especialidad     = e.id_especialidad
ORDER BY cm.fecha_atencion DESC;

-- ============================================================
-- REPORTE 6: Top 10 con mayor frecuencia/relevancia
-- ============================================================
SELECT '-- REPORTE 6: Top 10 pacientes más frecuentes y su deuda pendiente' AS descripcion;
SELECT
    ROW_NUMBER() OVER (ORDER BY COUNT(c.id_cita) DESC) AS ranking,
    CONCAT(pp.nombres, ' ', pp.apellidos)        AS paciente,
    pp.documento_identidad                       AS CI,
    pa.seguro_medico,
    COUNT(c.id_cita)                             AS total_citas,
    COUNT(cm.id_consulta)                        AS consultas_realizadas,
    COALESCE(SUM(cxc.saldo_pendiente), 0)        AS saldo_pendiente_Bs
FROM cita c
JOIN paciente pa     ON c.id_paciente = pa.id_persona
JOIN persona pp      ON pa.id_persona = pp.id_persona
LEFT JOIN consulta_medica cm ON c.id_cita = cm.id_cita
LEFT JOIN cuenta_por_cobrar cxc ON c.id_cita = cxc.id_cita
GROUP BY pp.id_persona, pp.nombres, pp.apellidos, pp.documento_identidad, pa.seguro_medico
ORDER BY total_citas DESC
LIMIT 10;

-- ============================================================
-- REPORTE 7: Alertas — cuentas con saldo pendiente y citas próximas
-- ============================================================
SELECT '-- REPORTE 7: ALERTAS — Cuentas pendientes y citas próximas (7 días)' AS descripcion;

-- Alerta 7A: Cuentas pendientes de pago
SELECT
    'CUENTA PENDIENTE'                           AS tipo_alerta,
    CONCAT(pp.nombres, ' ', pp.apellidos)        AS paciente,
    pp.telefono,
    cc.nombre_concepto                           AS servicio,
    cxc.monto_total                              AS monto_Bs,
    cxc.saldo_pendiente                          AS deuda_Bs,
    cxc.fecha_emision,
    DATEDIFF(CURDATE(), cxc.fecha_emision)       AS dias_vencido
FROM cuenta_por_cobrar cxc
JOIN cita c              ON cxc.id_cita       = c.id_cita
JOIN paciente pa         ON cxc.id_paciente   = pa.id_persona
JOIN persona pp          ON pa.id_persona     = pp.id_persona
JOIN catalogo_costo cc   ON cxc.id_costo      = cc.id_costo
JOIN estado_cuenta ec    ON cxc.id_estado_pago = ec.id_estado
WHERE ec.nombre IN ('PENDIENTE', 'PAGADO_PARCIAL')
ORDER BY dias_vencido DESC;

-- Alerta 7B: Citas confirmadas en los próximos 7 días
SELECT
    'CITA PRÓXIMA'                               AS tipo_alerta,
    c.fecha_cita,
    c.hora_cita,
    DATEDIFF(c.fecha_cita, CURDATE())            AS dias_restantes,
    CONCAT(pp.nombres, ' ', pp.apellidos)        AS paciente,
    pp.telefono                                  AS tel_paciente,
    CONCAT(pm.nombres, ' ', pm.apellidos)        AS medico,
    e.nombre                                     AS especialidad,
    m.consultorio
FROM cita c
JOIN paciente pa     ON c.id_paciente      = pa.id_persona
JOIN persona pp      ON pa.id_persona      = pp.id_persona
JOIN medico m        ON c.id_medico        = m.id_persona
JOIN persona pm      ON m.id_persona       = pm.id_persona
JOIN especialidad e  ON m.id_especialidad  = e.id_especialidad
JOIN estado_cita ec  ON c.id_estado        = ec.id_estado
WHERE ec.nombre IN ('CONFIRMADA','PROGRAMADA')
  AND c.fecha_cita BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 7 DAY)
ORDER BY c.fecha_cita, c.hora_cita;

SELECT '=== OPTIMIZACIÓN CON ÍNDICES Y EXPLAIN ===' AS seccion;

-- Verificar uso de índices
EXPLAIN SELECT * FROM cita WHERE fecha_cita = '2026-11-28';
EXPLAIN SELECT * FROM cita WHERE id_paciente = 7 AND id_estado = 2;
EXPLAIN SELECT * FROM cuenta_por_cobrar WHERE saldo_pendiente > 0;
EXPLAIN SELECT * FROM persona WHERE documento_identidad = '3918273SC';

-- Estadísticas de rendimiento
SHOW INDEX FROM cita;
SHOW INDEX FROM cuenta_por_cobrar;
SHOW INDEX FROM persona;

-- Estadísticas globales
SHOW STATUS LIKE 'Handler_read%';
SHOW STATUS LIKE 'Select_%';

SELECT 'Consultas, reportes y optimización completados exitosamente.' AS resultado;
