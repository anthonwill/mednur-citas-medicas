package com.mednur.model;

/**
 * CatalogoCosto — Diagrama UML MEDNUR (Capa de Contabilidad).
 * Atributos: id_costo, nombre_concepto, monto_base, estado.
 */
public class CatalogoCosto {
    private int     idCosto;
    private String  nombreConcepto;
    private double  montoBase;
    private String  descripcion;
    private boolean estado;

    public CatalogoCosto() {}

    public CatalogoCosto(int idCosto, String nombreConcepto, double montoBase,
                          String descripcion, boolean estado) {
        this.idCosto       = idCosto;
        this.nombreConcepto = nombreConcepto;
        this.montoBase     = montoBase;
        this.descripcion   = descripcion;
        this.estado        = estado;
    }

    /** Método del diagrama UML: obtenerTarifa() */
    public double obtenerTarifa() { return montoBase; }

    public int     getIdCosto()              { return idCosto; }
    public void    setIdCosto(int v)         { this.idCosto = v; }
    public String  getNombreConcepto()       { return nombreConcepto; }
    public void    setNombreConcepto(String v){ this.nombreConcepto = v; }
    public double  getMontoBase()            { return montoBase; }
    public void    setMontoBase(double v)    { this.montoBase = v; }
    public String  getDescripcion()          { return descripcion; }
    public void    setDescripcion(String v)  { this.descripcion = v; }
    public boolean isEstado()               { return estado; }
    public void    setEstado(boolean v)     { this.estado = v; }

    @Override public String toString() { return nombreConcepto + " — Bs " + montoBase; }
}
