package com.mednur.model.enums;

/** EstadoCita — Enum del diagrama UML MEDNUR */
public enum EstadoCita {
    PROGRAMADA,
    CONFIRMADA,
    ATENDIDA,
    CANCELADA,
    NO_ASISTIO;

    public static EstadoCita fromString(String s) {
        for (EstadoCita e : values()) {
            if (e.name().equalsIgnoreCase(s)) return e;
        }
        throw new IllegalArgumentException("EstadoCita desconocido: " + s);
    }
}
