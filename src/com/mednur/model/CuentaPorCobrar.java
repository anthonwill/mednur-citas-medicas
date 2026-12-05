package com.mednur.model;

import com.mednur.model.enums.EstadoCuenta;
import java.time.LocalDateTime;

/**
 * CuentaPorCobrar — Diagrama UML MEDNUR (Capa de Contabilidad).
 * Relaciones: Cita 1→1 CuentaPorCobrar, CatalogoCosto 1→0..* CuentaPorCobrar,
 *             Paciente 1→0..* CuentaPorCobrar.
 */
public class CuentaPorCobrar {
    private int           idCuenta;
    private int           idCita;
    private int           idCosto;
    private int           idPaciente;
    private double        montoTotal;
    private double        saldoPendiente;
    private EstadoCuenta  estadoPago;
    private LocalDateTime fechaEmision;

    // Campos UI
    private String nombrePaciente;
    private String nombreConcepto;
    private String nombreEstado;

    public CuentaPorCobrar() {}

    public CuentaPorCobrar(int idCuenta, int idCita, int idCosto, int idPaciente,
                            double montoTotal, double saldoPendiente,
                            EstadoCuenta estadoPago, LocalDateTime fechaEmision) {
        this.idCuenta      = idCuenta;
        this.idCita        = idCita;
        this.idCosto       = idCosto;
        this.idPaciente    = idPaciente;
        this.montoTotal    = montoTotal;
        this.saldoPendiente = saldoPendiente;
        this.estadoPago    = estadoPago;
        this.fechaEmision  = fechaEmision;
    }

    /** Método del diagrama UML: calcularSaldo() */
    public double calcularSaldo() { return saldoPendiente; }

    /** Método del diagrama UML: registrarCobro(monto) */
    public boolean registrarCobro(double monto) {
        if (monto <= 0 || monto > saldoPendiente) return false;
        saldoPendiente -= monto;
        if (saldoPendiente <= 0) {
            estadoPago = EstadoCuenta.PAGADO;
        } else {
            estadoPago = EstadoCuenta.PAGADO_PARCIAL;
        }
        return true;
    }

    public int          getIdCuenta()              { return idCuenta; }
    public void         setIdCuenta(int v)         { this.idCuenta = v; }
    public int          getIdCita()                { return idCita; }
    public void         setIdCita(int v)           { this.idCita = v; }
    public int          getIdCosto()               { return idCosto; }
    public void         setIdCosto(int v)          { this.idCosto = v; }
    public int          getIdPaciente()            { return idPaciente; }
    public void         setIdPaciente(int v)       { this.idPaciente = v; }
    public double       getMontoTotal()            { return montoTotal; }
    public void         setMontoTotal(double v)    { this.montoTotal = v; }
    public double       getSaldoPendiente()        { return saldoPendiente; }
    public void         setSaldoPendiente(double v){ this.saldoPendiente = v; }
    public EstadoCuenta getEstadoPago()            { return estadoPago; }
    public void         setEstadoPago(EstadoCuenta v){ this.estadoPago = v; }
    public LocalDateTime getFechaEmision()         { return fechaEmision; }
    public void         setFechaEmision(LocalDateTime v){ this.fechaEmision = v; }
    public String       getNombrePaciente()        { return nombrePaciente; }
    public void         setNombrePaciente(String v){ this.nombrePaciente = v; }
    public String       getNombreConcepto()        { return nombreConcepto; }
    public void         setNombreConcepto(String v){ this.nombreConcepto = v; }
    public String       getNombreEstado()          { return nombreEstado; }
    public void         setNombreEstado(String v)  { this.nombreEstado = v; }
}
