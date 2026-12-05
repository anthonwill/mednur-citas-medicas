package com.mednur.dao;

import com.mednur.model.HorarioAtencion;
import com.mednur.model.Medico;
import com.mednur.util.AuditoriaHelper;
import com.mednur.util.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * MedicoDAO — CRUD transaccional sobre persona + medico y gestión de HorarioAtencion.
 */
public class MedicoDAO {

    private static final String SELECT_BASE =
            "SELECT p.id_persona, p.documento_identidad, p.nombres, p.apellidos, "
            + "p.fecha_nacimiento, p.genero, p.telefono, p.email, "
            + "m.matricula_profesional, m.consultorio, m.id_especialidad, e.nombre AS nombre_especialidad, m.activo "
            + "FROM medico m "
            + "JOIN persona p ON m.id_persona = p.id_persona "
            + "JOIN especialidad e ON m.id_especialidad = e.id_especialidad ";

    public List<Medico> listarTodos() throws SQLException {
        return consultar(SELECT_BASE + "ORDER BY p.apellidos, p.nombres", null);
    }

    public List<Medico> listarActivos() throws SQLException {
        return consultar(SELECT_BASE + "WHERE m.activo = 1 ORDER BY e.nombre, p.apellidos", null);
    }

    public List<Medico> listarPorEspecialidad(int idEspecialidad) throws SQLException {
        return consultar(SELECT_BASE + "WHERE m.id_especialidad = ? AND m.activo = 1 ORDER BY p.apellidos", idEspecialidad);
    }

    public Medico buscarPorId(int idPersona) throws SQLException {
        List<Medico> list = consultar(SELECT_BASE + "WHERE m.id_persona = ?", idPersona);
        return list.isEmpty() ? null : list.get(0);
    }

    public int insertar(Medico med) throws SQLException {
        ConexionBD bd = ConexionBD.getInstancia();
        Connection conn = bd.getConexion();
        try {
            bd.iniciarTransaccion();
            String sqlPersona = "INSERT INTO persona "
                    + "(documento_identidad, nombres, apellidos, fecha_nacimiento, genero, telefono, email, tipo_persona) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, 'MEDICO')";
            int idPersona;
            try (PreparedStatement ps = conn.prepareStatement(sqlPersona, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, med.getDocumentoIdentidad());
                ps.setString(2, med.getNombres());
                ps.setString(3, med.getApellidos());
                if (med.getFechaNacimiento() != null) ps.setDate(4, Date.valueOf(med.getFechaNacimiento()));
                else ps.setNull(4, Types.DATE);
                ps.setString(5, med.getGenero());
                ps.setString(6, med.getTelefono());
                ps.setString(7, med.getEmail());
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (!rs.next()) throw new SQLException("No se generó id_persona para el médico.");
                    idPersona = rs.getInt(1);
                }
            }

            String sqlMed = "INSERT INTO medico "
                    + "(id_persona, matricula_profesional, consultorio, id_especialidad, activo) "
                    + "VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlMed)) {
                ps.setInt(1, idPersona);
                ps.setString(2, med.getMatriculaProfesional());
                ps.setString(3, med.getConsultorio());
                ps.setInt(4, med.getIdEspecialidad());
                ps.setBoolean(5, med.isActivo());
                ps.executeUpdate();
            }

