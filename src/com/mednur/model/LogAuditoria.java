package com.mednur.model;

import java.time.LocalDateTime;

/**
 * LogAuditoria — Diagrama UML MEDNUR (Capa de Seguridad y Auditoría).
 * Atributos: id_log, tabla_afectada, operacion, usuario_responsable,
 *            fecha_hora, datos_anteriores, datos_nuevos.
 */
public class LogAuditoria {
    private int           idLog;
    private Integer       idUsuario;
    private String        usuarioResponsable;
    private String        tablaAfectada;
    private String        operacion;
    private Integer       registroId;
    private String        datosAnteriores;
    private String        datosNuevos;
    private String        ipCliente;
    private LocalDateTime fechaHora;

    public LogAuditoria() {}

    public LogAuditoria(String tablaAfectada, String operacion,
                        String usuarioResponsable, Integer registroId,
                        String datosAnteriores, String datosNuevos) {
        this.tablaAfectada      = tablaAfectada;
        this.operacion          = operacion;
        this.usuarioResponsable = usuarioResponsable;
        this.registroId         = registroId;
        this.datosAnteriores    = datosAnteriores;
        this.datosNuevos        = datosNuevos;
        this.fechaHora          = LocalDateTime.now();
    }

    /** Método del diagrama UML: registrarLog() — delegado al AuditoriaDAO */
    public void registrarLog() { /* implementado en AuditoriaDAO */ }

    public int           getIdLog()                   { return idLog; }
    public void          setIdLog(int v)              { this.idLog = v; }
    public Integer       getIdUsuario()               { return idUsuario; }
    public void          setIdUsuario(Integer v)      { this.idUsuario = v; }
    public String        getUsuarioResponsable()      { return usuarioResponsable; }
    public void          setUsuarioResponsable(String v){ this.usuarioResponsable = v; }
    public String        getTablaAfectada()           { return tablaAfectada; }
    public void          setTablaAfectada(String v)   { this.tablaAfectada = v; }
    public String        getOperacion()               { return operacion; }
    public void          setOperacion(String v)       { this.operacion = v; }
    public Integer       getRegistroId()              { return registroId; }
    public void          setRegistroId(Integer v)     { this.registroId = v; }
    public String        getDatosAnteriores()         { return datosAnteriores; }
    public void          setDatosAnteriores(String v) { this.datosAnteriores = v; }
    public String        getDatosNuevos()             { return datosNuevos; }
    public void          setDatosNuevos(String v)     { this.datosNuevos = v; }
    public String        getIpCliente()               { return ipCliente; }
    public void          setIpCliente(String v)       { this.ipCliente = v; }
    public LocalDateTime getFechaHora()               { return fechaHora; }
    public void          setFechaHora(LocalDateTime v){ this.fechaHora = v; }
}
