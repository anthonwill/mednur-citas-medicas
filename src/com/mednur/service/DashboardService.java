package com.mednur.service;

import com.mednur.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * DashboardService — Capa de Servicio Estadístico según diagrama UML MEDNUR.
 * Métodos UML exactos:
 *   + obtenerDistribucionPorSexo(): Map<String, Integer>
 *   + obtenerCitasPorEspecialidad(): Map<String, Integer>
 *   + obtenerDistribucionRangosEdad(): Map<String, Integer>
 *   + obtenerMedicosMasConsultados(topN: int): Map<String, Integer>
 *   + obtenerAtencionesPorMes(anio: int): Map<String, Integer>
 *
 * Todas las consultas se ejecutan en vivo contra MySQL para alimentar JFreeChart.
 */
public class DashboardService {

    /** Gráfico 1 (Torta / Pie): Distribución de pacientes por sexo */
    public Map<String, Integer> obtenerDistribucionPorSexo() throws SQLException {
        String sql = "SELECT CASE p.genero WHEN 'M' THEN 'Masculino' WHEN 'F' THEN 'Femenino' ELSE 'Otro' END AS categoria, "
                + "COUNT(*) AS cantidad "
                + "FROM paciente pa JOIN persona p ON pa.id_persona = p.id_persona "
                + "GROUP BY categoria ORDER BY cantidad DESC";
        return ejecutarMapaEntero(sql, null);
    }

    /** Gráfico 2 (Torta / Pie): Distribución de citas por especialidad médica */
    public Map<String, Integer> obtenerCitasPorEspecialidad() throws SQLException {
        String sql = "SELECT e.nombre AS especialidad, COUNT(c.id_cita) AS total "
                + "FROM especialidad e "
                + "LEFT JOIN medico m ON e.id_especialidad = m.id_especialidad "
                + "LEFT JOIN cita c ON m.id_persona = c.id_medico "
                + "GROUP BY e.id_especialidad, e.nombre "
                + "HAVING total > 0 "
                + "ORDER BY total DESC";
        return ejecutarMapaEntero(sql, null);
    }

    /** Gráfico 3 (Barras / Histograma): Distribución de pacientes por rangos de edad */
    public Map<String, Integer> obtenerDistribucionRangosEdad() throws SQLException {
        String sql = "SELECT rango, COUNT(*) AS cantidad FROM ("
                + "  SELECT CASE "
                + "    WHEN TIMESTAMPDIFF(YEAR, p.fecha_nacimiento, CURDATE()) < 18 THEN '0 - 17 años' "
                + "    WHEN TIMESTAMPDIFF(YEAR, p.fecha_nacimiento, CURDATE()) BETWEEN 18 AND 30 THEN '18 - 30 años' "
                + "    WHEN TIMESTAMPDIFF(YEAR, p.fecha_nacimiento, CURDATE()) BETWEEN 31 AND 45 THEN '31 - 45 años' "
                + "    WHEN TIMESTAMPDIFF(YEAR, p.fecha_nacimiento, CURDATE()) BETWEEN 46 AND 60 THEN '46 - 60 años' "
                + "    ELSE '61+ años' END AS rango, "
                + "  CASE "
                + "    WHEN TIMESTAMPDIFF(YEAR, p.fecha_nacimiento, CURDATE()) < 18 THEN 1 "
                + "    WHEN TIMESTAMPDIFF(YEAR, p.fecha_nacimiento, CURDATE()) BETWEEN 18 AND 30 THEN 2 "
                + "    WHEN TIMESTAMPDIFF(YEAR, p.fecha_nacimiento, CURDATE()) BETWEEN 31 AND 45 THEN 3 "
                + "    WHEN TIMESTAMPDIFF(YEAR, p.fecha_nacimiento, CURDATE()) BETWEEN 46 AND 60 THEN 4 "
                + "    ELSE 5 END AS orden "
                + "  FROM paciente pa JOIN persona p ON pa.id_persona = p.id_persona "
                + ") t GROUP BY rango, orden ORDER BY orden";
        return ejecutarMapaEntero(sql, null);
    }

    /** Gráfico 4 (Estadística libre N.º 1): Médicos con mayor cantidad de citas/consultas */
    public Map<String, Integer> obtenerMedicosMasConsultados(int topN) throws SQLException {
        String sql = "SELECT CONCAT('Dr. ', p.apellidos, ' (', LEFT(e.nombre,6), ')') AS medico, "
                + "COUNT(c.id_cita) AS total "
                + "FROM medico m "
                + "JOIN persona p ON m.id_persona = p.id_persona "
                + "JOIN especialidad e ON m.id_especialidad = e.id_especialidad "
                + "LEFT JOIN cita c ON m.id_persona = c.id_medico "
                + "GROUP BY m.id_persona, p.apellidos, e.nombre "
                + "ORDER BY total DESC LIMIT ?";
        return ejecutarMapaEntero(sql, topN);
    }

