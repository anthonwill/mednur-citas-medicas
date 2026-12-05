package com.mednur.model;

import com.mednur.model.enums.MetodoPago;
import java.time.LocalDateTime;

/**
 * Pago — Diagrama UML MEDNUR (Capa de Contabilidad).
 * Relación: CuentaPorCobrar 1 *-- 0..* Pago.
 */
public class Pago {
    private int          idPago;
    private int          idCuenta;
    private double       montoPagado;
    private MetodoPago   metodoPago;
    private LocalDateTime fechaPago;
    private String       numeroComprobante;
    private Integer      registradoPor;

    // Campos UI
    private String nombreMetodoPago;

    public Pago() {}

    public Pago(int idPago, int idCuenta, double montoPagado, MetodoPago metodoPago,
                LocalDateTime fechaPago, String numeroComprobante) {
        this.idPago            = idPago;
        this.idCuenta          = idCuenta;
        this.montoPagado       = montoPagado;
        this.metodoPago        = metodoPago;
        this.fechaPago         = fechaPago;
        this.numeroComprobante = numeroComprobante;
    }

    /** Método del diagrama UML: generarRecibo() */
    public String generarRecibo() {
        return "RECIBO DE PAGO\n" +
               "Comprobante: " + numeroComprobante + "\n" +
               "Monto: Bs " + String.format("%.2f", montoPagado) + "\n" +
               "Método: " + metodoPago + "\n" +
               "Fecha: " + fechaPago;
    }

    public int          getIdPago()                   { return idPago; }
    public void         setIdPago(int v)              { this.idPago = v; }
    public int          getIdCuenta()                 { return idCuenta; }
    public void         setIdCuenta(int v)            { this.idCuenta = v; }
    public double       getMontoPagado()              { return montoPagado; }
    public void         setMontoPagado(double v)      { this.montoPagado = v; }
    public MetodoPago   getMetodoPago()               { return metodoPago; }
    public void         setMetodoPago(MetodoPago v)   { this.metodoPago = v; }
    public LocalDateTime getFechaPago()               { return fechaPago; }
    public void         setFechaPago(LocalDateTime v) { this.fechaPago = v; }
    public String       getNumeroComprobante()        { return numeroComprobante; }
    public void         setNumeroComprobante(String v){ this.numeroComprobante = v; }
    public Integer      getRegistradoPor()            { return registradoPor; }
    public void         setRegistradoPor(Integer v)   { this.registradoPor = v; }
    public String       getNombreMetodoPago()         { return nombreMetodoPago; }
    public void         setNombreMetodoPago(String v) { this.nombreMetodoPago = v; }
}
