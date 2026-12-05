package com.mednur.dao;

import com.mednur.model.Usuario;
import com.mednur.model.enums.RolUsuario;
import com.mednur.util.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * UsuarioDAO — Acceso a datos para usuario y rol_usuario.
 */
public class UsuarioDAO {

    public Usuario buscarPorUsername(String username) throws SQLException {
        String sql = "SELECT u.id_usuario, u.username, u.password_hash, u.salt, "
                + "r.nombre AS rol_nombre, u.id_persona, u.activo, u.ultimo_acceso, u.created_at "
                + "FROM usuario u "
                + "JOIN rol_usuario r ON u.id_rol = r.id_rol "
                + "WHERE u.username = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    public List<Usuario> listarTodos() throws SQLException {
        String sql = "SELECT u.id_usuario, u.username, u.password_hash, u.salt, "
                + "r.nombre AS rol_nombre, u.id_persona, u.activo, u.ultimo_acceso, u.created_at "
                + "FROM usuario u "
                + "JOIN rol_usuario r ON u.id_rol = r.id_rol "
                + "ORDER BY u.id_usuario";
        List<Usuario> lista = new ArrayList<>();
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    public int insertar(Usuario u) throws SQLException {
        String sql = "INSERT INTO usuario (username, password_hash, salt, id_rol, id_persona, activo) "
                + "VALUES (?, ?, ?, (SELECT id_rol FROM rol_usuario WHERE nombre = ?), ?, ?)";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPasswordHash());
            ps.setString(3, u.getSalt());
            ps.setString(4, u.getRol().name());
            if (u.getIdPersona() != null) ps.setInt(5, u.getIdPersona());
            else ps.setNull(5, Types.INTEGER);
            ps.setBoolean(6, u.isActivo());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    u.setIdUsuario(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public void actualizarUltimoAcceso(int idUsuario) throws SQLException {
        String sql = "UPDATE usuario SET ultimo_acceso = NOW() WHERE id_usuario = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.executeUpdate();
        }
    }

    public void actualizarPassword(int idUsuario, String passwordHash, String salt) throws SQLException {
        String sql = "UPDATE usuario SET password_hash = ?, salt = ? WHERE id_usuario = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, passwordHash);
            ps.setString(2, salt);
            ps.setInt(3, idUsuario);
            ps.executeUpdate();
        }
    }

    public void cambiarEstado(int idUsuario, boolean activo) throws SQLException {
        String sql = "UPDATE usuario SET activo = ? WHERE id_usuario = ?";
        Connection conn = ConexionBD.getInstancia().getConexion();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, activo);
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setIdUsuario(rs.getInt("id_usuario"));
        u.setUsername(rs.getString("username"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setSalt(rs.getString("salt"));
        u.setRol(RolUsuario.fromString(rs.getString("rol_nombre")));
        int idP = rs.getInt("id_persona");
        u.setIdPersona(rs.wasNull() ? null : idP);
        u.setActivo(rs.getBoolean("activo"));
        Timestamp ua = rs.getTimestamp("ultimo_acceso");
        if (ua != null) u.setUltimoAcceso(ua.toLocalDateTime());
        Timestamp ca = rs.getTimestamp("created_at");
        if (ca != null) u.setCreatedAt(ca.toLocalDateTime());
        return u;
    }
}