    /** Gráfico 5 (Estadística libre N.º 2): Atenciones / citas registradas por mes del año */
    public Map<String, Integer> obtenerAtencionesPorMes(int anio) throws SQLException {
        String sql = "SELECT DATE_FORMAT(fecha_cita, '%Y-%m') AS mes, COUNT(*) AS total "
                + "FROM cita "
                + "WHERE YEAR(fecha_cita) = ? "
                + "GROUP BY DATE_FORMAT(fecha_cita, '%Y-%m') "
                + "ORDER BY mes";
        Map<String, Integer> resultado = ejecutarMapaEntero(sql, anio);
        // Si el año solicitado no tiene datos, mostrar todos los meses existentes
        if (resultado.isEmpty()) {
            String sqlTodos = "SELECT DATE_FORMAT(fecha_cita, '%Y-%m') AS mes, COUNT(*) AS total "
                    + "FROM cita GROUP BY DATE_FORMAT(fecha_cita, '%Y-%m') ORDER BY mes";
            resultado = ejecutarMapaEntero(sqlTodos, null);
        }
        return resultado;
    }

    /** Distribución complementaria por estado de citas */
    public Map<String, Integer> obtenerDistribucionPorEstadoCita() throws SQLException {
        String sql = "SELECT ec.nombre AS estado, COUNT(c.id_cita) AS total "
                + "FROM estado_cita ec LEFT JOIN cita c ON ec.id_estado = c.id_estado "
                + "GROUP BY ec.id_estado, ec.nombre ORDER BY total DESC";
        return ejecutarMapaEntero(sql, null);
    }

    /** Ingresos recaudados por mes (en Bolivianos) */
    public Map<String, Double> obtenerIngresosPorMes() throws SQLException {
        String sql = "SELECT DATE_FORMAT(fecha_pago, '%Y-%m') AS mes, ROUND(SUM(monto_pagado), 2) AS total_bs "
                + "FROM pago GROUP BY DATE_FORMAT(fecha_pago, '%Y-%m') ORDER BY mes";
        Map<String, Double> map = new LinkedHashMap<>();
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString(1), rs.getDouble(2));
            }
        }
        return map;
    }

    /** KPIs generales para tarjetas superiores del Dashboard */
    public Map<String, String> obtenerKPIs() throws SQLException {
        Map<String, String> kpis = new LinkedHashMap<>();
        Connection conn = ConexionBD.getInstancia().getConexion();
        String sql = "SELECT "
                + "(SELECT COUNT(*) FROM paciente WHERE activo = 1) AS pac_activos, "
                + "(SELECT COUNT(*) FROM medico WHERE activo = 1) AS med_activos, "
                + "(SELECT COUNT(*) FROM cita) AS total_citas, "
                + "(SELECT COUNT(*) FROM cita c JOIN estado_cita ec ON c.id_estado=ec.id_estado WHERE ec.nombre IN ('PROGRAMADA','CONFIRMADA')) AS citas_pend, "
                + "(SELECT ROUND(IFNULL(SUM(monto_pagado),0), 2) FROM pago) AS recaudado_bs, "
                + "(SELECT ROUND(IFNULL(SUM(saldo_pendiente),0), 2) FROM cuenta_por_cobrar WHERE saldo_pendiente > 0) AS saldo_bs";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                kpis.put("Pacientes Activos", String.valueOf(rs.getInt("pac_activos")));
                kpis.put("Médicos Activos",   String.valueOf(rs.getInt("med_activos")));
                kpis.put("Total Citas",       String.valueOf(rs.getInt("total_citas")));
                kpis.put("Citas Pendientes",  String.valueOf(rs.getInt("citas_pend")));
                kpis.put("Recaudado (Bs)",    String.format("Bs %.2f", rs.getDouble("recaudado_bs")));
                kpis.put("Por Cobrar (Bs)",   String.format("Bs %.2f", rs.getDouble("saldo_bs")));
            }
        }
        return kpis;
    }

    private Map<String, Integer> ejecutarMapaEntero(String sql, Integer param) throws SQLException {
        Map<String, Integer> map = new LinkedHashMap<>();
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param != null) ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString(1), rs.getInt(2));
                }
            }
        }
        return map;
    }
}
