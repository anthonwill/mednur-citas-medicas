package com.mednur.model;

import com.mednur.model.enums.RolUsuario;
import java.time.LocalDateTime;

/**
 * Usuario — Diagrama UML MEDNUR (Capa de Seguridad y Auditoría).
 * Atributos: id_usuario, username, password_hash, rol, activo.
 */
public class Usuario {
    private int          idUsuario;
    private String       username;
    private String       passwordHash;
    private String       salt;
    private RolUsuario   rol;
    private Integer      idPersona;
    private boolean      activo;
    private LocalDateTime ultimoAcceso;
    private LocalDateTime createdAt;

    public Usuario() {}

    public Usuario(int idUsuario, String username, String passwordHash,
                   String salt, RolUsuario rol, boolean activo) {
        this.idUsuario    = idUsuario;
        this.username     = username;
        this.passwordHash = passwordHash;
        this.salt         = salt;
        this.rol          = rol;
        this.activo       = activo;
    }

    /** Método del diagrama UML: autenticar(password) — lógica en AutenticacionService */
    public boolean autenticar(String password) { return false; }

    /** Método del diagrama UML: cambiarPassword(nuevoPassword) */
    public void cambiarPassword(String nuevoPasswordHash) {
        this.passwordHash = nuevoPasswordHash;
    }

    public int          getIdUsuario()              { return idUsuario; }
    public void         setIdUsuario(int v)         { this.idUsuario = v; }
    public String       getUsername()               { return username; }
    public void         setUsername(String v)       { this.username = v; }
    public String       getPasswordHash()           { return passwordHash; }
    public void         setPasswordHash(String v)   { this.passwordHash = v; }
    public String       getSalt()                   { return salt; }
    public void         setSalt(String v)           { this.salt = v; }
    public RolUsuario   getRol()                    { return rol; }
    public void         setRol(RolUsuario v)        { this.rol = v; }
    public Integer      getIdPersona()              { return idPersona; }
    public void         setIdPersona(Integer v)     { this.idPersona = v; }
    public boolean      isActivo()                  { return activo; }
    public void         setActivo(boolean v)        { this.activo = v; }
    public LocalDateTime getUltimoAcceso()          { return ultimoAcceso; }
    public void         setUltimoAcceso(LocalDateTime v){ this.ultimoAcceso = v; }
    public LocalDateTime getCreatedAt()             { return createdAt; }
    public void         setCreatedAt(LocalDateTime v){ this.createdAt = v; }

    @Override public String toString() { return username + " [" + rol + "]"; }
}
