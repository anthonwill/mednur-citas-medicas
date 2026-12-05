package com.mednur.dao;

import com.mednur.model.Cita;
import com.mednur.model.enums.EstadoCita;
import com.mednur.util.ConexionBD;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * CitaDAO — Acceso a datos para la entidad central cita.
 */
public class CitaDAO {

    private static final String SELECT_BASE =
            "SELECT c.id_cita, c.id_paciente, c.id_medico, c.id_horario, ec.nombre AS estado_nombre, "
            + "c.fecha_cita, c.hora_cita, c.motivo_consulta, c.fecha_registro, c.registrado_por, "
            + "CONCAT(pp.nombres, ' ', pp.apellidos) AS paciente_nombre, pp.documento_identidad AS paciente_ci, "
            + "CONCAT(pm.nombres, ' ', pm.apellidos) AS medico_nombre, e.nombre AS especialidad, m.consultorio "
            + "FROM cita c "
            + "JOIN paciente pa ON c.id_paciente = pa.id_persona "
            + "JOIN persona pp  ON pa.id_persona = pp.id_persona "
            + "JOIN medico m    ON c.id_medico   = m.id_persona "
            + "JOIN persona pm  ON m.id_persona  = pm.id_persona "
            + "JOIN especialidad e ON m.id_especialidad = e.id_especialidad "
            + "JOIN estado_cita ec ON c.id_estado = ec.id_estado ";

    public List<Cita> listarTodas() throws SQLException {
        return listarPorFiltros(null);
    }

    public Cita buscarPorId(int idCita) throws SQLException {
        String sql = SELECT_BASE + "WHERE c.id_cita = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCita);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    public List<Cita> listarPorPaciente(int idPaciente) throws SQLException {
        String sql = SELECT_BASE + "WHERE c.id_paciente = ? ORDER BY c.fecha_cita DESC, c.hora_cita DESC";
        List<Cita> lista = new ArrayList<>();
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPaciente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public List<Cita> listarPorFiltros(Map<String, Object> filtros) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append("WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (filtros != null) {
            if (filtros.get("estado") != null && !filtros.get("estado").toString().isBlank()
                    && !"TODOS".equalsIgnoreCase(filtros.get("estado").toString())) {
                sql.append(" AND ec.nombre = ?");
                params.add(filtros.get("estado").toString());
            }
            if (filtros.get("idMedico") != null) {
                sql.append(" AND c.id_medico = ?");
                params.add(filtros.get("idMedico"));
            }
            if (filtros.get("idPaciente") != null) {
                sql.append(" AND c.id_paciente = ?");
                params.add(filtros.get("idPaciente"));
            }
            if (filtros.get("idEspecialidad") != null) {
                sql.append(" AND m.id_especialidad = ?");
                params.add(filtros.get("idEspecialidad"));
            }
            if (filtros.get("fechaDesde") != null) {
                sql.append(" AND c.fecha_cita >= ?");
                params.add(Date.valueOf(filtros.get("fechaDesde").toString()));
            }
            if (filtros.get("fechaHasta") != null) {
                sql.append(" AND c.fecha_cita <= ?");
                params.add(Date.valueOf(filtros.get("fechaHasta").toString()));
            }
            if (filtros.get("texto") != null && !filtros.get("texto").toString().isBlank()) {
                sql.append(" AND (CONCAT(pp.nombres,' ',pp.apellidos) LIKE ? OR pp.documento_identidad LIKE ? "
                        + "OR CONCAT(pm.nombres,' ',pm.apellidos) LIKE ? OR c.motivo_consulta LIKE ?)");
                String like = "%" + filtros.get("texto").toString().trim() + "%";
                params.add(like);
                params.add(like);
                params.add(like);
                params.add(like);
            }
        }

        sql.append(" ORDER BY c.fecha_cita DESC, c.hora_cita DESC");

        List<Cita> lista = new ArrayList<>();
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public boolean existeSolapamiento(int idMedico, LocalDate fecha, LocalTime hora, Integer excluirIdCita) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM cita c "
                + "JOIN estado_cita ec ON c.id_estado = ec.id_estado "
                + "WHERE c.id_medico = ? AND c.fecha_cita = ? AND c.hora_cita = ? "
                + "AND ec.nombre NOT IN ('CANCELADA', 'NO_ASISTIO')");
        if (excluirIdCita != null) {
            sql.append(" AND c.id_cita <> ?");
        }
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setInt(1, idMedico);
            ps.setDate(2, Date.valueOf(fecha));
            ps.setTime(3, Time.valueOf(hora));
            if (excluirIdCita != null) ps.setInt(4, excluirIdCita);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public int obtenerIdEstado(EstadoCita estado) throws SQLException {
        String sql = "SELECT id_estado FROM estado_cita WHERE nombre = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, estado.name());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        throw new SQLException("EstadoCita no encontrado en BD: " + estado);
    }

