package com.mednur.model.enums;

/** MetodoPago — Enum del diagrama UML MEDNUR (Capa de Contabilidad) */
public enum MetodoPago {
    EFECTIVO,
    TARJETA_DEBITO,
    TARJETA_CREDITO,
    TRANSFERENCIA,
    SEGURO_MEDICO;

    public static MetodoPago fromString(String s) {
        for (MetodoPago m : values()) {
            if (m.name().equalsIgnoreCase(s)) return m;
        }
        throw new IllegalArgumentException("MetodoPago desconocido: " + s);
    }
}
