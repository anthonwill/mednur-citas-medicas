package com.mednur.dao;

import com.mednur.model.ConsultaMedica;
import com.mednur.model.HistoriaClinica;
import com.mednur.util.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ConsultaMedicaDAO — Acceso a datos para consulta_medica e historia_clinica (BCNF).
 */
public class ConsultaMedicaDAO {

    public List<ConsultaMedica> listarTodas() throws SQLException {
        String sql = "SELECT cm.id_consulta, cm.id_cita, cm.id_historia_clinica, cm.fecha_atencion, "
                + "cm.sintomas, cm.diagnostico, cm.tratamiento_recetado, cm.observaciones, "
                + "CONCAT(pp.nombres, ' ', pp.apellidos) AS paciente_nombre, "
                + "CONCAT(pm.nombres, ' ', pm.apellidos) AS medico_nombre "
                + "FROM consulta_medica cm "
                + "JOIN cita c ON cm.id_cita = c.id_cita "
                + "JOIN persona pp ON c.id_paciente = pp.id_persona "
                + "JOIN persona pm ON c.id_medico = pm.id_persona "
                + "ORDER BY cm.fecha_atencion DESC";
        List<ConsultaMedica> lista = new ArrayList<>();
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapearConsulta(rs));
        }
        return lista;
    }

    public ConsultaMedica buscarPorCita(int idCita) throws SQLException {
        String sql = "SELECT cm.id_consulta, cm.id_cita, cm.id_historia_clinica, cm.fecha_atencion, "
                + "cm.sintomas, cm.diagnostico, cm.tratamiento_recetado, cm.observaciones, "
                + "CONCAT(pp.nombres, ' ', pp.apellidos) AS paciente_nombre, "
                + "CONCAT(pm.nombres, ' ', pm.apellidos) AS medico_nombre "
                + "FROM consulta_medica cm "
                + "JOIN cita c ON cm.id_cita = c.id_cita "
                + "JOIN persona pp ON c.id_paciente = pp.id_persona "
                + "JOIN persona pm ON c.id_medico = pm.id_persona "
                + "WHERE cm.id_cita = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCita);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapearConsulta(rs);
            }
        }
        return null;
    }

    public int obtenerOCrearHistoriaId(int idPaciente) throws SQLException {
        String sql = "SELECT id_historia FROM historia_clinica WHERE id_paciente = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPaciente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        String ins = "INSERT INTO historia_clinica (id_paciente) VALUES (?)";
        try (PreparedStatement ps = conn.prepareStatement(ins, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, idPaciente);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        throw new SQLException("No se pudo obtener ni crear historia clínica para paciente " + idPaciente);
    }

    public HistoriaClinica obtenerHistoriaPorPaciente(int idPaciente) throws SQLException {
        String sql = "SELECT id_historia, id_paciente, fecha_creacion, antecedentes_personales, "
                + "antecedentes_familiares, alergias, observaciones_generales "
                + "FROM historia_clinica WHERE id_paciente = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPaciente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Timestamp ts = rs.getTimestamp("fecha_creacion");
                    return new HistoriaClinica(
                            rs.getInt("id_historia"),
                            rs.getInt("id_paciente"),
                            ts != null ? ts.toLocalDateTime() : null,
                            rs.getString("antecedentes_personales"),
                            rs.getString("antecedentes_familiares"),
                            rs.getString("alergias"),
                            rs.getString("observaciones_generales")
                    );
                }
            }
        }
        return null;
    }

    public void actualizarHistoria(HistoriaClinica h) throws SQLException {
        String sql = "UPDATE historia_clinica SET antecedentes_personales=?, antecedentes_familiares=?, "
                + "alergias=?, observaciones_generales=? WHERE id_historia=?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, h.getAntecedentesPersonales());
            ps.setString(2, h.getAntecedentesFamiliares());
            ps.setString(3, h.getAlergias());
            ps.setString(4, h.getObservacionesGenerales());
            ps.setInt(5, h.getIdHistoria());
            ps.executeUpdate();
        }
    }

    public int insertar(ConsultaMedica cm) throws SQLException {
        String sql = "INSERT INTO consulta_medica "
                + "(id_cita, id_historia_clinica, sintomas, diagnostico, tratamiento_recetado, observaciones) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, cm.getIdCita());
            ps.setInt(2, cm.getIdHistoriaClinica());
            ps.setString(3, cm.getSintomas());
            ps.setString(4, cm.getDiagnostico());
            ps.setString(5, cm.getTratamientoRecetado());
            ps.setString(6, cm.getObservaciones());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    cm.setIdConsulta(id);
                    return id;
                }
            }
        }
        throw new SQLException("No se pudo registrar la consulta médica.");
    }

    private ConsultaMedica mapearConsulta(ResultSet rs) throws SQLException {
        Timestamp fa = rs.getTimestamp("fecha_atencion");
        ConsultaMedica cm = new ConsultaMedica(
                rs.getInt("id_consulta"),
                rs.getInt("id_cita"),
                rs.getInt("id_historia_clinica"),
                fa != null ? fa.toLocalDateTime() : null,
                rs.getString("sintomas"),
                rs.getString("diagnostico"),
                rs.getString("tratamiento_recetado"),
                rs.getString("observaciones")
        );
        cm.setNombrePaciente(rs.getString("paciente_nombre"));
        cm.setNombreMedico(rs.getString("medico_nombre"));
        return cm;
    }
}