    public int insertar(Cita cita) throws SQLException {
        int idEstado = obtenerIdEstado(cita.getEstado() != null ? cita.getEstado() : EstadoCita.PROGRAMADA);
        String sql = "INSERT INTO cita (id_paciente, id_medico, id_horario, id_estado, fecha_cita, hora_cita, motivo_consulta, registrado_por) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, cita.getIdPaciente());
            ps.setInt(2, cita.getIdMedico());
            if (cita.getIdHorario() != null) ps.setInt(3, cita.getIdHorario());
            else ps.setNull(3, Types.INTEGER);
            ps.setInt(4, idEstado);
            ps.setDate(5, Date.valueOf(cita.getFecha()));
            ps.setTime(6, Time.valueOf(cita.getHora()));
            ps.setString(7, cita.getMotivoConsulta());
            if (cita.getRegistradoPor() != null && cita.getRegistradoPor() > 0) ps.setInt(8, cita.getRegistradoPor());
            else ps.setNull(8, Types.INTEGER);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    cita.setIdCita(id);
                    return id;
                }
            }
        }
        throw new SQLException("No se pudo insertar la cita.");
    }

    public void actualizarEstado(int idCita, EstadoCita nuevoEstado) throws SQLException {
        int idEstado = obtenerIdEstado(nuevoEstado);
        String sql = "UPDATE cita SET id_estado = ? WHERE id_cita = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idEstado);
            ps.setInt(2, idCita);
            ps.executeUpdate();
        }
    }

    public void actualizarEstadoYMotivo(int idCita, EstadoCita nuevoEstado, String motivo) throws SQLException {
        int idEstado = obtenerIdEstado(nuevoEstado);
        String sql = "UPDATE cita SET id_estado = ?, motivo_consulta = ? WHERE id_cita = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idEstado);
            ps.setString(2, motivo);
            ps.setInt(3, idCita);
            ps.executeUpdate();
        }
    }

    public void reprogramar(int idCita, LocalDate nuevaFecha, LocalTime nuevaHora) throws SQLException {
        int idProg = obtenerIdEstado(EstadoCita.PROGRAMADA);
        String sql = "UPDATE cita SET fecha_cita = ?, hora_cita = ?, id_estado = ? WHERE id_cita = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(nuevaFecha));
            ps.setTime(2, Time.valueOf(nuevaHora));
            ps.setInt(3, idProg);
            ps.setInt(4, idCita);
            ps.executeUpdate();
        }
    }

    private Cita mapear(ResultSet rs) throws SQLException {
        Cita c = new Cita();
        c.setIdCita(rs.getInt("id_cita"));
        c.setIdPaciente(rs.getInt("id_paciente"));
        c.setIdMedico(rs.getInt("id_medico"));
        int idH = rs.getInt("id_horario");
        c.setIdHorario(rs.wasNull() ? null : idH);
        c.setEstado(EstadoCita.fromString(rs.getString("estado_nombre")));
        c.setFecha(rs.getDate("fecha_cita").toLocalDate());
        c.setHora(rs.getTime("hora_cita").toLocalTime());
        c.setMotivoConsulta(rs.getString("motivo_consulta"));
        Timestamp fr = rs.getTimestamp("fecha_registro");
        if (fr != null) c.setFechaRegistro(fr.toLocalDateTime());
        int regPor = rs.getInt("registrado_por");
        c.setRegistradoPor(rs.wasNull() ? null : regPor);
        c.setNombrePaciente(rs.getString("paciente_nombre"));
        c.setCiPaciente(rs.getString("paciente_ci"));
        c.setNombreMedico(rs.getString("medico_nombre"));
        c.setNombreEspecialidad(rs.getString("especialidad"));
        c.setConsultorio(rs.getString("consultorio"));
        return c;
    }
}
