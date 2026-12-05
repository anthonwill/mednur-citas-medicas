package com.mednur.dao;

import com.mednur.util.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ConsultaReporteDAO — Ejecuta directamente en MySQL las 10 Consultas Operativas Obligatorias
 * y los 7 Reportes Obligatorios de la rúbrica, devolviendo resultados tabulares dinámicos.
 */
public class ConsultaReporteDAO {

    public static class ResultadoTabla {
        public final String titulo;
        public final String sqlUsado;
        public final String[] columnas;
        public final List<Object[]> filas;
        public final long tiempoMs;

        public ResultadoTabla(String titulo, String sqlUsado, String[] columnas, List<Object[]> filas, long tiempoMs) {
            this.titulo   = titulo;
            this.sqlUsado = sqlUsado;
            this.columnas = columnas;
            this.filas    = filas;
            this.tiempoMs = tiempoMs;
        }
    }

    /** Ejecuta cualquiera de las 10 consultas operativas obligatorias (1..10). */
    public ResultadoTabla ejecutarConsultaOperativa(int numero, String param1, String param2, String param3) throws SQLException {
        String titulo;
        String sql;
        List<Object> params = new ArrayList<>();

        switch (numero) {
            case 1:
                titulo = "1. Consulta General de Registros (Todas las Citas)";
                sql = "SELECT c.id_cita AS ID, c.fecha_cita AS Fecha, c.hora_cita AS Hora, "
                    + "ec.nombre AS Estado, CONCAT(pp.nombres,' ',pp.apellidos) AS Paciente, "
                    + "CONCAT(pm.nombres,' ',pm.apellidos) AS Medico, e.nombre AS Especialidad, "
                    + "c.motivo_consulta AS Motivo "
                    + "FROM cita c "
                    + "JOIN paciente pa ON c.id_paciente = pa.id_persona "
                    + "JOIN persona pp ON pa.id_persona = pp.id_persona "
                    + "JOIN medico m ON c.id_medico = m.id_persona "
                    + "JOIN persona pm ON m.id_persona = pm.id_persona "
                    + "JOIN especialidad e ON m.id_especialidad = e.id_especialidad "
                    + "JOIN estado_cita ec ON c.id_estado = ec.id_estado "
                    + "ORDER BY c.fecha_cita DESC, c.hora_cita";
                break;

            case 2:
                titulo = "2. Consulta Individual por Clave Primaria (ID de Cita)";
                sql = "SELECT c.id_cita AS ID, c.fecha_cita AS Fecha, c.hora_cita AS Hora, "
                    + "ec.nombre AS Estado, CONCAT(pp.nombres,' ',pp.apellidos) AS Paciente, "
                    + "pp.documento_identidad AS CI, pa.numero_historia_clinica AS Historia, "
                    + "CONCAT(pm.nombres,' ',pm.apellidos) AS Medico, e.nombre AS Especialidad, "
                    + "m.consultorio AS Consultorio, cm.diagnostico AS Diagnostico, "
                    + "cxc.monto_total AS Monto_Bs, cxc.saldo_pendiente AS Saldo_Bs "
                    + "FROM cita c "
                    + "JOIN paciente pa ON c.id_paciente = pa.id_persona "
                    + "JOIN persona pp ON pa.id_persona = pp.id_persona "
                    + "JOIN medico m ON c.id_medico = m.id_persona "
                    + "JOIN persona pm ON m.id_persona = pm.id_persona "
                    + "JOIN especialidad e ON m.id_especialidad = e.id_especialidad "
                    + "JOIN estado_cita ec ON c.id_estado = ec.id_estado "
                    + "LEFT JOIN consulta_medica cm ON c.id_cita = cm.id_cita "
                    + "LEFT JOIN cuenta_por_cobrar cxc ON c.id_cita = cxc.id_cita "
                    + "WHERE c.id_cita = ?";
                int idBuscado = 1;
                try { if (param1 != null && !param1.isBlank()) idBuscado = Integer.parseInt(param1.trim()); }
                catch (NumberFormatException ignored) {}
                params.add(idBuscado);
                break;

            case 3:
                titulo = "3. Consulta por Múltiples Criterios (Especialidad + Estado + Rango Fechas)";
                sql = "SELECT c.id_cita AS ID, c.fecha_cita AS Fecha, c.hora_cita AS Hora, "
                    + "ec.nombre AS Estado, CONCAT(pp.nombres,' ',pp.apellidos) AS Paciente, "
                    + "CONCAT(pm.nombres,' ',pm.apellidos) AS Medico, e.nombre AS Especialidad "
                    + "FROM cita c "
                    + "JOIN paciente pa ON c.id_paciente = pa.id_persona "
                    + "JOIN persona pp ON pa.id_persona = pp.id_persona "
                    + "JOIN medico m ON c.id_medico = m.id_persona "
                    + "JOIN persona pm ON m.id_persona = pm.id_persona "
                    + "JOIN especialidad e ON m.id_especialidad = e.id_especialidad "
                    + "JOIN estado_cita ec ON c.id_estado = ec.id_estado "
                    + "WHERE (? = '' OR e.nombre LIKE ?) "
                    + "  AND c.fecha_cita BETWEEN ? AND ? "
                    + "ORDER BY c.fecha_cita, c.hora_cita";
                String esp = (param1 == null) ? "" : param1.trim();
                String fIni = (param2 == null || param2.isBlank()) ? "2026-01-01" : param2.trim();
                String fFin = (param3 == null || param3.isBlank()) ? "2026-12-31" : param3.trim();
                params.add(esp);
                params.add("%" + esp + "%");
                params.add(fIni);
                params.add(fFin);
                break;

            case 4:
                titulo = "4. Consulta de Registros Activos (Citas Programadas / Confirmadas)";
                sql = "SELECT c.id_cita AS ID, c.fecha_cita AS Fecha, c.hora_cita AS Hora, "
                    + "ec.nombre AS Estado, CONCAT(pp.nombres,' ',pp.apellidos) AS Paciente, "
                    + "pp.telefono AS Telefono, CONCAT(pm.nombres,' ',pm.apellidos) AS Medico, "
                    + "e.nombre AS Especialidad, m.consultorio AS Consultorio "
                    + "FROM cita c "
                    + "JOIN paciente pa ON c.id_paciente = pa.id_persona "
                    + "JOIN persona pp ON pa.id_persona = pp.id_persona "
                    + "JOIN medico m ON c.id_medico = m.id_persona "
                    + "JOIN persona pm ON m.id_persona = pm.id_persona "
                    + "JOIN especialidad e ON m.id_especialidad = e.id_especialidad "
                    + "JOIN estado_cita ec ON c.id_estado = ec.id_estado "
                    + "WHERE ec.nombre IN ('PROGRAMADA','CONFIRMADA') AND pa.activo = 1 "
                    + "ORDER BY c.fecha_cita, c.hora_cita";
                break;

            case 5:
                titulo = "5. Consulta de Registros Inactivos (Citas Canceladas / No Asistió y Pacientes Inactivos)";
                sql = "SELECT c.id_cita AS ID, c.fecha_cita AS Fecha, c.hora_cita AS Hora, "
                    + "ec.nombre AS Estado, CONCAT(pp.nombres,' ',pp.apellidos) AS Paciente, "
                    + "CONCAT(pm.nombres,' ',pm.apellidos) AS Medico, c.motivo_consulta AS Motivo "
                    + "FROM cita c "
                    + "JOIN paciente pa ON c.id_paciente = pa.id_persona "
                    + "JOIN persona pp ON pa.id_persona = pp.id_persona "
                    + "JOIN medico m ON c.id_medico = m.id_persona "
                    + "JOIN persona pm ON m.id_persona = pm.id_persona "
                    + "JOIN estado_cita ec ON c.id_estado = ec.id_estado "
                    + "WHERE ec.nombre IN ('CANCELADA','NO_ASISTIO') OR pa.activo = 0 "
                    + "ORDER BY c.fecha_cita DESC";
                break;

            case 6:
                titulo = "6. Consulta con 7 Tablas Relacionadas (Cita + Paciente + Médico + Especialidad + Consulta + CxC + Estado)";
                sql = "SELECT c.id_cita AS ID, c.fecha_cita AS Fecha, "
                    + "CONCAT(pp.nombres,' ',pp.apellidos) AS Paciente, pa.numero_historia_clinica AS HC, "
                    + "CONCAT(pm.nombres,' ',pm.apellidos) AS Medico, e.nombre AS Especialidad, "
                    + "IFNULL(cm.diagnostico, 'Sin atender') AS Diagnostico, "
                    + "cc.nombre_concepto AS Tarifa, cxc.monto_total AS Total_Bs, "
                    + "cxc.saldo_pendiente AS Saldo_Bs, ec2.nombre AS Estado_Pago "
                    + "FROM cita c "
                    + "JOIN paciente pa ON c.id_paciente = pa.id_persona "
                    + "JOIN persona pp ON pa.id_persona = pp.id_persona "
                    + "JOIN medico m ON c.id_medico = m.id_persona "
                    + "JOIN persona pm ON m.id_persona = pm.id_persona "
                    + "JOIN especialidad e ON m.id_especialidad = e.id_especialidad "
                    + "LEFT JOIN consulta_medica cm ON c.id_cita = cm.id_cita "
                    + "LEFT JOIN cuenta_por_cobrar cxc ON c.id_cita = cxc.id_cita "
                    + "LEFT JOIN catalogo_costo cc ON cxc.id_costo = cc.id_costo "
                    + "LEFT JOIN estado_cuenta ec2 ON cxc.id_estado_pago = ec2.id_estado "
                    + "ORDER BY c.id_cita";
                break;

            case 7:
                titulo = "7. Consulta con Funciones Agregadas (COUNT, SUM, AVG, MIN, MAX por Especialidad)";
                sql = "SELECT e.nombre AS Especialidad, "
                    + "COUNT(c.id_cita) AS Total_Citas, "
                    + "ROUND(SUM(cxc.monto_total), 2) AS Facturado_Bs, "
                    + "ROUND(AVG(cxc.monto_total), 2) AS Promedio_Bs, "
                    + "ROUND(MIN(cxc.monto_total), 2) AS Minimo_Bs, "
                    + "ROUND(MAX(cxc.monto_total), 2) AS Maximo_Bs, "
                    + "ROUND(SUM(cxc.saldo_pendiente), 2) AS Saldo_Pendiente_Bs "
                    + "FROM especialidad e "
                    + "LEFT JOIN medico m ON e.id_especialidad = m.id_especialidad "
                    + "LEFT JOIN cita c ON m.id_persona = c.id_medico "
                    + "LEFT JOIN cuenta_por_cobrar cxc ON c.id_cita = cxc.id_cita "
                    + "GROUP BY e.id_especialidad, e.nombre "
                    + "ORDER BY Facturado_Bs DESC";
                break;

            case 8:
                titulo = "8. Consulta con Funciones de Fecha (YEAR, MONTH, DATEDIFF, TIMESTAMPDIFF)";
                sql = "SELECT c.id_cita AS ID, c.fecha_cita AS Fecha_Cita, "
                    + "DAYNAME(c.fecha_cita) AS Dia_Semana, "
                    + "DATE_FORMAT(c.fecha_cita, '%d/%m/%Y') AS Fecha_BO, "
                    + "DATEDIFF(c.fecha_cita, CURDATE()) AS Dias_Desde_Hoy, "
                    + "CONCAT(pp.nombres,' ',pp.apellidos) AS Paciente, "
                    + "TIMESTAMPDIFF(YEAR, pp.fecha_nacimiento, CURDATE()) AS Edad_Anios, "
                    + "ec.nombre AS Estado "
                    + "FROM cita c "
                    + "JOIN persona pp ON c.id_paciente = pp.id_persona "
                    + "JOIN estado_cita ec ON c.id_estado = ec.id_estado "
                    + "ORDER BY c.fecha_cita DESC";
                break;

            case 9:
                titulo = "9. Consulta con Subconsultas (Pacientes con Monto Facturado Superior al Promedio)";
                sql = "SELECT CONCAT(p.nombres,' ',p.apellidos) AS Paciente, "
                    + "p.documento_identidad AS CI, pa.seguro_medico AS Seguro, "
                    + "(SELECT COUNT(*) FROM cita c2 WHERE c2.id_paciente = pa.id_persona) AS Total_Citas, "
                    + "ROUND((SELECT IFNULL(SUM(cxc2.monto_total),0) FROM cuenta_por_cobrar cxc2 WHERE cxc2.id_paciente = pa.id_persona), 2) AS Total_Facturado_Bs, "
                    + "ROUND((SELECT AVG(monto_total) FROM cuenta_por_cobrar), 2) AS Promedio_General_Bs "
                    + "FROM paciente pa JOIN persona p ON pa.id_persona = p.id_persona "
                    + "WHERE (SELECT IFNULL(SUM(cxc3.monto_total),0) FROM cuenta_por_cobrar cxc3 WHERE cxc3.id_paciente = pa.id_persona) "
                    + "      >= (SELECT AVG(monto_total) FROM cuenta_por_cobrar) "
                    + "ORDER BY Total_Facturado_Bs DESC";
                break;

            case 10:
            default:
                titulo = "10. Consulta con Ordenamientos y Filtros Avanzados (Cuentas con Deuda / Seguro)";
                sql = "SELECT cxc.id_cuenta AS ID_Cuenta, CONCAT(pp.nombres,' ',pp.apellidos) AS Paciente, "
                    + "IFNULL(pa.seguro_medico, 'Particular') AS Seguro, "
                    + "cc.nombre_concepto AS Servicio, cxc.monto_total AS Total_Bs, "
                    + "cxc.saldo_pendiente AS Saldo_Bs, "
                    + "ROUND(((cxc.monto_total - cxc.saldo_pendiente) / NULLIF(cxc.monto_total,0)) * 100, 1) AS Porc_Pagado, "
                    + "ec.nombre AS Estado_Cuenta "
                    + "FROM cuenta_por_cobrar cxc "
                    + "JOIN paciente pa ON cxc.id_paciente = pa.id_persona "
                    + "JOIN persona pp ON pa.id_persona = pp.id_persona "
                    + "JOIN catalogo_costo cc ON cxc.id_costo = cc.id_costo "
                    + "JOIN estado_cuenta ec ON cxc.id_estado_pago = ec.id_estado "
                    + "WHERE ec.nombre <> 'ANULADO' "
                    + "ORDER BY cxc.saldo_pendiente DESC, cxc.monto_total DESC, pp.apellidos ASC";
                break;
        }

        return ejecutarQuery(titulo, sql, params);
    }

