package com.mednur.model.enums;

/** EstadoCuenta — Enum del diagrama UML MEDNUR (Capa de Contabilidad) */
public enum EstadoCuenta {
    PENDIENTE,
    PAGADO_PARCIAL,
    PAGADO,
    ANULADO;

    public static EstadoCuenta fromString(String s) {
        for (EstadoCuenta e : values()) {
            if (e.name().equalsIgnoreCase(s)) return e;
        }
        throw new IllegalArgumentException("EstadoCuenta desconocido: " + s);
    }
}
