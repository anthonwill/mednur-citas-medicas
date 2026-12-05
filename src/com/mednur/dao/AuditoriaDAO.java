package com.mednur.dao;

import com.mednur.model.LogAuditoria;
import com.mednur.util.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * AuditoriaDAO — Acceso a datos para log_auditoria.
 */
public class AuditoriaDAO {

    public void insertar(LogAuditoria log) throws SQLException {
        String sql = "INSERT INTO log_auditoria "
                + "(id_usuario, usuario_responsable, tabla_afectada, operacion, registro_id, datos_anteriores, datos_nuevos, ip_cliente) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (log.getIdUsuario() != null) ps.setInt(1, log.getIdUsuario());
            else ps.setNull(1, Types.INTEGER);
            ps.setString(2, log.getUsuarioResponsable());
            ps.setString(3, log.getTablaAfectada());
            ps.setString(4, log.getOperacion());
            if (log.getRegistroId() != null) ps.setInt(5, log.getRegistroId());
            else ps.setNull(5, Types.INTEGER);
            ps.setString(6, log.getDatosAnteriores());
            ps.setString(7, log.getDatosNuevos());
            ps.setString(8, log.getIpCliente() != null ? log.getIpCliente() : "127.0.0.1");
            ps.executeUpdate();
        }
    }

    public List<LogAuditoria> listarRecientes(int limite) throws SQLException {
        String sql = "SELECT id_log, id_usuario, usuario_responsable, tabla_afectada, operacion, "
                + "registro_id, datos_anteriores, datos_nuevos, ip_cliente, fecha_hora "
                + "FROM log_auditoria ORDER BY fecha_hora DESC, id_log DESC LIMIT ?";
        List<LogAuditoria> lista = new ArrayList<>();
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public List<LogAuditoria> listarPorFiltros(String tabla, String operacion) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT id_log, id_usuario, usuario_responsable, tabla_afectada, operacion, "
                + "registro_id, datos_anteriores, datos_nuevos, ip_cliente, fecha_hora "
                + "FROM log_auditoria WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (tabla != null && !tabla.isBlank() && !"TODAS".equalsIgnoreCase(tabla)) {
            sql.append(" AND tabla_afectada = ?");
            params.add(tabla);
        }
        if (operacion != null && !operacion.isBlank() && !"TODAS".equalsIgnoreCase(operacion)) {
            sql.append(" AND operacion = ?");
            params.add(operacion);
        }
        sql.append(" ORDER BY fecha_hora DESC, id_log DESC LIMIT 200");

        List<LogAuditoria> lista = new ArrayList<>();
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    private LogAuditoria mapear(ResultSet rs) throws SQLException {
        LogAuditoria l = new LogAuditoria();
        l.setIdLog(rs.getInt("id_log"));
        int idU = rs.getInt("id_usuario");
        l.setIdUsuario(rs.wasNull() ? null : idU);
        l.setUsuarioResponsable(rs.getString("usuario_responsable"));
        l.setTablaAfectada(rs.getString("tabla_afectada"));
        l.setOperacion(rs.getString("operacion"));
        int regId = rs.getInt("registro_id");
        l.setRegistroId(rs.wasNull() ? null : regId);
        l.setDatosAnteriores(rs.getString("datos_anteriores"));
        l.setDatosNuevos(rs.getString("datos_nuevos"));
        l.setIpCliente(rs.getString("ip_cliente"));
        Timestamp ts = rs.getTimestamp("fecha_hora");
        if (ts != null) l.setFechaHora(ts.toLocalDateTime());
        return l;
    }
}
