package com.mednur.service;

import com.mednur.dao.UsuarioDAO;
import com.mednur.model.Usuario;
import com.mednur.model.enums.RolUsuario;
import com.mednur.util.AuditoriaHelper;
import com.mednur.util.PasswordUtils;
import com.mednur.util.SessionManager;

import java.sql.SQLException;
import java.util.List;

/**
 * AutenticacionService — Controla login con SHA-256 + salt, roles y auditoría de acceso.
 */
public class AutenticacionService {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public Usuario autenticar(String username, String password) throws SQLException {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            return null;
        }
        Usuario usuario = usuarioDAO.buscarPorUsername(username.trim());
        if (usuario == null || !usuario.isActivo()) {
            return null;
        }
        boolean valido = PasswordUtils.verificarPassword(password, usuario.getSalt(), usuario.getPasswordHash());
        if (!valido) {
            return null;
        }
        usuarioDAO.actualizarUltimoAcceso(usuario.getIdUsuario());
        SessionManager.getInstancia().iniciarSesion(usuario);
        AuditoriaHelper.login(usuario.getUsername());
        return usuario;
    }

    public void cerrarSesion() {
        if (SessionManager.getInstancia().estaAutenticado()) {
            AuditoriaHelper.registrar("usuario", "LOGOUT",
                    SessionManager.getInstancia().getIdUsuario(), null, "Cierre de sesión");
            SessionManager.getInstancia().cerrarSesion();
        }
    }

    public void cambiarPassword(int idUsuario, String nuevaPassword) throws SQLException {
        if (nuevaPassword == null || nuevaPassword.length() < 6) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 6 caracteres.");
        }
        String[] hashSalt = PasswordUtils.generarHashConSalt(nuevaPassword);
        usuarioDAO.actualizarPassword(idUsuario, hashSalt[0], hashSalt[1]);
        AuditoriaHelper.registrar("usuario", "UPDATE", idUsuario, null, "Cambio de contraseña");
    }

    public Usuario crearUsuario(String username, String password, RolUsuario rol, Integer idPersona) throws SQLException {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("El nombre de usuario es obligatorio.");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 6 caracteres.");
        }
        String[] hashSalt = PasswordUtils.generarHashConSalt(password);
        Usuario u = new Usuario(0, username.trim(), hashSalt[0], hashSalt[1], rol, true);
        u.setIdPersona(idPersona);
        usuarioDAO.insertar(u);
        AuditoriaHelper.registrar("usuario", "INSERT", u.getIdUsuario(), null,
                "Usuario creado: " + u.getUsername() + " [" + rol + "]");
        return u;
    }

    public List<Usuario> listarUsuarios() throws SQLException {
        return usuarioDAO.listarTodos();
    }

    public void cambiarEstadoUsuario(int idUsuario, boolean activo) throws SQLException {
        usuarioDAO.cambiarEstado(idUsuario, activo);
        AuditoriaHelper.registrar("usuario", "UPDATE", idUsuario,
                "activo=" + (!activo), "activo=" + activo);
    }
}