            bd.commit();
            med.setIdPersona(idPersona);
            AuditoriaHelper.registrar("medico", "INSERT", idPersona, null,
                    "Nuevo médico: " + med.getNombreCompleto() + " [" + med.getMatriculaProfesional() + "]");
            return idPersona;
        } catch (SQLException ex) {
            bd.rollback();
            throw ex;
        }
    }

    public void actualizar(Medico med) throws SQLException {
        ConexionBD bd = ConexionBD.getInstancia();
        Connection conn = bd.getConexion();
        try {
            bd.iniciarTransaccion();
            String sqlPersona = "UPDATE persona SET documento_identidad=?, nombres=?, apellidos=?, "
                    + "fecha_nacimiento=?, genero=?, telefono=?, email=? WHERE id_persona=?";
            try (PreparedStatement ps = conn.prepareStatement(sqlPersona)) {
                ps.setString(1, med.getDocumentoIdentidad());
                ps.setString(2, med.getNombres());
                ps.setString(3, med.getApellidos());
                if (med.getFechaNacimiento() != null) ps.setDate(4, Date.valueOf(med.getFechaNacimiento()));
                else ps.setNull(4, Types.DATE);
                ps.setString(5, med.getGenero());
                ps.setString(6, med.getTelefono());
                ps.setString(7, med.getEmail());
                ps.setInt(8, med.getIdPersona());
                ps.executeUpdate();
            }

            String sqlMed = "UPDATE medico SET matricula_profesional=?, consultorio=?, "
                    + "id_especialidad=?, activo=? WHERE id_persona=?";
            try (PreparedStatement ps = conn.prepareStatement(sqlMed)) {
                ps.setString(1, med.getMatriculaProfesional());
                ps.setString(2, med.getConsultorio());
                ps.setInt(3, med.getIdEspecialidad());
                ps.setBoolean(4, med.isActivo());
                ps.setInt(5, med.getIdPersona());
                ps.executeUpdate();
            }

            bd.commit();
            AuditoriaHelper.registrar("medico", "UPDATE", med.getIdPersona(), null,
                    "Actualizado médico: " + med.getNombreCompleto());
        } catch (SQLException ex) {
            bd.rollback();
            throw ex;
        }
    }

    public void cambiarEstado(int idPersona, boolean activo) throws SQLException {
        String sql = "UPDATE medico SET activo = ? WHERE id_persona = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, activo);
            ps.setInt(2, idPersona);
            ps.executeUpdate();
        }
        AuditoriaHelper.registrar("medico", "UPDATE", idPersona,
                "activo=" + (!activo), "activo=" + activo);
    }

    // ── Horarios de Atención (Composición Medico 1 *-- 1..* HorarioAtencion) ──
    public List<HorarioAtencion> listarHorariosPorMedico(int idMedico) throws SQLException {
        String sql = "SELECT id_horario, id_medico, dia_semana, hora_inicio, hora_fin, duracion_cita_min, activo "
                + "FROM horario_atencion WHERE id_medico = ? AND activo = 1 "
                + "ORDER BY FIELD(dia_semana,'LUNES','MARTES','MIERCOLES','JUEVES','VIERNES','SABADO'), hora_inicio";
        List<HorarioAtencion> lista = new ArrayList<>();
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMedico);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new HorarioAtencion(
                            rs.getInt("id_horario"),
                            rs.getInt("id_medico"),
                            rs.getString("dia_semana"),
                            rs.getTime("hora_inicio").toLocalTime(),
                            rs.getTime("hora_fin").toLocalTime(),
                            rs.getInt("duracion_cita_min"),
                            rs.getBoolean("activo")
                    ));
                }
            }
        }
        return lista;
    }

    public int insertarHorario(HorarioAtencion h) throws SQLException {
        String sql = "INSERT INTO horario_atencion (id_medico, dia_semana, hora_inicio, hora_fin, duracion_cita_min, activo) "
                + "VALUES (?, ?, ?, ?, ?, 1)";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, h.getIdMedico());
            ps.setString(2, h.getDiaSemana());
            ps.setTime(3, Time.valueOf(h.getHoraInicio()));
            ps.setTime(4, Time.valueOf(h.getHoraFin()));
            ps.setInt(5, h.getDuracionCitaMin());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    h.setIdHorario(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public void eliminarHorario(int idHorario) throws SQLException {
        String sql = "UPDATE horario_atencion SET activo = 0 WHERE id_horario = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idHorario);
            ps.executeUpdate();
        }
    }

    private List<Medico> consultar(String sql, Object param) throws SQLException {
        List<Medico> lista = new ArrayList<>();
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param != null) ps.setObject(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        }
        return lista;
    }

    private Medico mapear(ResultSet rs) throws SQLException {
        Date fn = rs.getDate("fecha_nacimiento");
        return new Medico(
                rs.getInt("id_persona"),
                rs.getString("documento_identidad"),
                rs.getString("nombres"),
                rs.getString("apellidos"),
                rs.getString("telefono"),
                rs.getString("email"),
                fn != null ? fn.toLocalDate() : null,
                rs.getString("genero"),
                rs.getString("matricula_profesional"),
                rs.getString("consultorio"),
                rs.getInt("id_especialidad"),
                rs.getString("nombre_especialidad"),
                rs.getBoolean("activo")
        );
    }
}
