package com.mednur.dao;

import com.mednur.model.Especialidad;
import com.mednur.util.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * EspecialidadDAO — CRUD para la tabla especialidad.
 */
public class EspecialidadDAO {

    public List<Especialidad> listarTodas() throws SQLException {
        String sql = "SELECT id_especialidad, nombre, descripcion, estado FROM especialidad ORDER BY nombre";
        return ejecutarLista(sql);
    }

    public List<Especialidad> listarActivas() throws SQLException {
        String sql = "SELECT id_especialidad, nombre, descripcion, estado FROM especialidad WHERE estado = 1 ORDER BY nombre";
        return ejecutarLista(sql);
    }

    public Especialidad buscarPorId(int id) throws SQLException {
        String sql = "SELECT id_especialidad, nombre, descripcion, estado FROM especialidad WHERE id_especialidad = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    public int insertar(Especialidad e) throws SQLException {
        String sql = "INSERT INTO especialidad (nombre, descripcion, estado) VALUES (?, ?, ?)";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, e.getNombre());
            ps.setString(2, e.getDescripcion());
            ps.setBoolean(3, e.isEstado());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    e.setIdEspecialidad(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public void actualizar(Especialidad e) throws SQLException {
        String sql = "UPDATE especialidad SET nombre = ?, descripcion = ?, estado = ? WHERE id_especialidad = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.getNombre());
            ps.setString(2, e.getDescripcion());
            ps.setBoolean(3, e.isEstado());
            ps.setInt(4, e.getIdEspecialidad());
            ps.executeUpdate();
        }
    }

    private List<Especialidad> ejecutarLista(String sql) throws SQLException {
        List<Especialidad> lista = new ArrayList<>();
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    private Especialidad mapear(ResultSet rs) throws SQLException {
        return new Especialidad(
                rs.getInt("id_especialidad"),
                rs.getString("nombre"),
                rs.getString("descripcion"),
                rs.getBoolean("estado")
        );
    }
}
