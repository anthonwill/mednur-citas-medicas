package com.mednur.dao;

import com.mednur.model.Paciente;
import com.mednur.util.AuditoriaHelper;
import com.mednur.util.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * PacienteDAO — CRUD transaccional sobre persona + paciente (herencia BCNF).
 */
public class PacienteDAO {

    private static final String SELECT_BASE =
            "SELECT p.id_persona, p.documento_identidad, p.nombres, p.apellidos, "
            + "p.fecha_nacimiento, p.genero, p.telefono, p.email, "
            + "pa.numero_historia_clinica, pa.direccion, pa.contacto_emergencia, pa.seguro_medico, pa.activo "
            + "FROM paciente pa JOIN persona p ON pa.id_persona = p.id_persona ";

    public List<Paciente> listarTodos() throws SQLException {
        return consultar(SELECT_BASE + "ORDER BY p.apellidos, p.nombres", null);
    }

    public List<Paciente> listarActivos() throws SQLException {
        return consultar(SELECT_BASE + "WHERE pa.activo = 1 ORDER BY p.apellidos, p.nombres", null);
    }

    public List<Paciente> listarInactivos() throws SQLException {
        return consultar(SELECT_BASE + "WHERE pa.activo = 0 ORDER BY p.apellidos, p.nombres", null);
    }

    public List<Paciente> buscarPorCriterio(String texto) throws SQLException {
        String sql = SELECT_BASE
                + "WHERE p.nombres LIKE ? OR p.apellidos LIKE ? "
                + "OR p.documento_identidad LIKE ? OR pa.numero_historia_clinica LIKE ? "
                + "ORDER BY p.apellidos, p.nombres";
        String like = "%" + texto.trim() + "%";
        Connection conn = ConexionBD.getInstancia().getConexion();
        List<Paciente> lista = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            ps.setString(4, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public Paciente buscarPorId(int idPersona) throws SQLException {
        String sql = SELECT_BASE + "WHERE pa.id_persona = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPersona);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    public String generarSiguienteHistoriaClinica() throws SQLException {
        String sql = "SELECT COUNT(*) + 1 AS sig FROM paciente";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            int n = rs.next() ? rs.getInt("sig") : 1;
            return String.format("HC-2026-%03d", n);
        }
    }

    public int insertar(Paciente pac) throws SQLException {
        ConexionBD bd = ConexionBD.getInstancia();
        Connection conn = bd.getConexion();
        try {
            bd.iniciarTransaccion();
            String sqlPersona = "INSERT INTO persona "
                    + "(documento_identidad, nombres, apellidos, fecha_nacimiento, genero, telefono, email, tipo_persona) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, 'PACIENTE')";
            int idPersona;
            try (PreparedStatement ps = conn.prepareStatement(sqlPersona, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, pac.getDocumentoIdentidad());
                ps.setString(2, pac.getNombres());
                ps.setString(3, pac.getApellidos());
                if (pac.getFechaNacimiento() != null) ps.setDate(4, Date.valueOf(pac.getFechaNacimiento()));
                else ps.setNull(4, Types.DATE);
                ps.setString(5, pac.getGenero());
                ps.setString(6, pac.getTelefono());
                ps.setString(7, pac.getEmail());
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (!rs.next()) throw new SQLException("No se generó id_persona para el paciente.");
                    idPersona = rs.getInt(1);
                }
            }

            if (pac.getNumeroHistoriaClinica() == null || pac.getNumeroHistoriaClinica().isBlank()) {
                pac.setNumeroHistoriaClinica(generarSiguienteHistoriaClinica());
            }

            String sqlPac = "INSERT INTO paciente "
                    + "(id_persona, numero_historia_clinica, direccion, contacto_emergencia, seguro_medico, activo) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlPac)) {
                ps.setInt(1, idPersona);
                ps.setString(2, pac.getNumeroHistoriaClinica());
                ps.setString(3, pac.getDireccion());
                ps.setString(4, pac.getContactoEmergencia());
                ps.setString(5, pac.getSeguroMedico());
                ps.setBoolean(6, pac.isActivo());
                ps.executeUpdate();
            }

            bd.commit();
            pac.setIdPersona(idPersona);
            return idPersona;
        } catch (SQLException ex) {
            bd.rollback();
            throw ex;
        }
    }

    public void actualizar(Paciente pac) throws SQLException {
        ConexionBD bd = ConexionBD.getInstancia();
        Connection conn = bd.getConexion();
        try {
            bd.iniciarTransaccion();
            String sqlPersona = "UPDATE persona SET documento_identidad=?, nombres=?, apellidos=?, "
                    + "fecha_nacimiento=?, genero=?, telefono=?, email=? WHERE id_persona=?";
            try (PreparedStatement ps = conn.prepareStatement(sqlPersona)) {
                ps.setString(1, pac.getDocumentoIdentidad());
                ps.setString(2, pac.getNombres());
                ps.setString(3, pac.getApellidos());
                if (pac.getFechaNacimiento() != null) ps.setDate(4, Date.valueOf(pac.getFechaNacimiento()));
                else ps.setNull(4, Types.DATE);
                ps.setString(5, pac.getGenero());
                ps.setString(6, pac.getTelefono());
                ps.setString(7, pac.getEmail());
                ps.setInt(8, pac.getIdPersona());
                ps.executeUpdate();
            }

            String sqlPac = "UPDATE paciente SET numero_historia_clinica=?, direccion=?, "
                    + "contacto_emergencia=?, seguro_medico=?, activo=? WHERE id_persona=?";
            try (PreparedStatement ps = conn.prepareStatement(sqlPac)) {
                ps.setString(1, pac.getNumeroHistoriaClinica());
                ps.setString(2, pac.getDireccion());
                ps.setString(3, pac.getContactoEmergencia());
                ps.setString(4, pac.getSeguroMedico());
                ps.setBoolean(5, pac.isActivo());
                ps.setInt(6, pac.getIdPersona());
                ps.executeUpdate();
            }

            bd.commit();
            AuditoriaHelper.registrar("paciente", "UPDATE", pac.getIdPersona(), null,
                    "Actualizado: " + pac.getNombreCompleto() + " [" + pac.getDocumentoIdentidad() + "]");
        } catch (SQLException ex) {
            bd.rollback();
            throw ex;
        }
    }

    public void cambiarEstado(int idPersona, boolean activo) throws SQLException {
        String sql = "UPDATE paciente SET activo = ? WHERE id_persona = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, activo);
            ps.setInt(2, idPersona);
            ps.executeUpdate();
        }
        AuditoriaHelper.registrar("paciente", "UPDATE", idPersona,
                "activo=" + (!activo), "activo=" + activo);
    }

    private List<Paciente> consultar(String sql, Object param) throws SQLException {
        List<Paciente> lista = new ArrayList<>();
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param != null) ps.setObject(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        }
        return lista;
    }

    private Paciente mapear(ResultSet rs) throws SQLException {
        Date fn = rs.getDate("fecha_nacimiento");
        return new Paciente(
                rs.getInt("id_persona"),
                rs.getString("documento_identidad"),
                rs.getString("nombres"),
                rs.getString("apellidos"),
                rs.getString("telefono"),
                rs.getString("email"),
                fn != null ? fn.toLocalDate() : null,
                rs.getString("genero"),
                rs.getString("numero_historia_clinica"),
                rs.getString("direccion"),
                rs.getString("contacto_emergencia"),
                rs.getString("seguro_medico"),
                rs.getBoolean("activo")
        );
    }
}
