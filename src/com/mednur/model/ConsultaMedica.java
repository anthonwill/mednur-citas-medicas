package com.mednur.model;

import java.time.LocalDateTime;

/**
 * ConsultaMedica — Diagrama UML MEDNUR.
 * Atributos: id_consulta, fecha_atencion, sintomas, diagnostico,
 *            tratamiento_recetado, observaciones.
 * Relación: Cita 1→0..1 ConsultaMedica.
 */
public class ConsultaMedica {
    private int           idConsulta;
    private int           idCita;
    private int           idHistoriaClinica;
    private LocalDateTime fechaAtencion;
    private String        sintomas;
    private String        diagnostico;
    private String        tratamientoRecetado;
    private String        observaciones;

    // Campos para UI
    private String nombrePaciente;
    private String nombreMedico;

    public ConsultaMedica() {}

    public ConsultaMedica(int idConsulta, int idCita, int idHistoriaClinica,
                           LocalDateTime fechaAtencion, String sintomas, String diagnostico,
                           String tratamientoRecetado, String observaciones) {
        this.idConsulta          = idConsulta;
        this.idCita              = idCita;
        this.idHistoriaClinica   = idHistoriaClinica;
        this.fechaAtencion       = fechaAtencion;
        this.sintomas            = sintomas;
        this.diagnostico         = diagnostico;
        this.tratamientoRecetado = tratamientoRecetado;
        this.observaciones       = observaciones;
    }

    /** Método del diagrama UML: emitirReceta() */
    public String emitirReceta() {
        return "RECETA MÉDICA\n" +
               "Fecha: " + fechaAtencion + "\n" +
               "Diagnóstico: " + diagnostico + "\n" +
               "Tratamiento: " + tratamientoRecetado;
    }

    public int           getIdConsulta()                  { return idConsulta; }
    public void          setIdConsulta(int v)             { this.idConsulta = v; }
    public int           getIdCita()                      { return idCita; }
    public void          setIdCita(int v)                 { this.idCita = v; }
    public int           getIdHistoriaClinica()           { return idHistoriaClinica; }
    public void          setIdHistoriaClinica(int v)      { this.idHistoriaClinica = v; }
    public LocalDateTime getFechaAtencion()               { return fechaAtencion; }
    public void          setFechaAtencion(LocalDateTime v){ this.fechaAtencion = v; }
    public String        getSintomas()                    { return sintomas; }
    public void          setSintomas(String v)            { this.sintomas = v; }
    public String        getDiagnostico()                 { return diagnostico; }
    public void          setDiagnostico(String v)         { this.diagnostico = v; }
    public String        getTratamientoRecetado()         { return tratamientoRecetado; }
    public void          setTratamientoRecetado(String v) { this.tratamientoRecetado = v; }
    public String        getObservaciones()               { return observaciones; }
    public void          setObservaciones(String v)       { this.observaciones = v; }
    public String        getNombrePaciente()              { return nombrePaciente; }
    public void          setNombrePaciente(String v)      { this.nombrePaciente = v; }
    public String        getNombreMedico()                { return nombreMedico; }
    public void          setNombreMedico(String v)        { this.nombreMedico = v; }
}
