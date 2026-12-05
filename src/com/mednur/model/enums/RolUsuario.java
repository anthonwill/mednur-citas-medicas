package com.mednur.model.enums;

/** RolUsuario — Enum del diagrama UML MEDNUR (Capa de Seguridad y Auditoría) */
public enum RolUsuario {
    ADMINISTRADOR,
    RECEPCION,
    MEDICO;

    public static RolUsuario fromString(String nombre) {
        for (RolUsuario r : values()) {
            if (r.name().equalsIgnoreCase(nombre)) return r;
        }
        throw new IllegalArgumentException("Rol desconocido: " + nombre);
    }
}
