package com.mednur.util;

import com.mednur.model.Usuario;

/**
 * SessionManager — Gestiona la sesión activa del usuario en la aplicación.
 * Patrón Singleton simple para acceso global al usuario autenticado.
 */
public class SessionManager {

    private static SessionManager instancia;
    private Usuario usuarioActivo;

    private SessionManager() {}

    public static SessionManager getInstancia() {
        if (instancia == null) {
            instancia = new SessionManager();
        }
        return instancia;
    }

    public void iniciarSesion(Usuario usuario) {
        this.usuarioActivo = usuario;
    }

    public void cerrarSesion() {
        this.usuarioActivo = null;
    }

    public Usuario getUsuarioActivo() {
        return usuarioActivo;
    }

    public boolean estaAutenticado() {
        return usuarioActivo != null;
    }

    public boolean tieneRol(com.mednur.model.enums.RolUsuario rol) {
        return estaAutenticado() && usuarioActivo.getRol() == rol;
    }

    public String getUsername() {
        return estaAutenticado() ? usuarioActivo.getUsername() : "sistema";
    }

    public int getIdUsuario() {
        return estaAutenticado() ? usuarioActivo.getIdUsuario() : -1;
    }
}