    /** Ejecuta cualquiera de los 7 reportes obligatorios (1..7). */
    public ResultadoTabla ejecutarReporte(int numero, String fechaDesde, String fechaHasta, String entidadFiltro) throws SQLException {
        String titulo;
        String sql;
        List<Object> params = new ArrayList<>();

        String fIni = (fechaDesde == null || fechaDesde.isBlank()) ? "2026-01-01" : fechaDesde.trim();
        String fFin = (fechaHasta == null || fechaHasta.isBlank()) ? "2026-12-31" : fechaHasta.trim();

        switch (numero) {
            case 1:
                titulo = "Reporte 1: Reporte General del Sistema (Resumen Ejecutivo MEDNUR)";
                sql = "SELECT 'Pacientes Registrados' AS Indicador, COUNT(*) AS Cantidad, CONCAT(SUM(activo), ' activos') AS Detalle FROM paciente "
                    + "UNION ALL SELECT 'Médicos Activos', COUNT(*), CONCAT(COUNT(DISTINCT id_especialidad), ' especialidades') FROM medico WHERE activo=1 "
                    + "UNION ALL SELECT 'Total de Citas', COUNT(*), 'Todos los estados' FROM cita "
                    + "UNION ALL SELECT 'Consultas Atendidas', COUNT(*), 'Con diagnóstico registrado' FROM consulta_medica "
                    + "UNION ALL SELECT 'Total Facturado (Bs)', ROUND(IFNULL(SUM(monto_total),0),2), 'Cuentas emitidas' FROM cuenta_por_cobrar WHERE id_estado_pago <> 4 "
                    + "UNION ALL SELECT 'Total Recaudado (Bs)', ROUND(IFNULL(SUM(monto_pagado),0),2), CONCAT(COUNT(*), ' pagos registrados') FROM pago "
                    + "UNION ALL SELECT 'Saldo Pendiente (Bs)', ROUND(IFNULL(SUM(saldo_pendiente),0),2), 'Por cobrar' FROM cuenta_por_cobrar WHERE saldo_pendiente > 0";
                break;

            case 2:
                titulo = "Reporte 2: Reporte Filtrado por Fechas (" + fIni + " al " + fFin + ")";
                sql = "SELECT c.id_cita AS ID, c.fecha_cita AS Fecha, c.hora_cita AS Hora, "
                    + "ec.nombre AS Estado_Cita, CONCAT(pp.nombres,' ',pp.apellidos) AS Paciente, "
                    + "CONCAT(pm.nombres,' ',pm.apellidos) AS Medico, e.nombre AS Especialidad, "
                    + "IFNULL(cxc.monto_total, 0) AS Monto_Bs, IFNULL(cxc.saldo_pendiente, 0) AS Saldo_Bs "
                    + "FROM cita c "
                    + "JOIN persona pp ON c.id_paciente = pp.id_persona "
                    + "JOIN medico m ON c.id_medico = m.id_persona "
                    + "JOIN persona pm ON m.id_persona = pm.id_persona "
                    + "JOIN especialidad e ON m.id_especialidad = e.id_especialidad "
                    + "JOIN estado_cita ec ON c.id_estado = ec.id_estado "
                    + "LEFT JOIN cuenta_por_cobrar cxc ON c.id_cita = cxc.id_cita "
                    + "WHERE c.fecha_cita BETWEEN ? AND ? "
                    + "ORDER BY c.fecha_cita, c.hora_cita";
                params.add(fIni);
                params.add(fFin);
                break;

            case 3:
                titulo = "Reporte 3: Reporte Resumido con GROUP BY y HAVING (Rendimiento por Médico)";
                sql = "SELECT CONCAT(pm.nombres,' ',pm.apellidos) AS Medico, e.nombre AS Especialidad, "
                    + "m.consultorio AS Consultorio, COUNT(c.id_cita) AS Total_Citas, "
                    + "SUM(CASE WHEN ec.nombre='ATENDIDA' THEN 1 ELSE 0 END) AS Atendidas, "
                    + "SUM(CASE WHEN ec.nombre IN ('PROGRAMADA','CONFIRMADA') THEN 1 ELSE 0 END) AS Pendientes, "
                    + "ROUND(IFNULL(SUM(cxc.monto_total),0), 2) AS Facturado_Bs "
                    + "FROM medico m "
                    + "JOIN persona pm ON m.id_persona = pm.id_persona "
                    + "JOIN especialidad e ON m.id_especialidad = e.id_especialidad "
                    + "LEFT JOIN cita c ON m.id_persona = c.id_medico "
                    + "LEFT JOIN estado_cita ec ON c.id_estado = ec.id_estado "
                    + "LEFT JOIN cuenta_por_cobrar cxc ON c.id_cita = cxc.id_cita AND cxc.id_estado_pago <> 4 "
                    + "GROUP BY m.id_persona, pm.nombres, pm.apellidos, e.nombre, m.consultorio "
                    + "HAVING COUNT(c.id_cita) >= 1 "
                    + "ORDER BY Total_Citas DESC, Facturado_Bs DESC";
                break;

            case 4:
                titulo = "Reporte 4: Reporte Detallado por Entidad Principal (Pacientes y su Historial)";
                sql = "SELECT pa.numero_historia_clinica AS Historia_Clinica, "
                    + "CONCAT(p.nombres,' ',p.apellidos) AS Paciente, p.documento_identidad AS CI, "
                    + "TIMESTAMPDIFF(YEAR, p.fecha_nacimiento, CURDATE()) AS Edad, p.genero AS Sexo, "
                    + "IFNULL(pa.seguro_medico,'Particular') AS Seguro, "
                    + "COUNT(c.id_cita) AS Citas, "
                    + "ROUND(IFNULL(SUM(cxc.monto_total),0),2) AS Total_Bs, "
                    + "ROUND(IFNULL(SUM(cxc.saldo_pendiente),0),2) AS Saldo_Bs, "
                    + "IFNULL(hc.alergias, 'Sin registro') AS Alergias "
                    + "FROM paciente pa "
                    + "JOIN persona p ON pa.id_persona = p.id_persona "
                    + "LEFT JOIN historia_clinica hc ON pa.id_persona = hc.id_paciente "
                    + "LEFT JOIN cita c ON pa.id_persona = c.id_paciente "
                    + "LEFT JOIN cuenta_por_cobrar cxc ON c.id_cita = cxc.id_cita "
                    + "WHERE (? = '' OR CONCAT(p.nombres,' ',p.apellidos) LIKE ? OR p.documento_identidad LIKE ?) "
                    + "GROUP BY pa.id_persona, pa.numero_historia_clinica, p.nombres, p.apellidos, "
                    + "         p.documento_identidad, p.fecha_nacimiento, p.genero, pa.seguro_medico, hc.alergias "
                    + "ORDER BY p.apellidos, p.nombres";
                String ent = (entidadFiltro == null) ? "" : entidadFiltro.trim();
                params.add(ent);
                params.add("%" + ent + "%");
                params.add("%" + ent + "%");
                break;

            case 5:
                titulo = "Reporte 5: Reporte de Registros Históricos (Consultas Médicas y Pagos Históricos)";
                sql = "SELECT cm.id_consulta AS ID_Consulta, DATE_FORMAT(cm.fecha_atencion,'%Y-%m-%d %H:%i') AS Fecha_Atencion, "
                    + "CONCAT(pp.nombres,' ',pp.apellidos) AS Paciente, "
                    + "CONCAT(pm.nombres,' ',pm.apellidos) AS Medico, e.nombre AS Especialidad, "
                    + "cm.diagnostico AS Diagnostico, cm.tratamiento_recetado AS Tratamiento "
                    + "FROM consulta_medica cm "
                    + "JOIN cita c ON cm.id_cita = c.id_cita "
                    + "JOIN persona pp ON c.id_paciente = pp.id_persona "
                    + "JOIN medico m ON c.id_medico = m.id_persona "
                    + "JOIN persona pm ON m.id_persona = pm.id_persona "
                    + "JOIN especialidad e ON m.id_especialidad = e.id_especialidad "
                    + "ORDER BY cm.fecha_atencion DESC";
                break;

            case 6:
                titulo = "Reporte 6: Top 10 Registros de Mayor Relevancia (Pacientes con Mayor Frecuencia / Facturación)";
                sql = "SELECT CONCAT(p.nombres,' ',p.apellidos) AS Paciente, p.documento_identidad AS CI, "
                    + "pa.numero_historia_clinica AS Historia, IFNULL(pa.seguro_medico,'Particular') AS Seguro, "
                    + "COUNT(c.id_cita) AS Total_Citas, "
                    + "ROUND(IFNULL(SUM(cxc.monto_total),0),2) AS Facturado_Bs, "
                    + "ROUND(IFNULL(SUM(cxc.monto_total - cxc.saldo_pendiente),0),2) AS Pagado_Bs "
                    + "FROM paciente pa "
                    + "JOIN persona p ON pa.id_persona = p.id_persona "
                    + "LEFT JOIN cita c ON pa.id_persona = c.id_paciente "
                    + "LEFT JOIN cuenta_por_cobrar cxc ON c.id_cita = cxc.id_cita AND cxc.id_estado_pago <> 4 "
                    + "GROUP BY pa.id_persona, p.nombres, p.apellidos, p.documento_identidad, pa.numero_historia_clinica, pa.seguro_medico "
                    + "ORDER BY Total_Citas DESC, Facturado_Bs DESC "
                    + "LIMIT 10";
                break;

            case 7:
            default:
                titulo = "Reporte 7: Reporte de Alertas (Citas Pendientes/Confirmadas y Cuentas con Saldo Pendiente)";
                sql = "SELECT 'CUENTA PENDIENTE' AS Tipo_Alerta, cxc.id_cuenta AS ID_Ref, "
                    + "DATE_FORMAT(c.fecha_cita, '%Y-%m-%d') AS Fecha, "
                    + "CONCAT(pp.nombres,' ',pp.apellidos) AS Paciente, pp.telefono AS Telefono, "
                    + "CONCAT(cc.nombre_concepto, ' — Saldo: Bs ', cxc.saldo_pendiente, ' (', ec.nombre, ')') AS Detalle_Alerta "
                    + "FROM cuenta_por_cobrar cxc "
                    + "JOIN cita c ON cxc.id_cita = c.id_cita "
                    + "JOIN persona pp ON cxc.id_paciente = pp.id_persona "
                    + "JOIN catalogo_costo cc ON cxc.id_costo = cc.id_costo "
                    + "JOIN estado_cuenta ec ON cxc.id_estado_pago = ec.id_estado "
                    + "WHERE cxc.saldo_pendiente > 0 AND ec.nombre IN ('PENDIENTE','PAGADO_PARCIAL') "
                    + "UNION ALL "
                    + "SELECT 'CITA PROXIMA', c.id_cita, DATE_FORMAT(c.fecha_cita,'%Y-%m-%d'), "
                    + "CONCAT(pp.nombres,' ',pp.apellidos), pp.telefono, "
                    + "CONCAT(ec.nombre, ' a las ', TIME_FORMAT(c.hora_cita,'%H:%i'), ' con Dr. ', pm.apellidos) "
                    + "FROM cita c "
                    + "JOIN persona pp ON c.id_paciente = pp.id_persona "
                    + "JOIN persona pm ON c.id_medico = pm.id_persona "
                    + "JOIN estado_cita ec ON c.id_estado = ec.id_estado "
                    + "WHERE ec.nombre IN ('PROGRAMADA','CONFIRMADA') "
                    + "ORDER BY Tipo_Alerta, Fecha";
                break;
        }

        return ejecutarQuery(titulo, sql, params);
    }

    private ResultadoTabla ejecutarQuery(String titulo, String sql, List<Object> params) throws SQLException {
        long t0 = System.currentTimeMillis();
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData meta = rs.getMetaData();
                int colCount = meta.getColumnCount();
                String[] columnas = new String[colCount];
                for (int i = 0; i < colCount; i++) {
                    columnas[i] = meta.getColumnLabel(i + 1);
                }
                List<Object[]> filas = new ArrayList<>();
                while (rs.next()) {
                    Object[] fila = new Object[colCount];
                    for (int i = 0; i < colCount; i++) {
                        fila[i] = rs.getObject(i + 1);
                    }
                    filas.add(fila);
                }
                long elapsed = System.currentTimeMillis() - t0;
                return new ResultadoTabla(titulo, sql, columnas, filas, elapsed);
            }
        }
    }
}
