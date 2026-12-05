package com.mednur.model;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Medico — Extiende Persona.
 * Atributos propios del diagrama UML: matricula_profesional, consultorio.
 * Asociación N→1 con Especialidad.
 */
public class Medico extends Persona {
    private String      matriculaProfesional;
    private String      consultorio;
    private int         idEspecialidad;
    private String      nombreEspecialidad; // campo desnormalizado para UI
    private boolean     activo;

    public Medico() {}

    public Medico(int idPersona, String documentoIdentidad, String nombres, String apellidos,
                  String telefono, String email, LocalDate fechaNacimiento, String genero,
                  String matriculaProfesional, String consultorio,
                  int idEspecialidad, String nombreEspecialidad, boolean activo) {
        super(idPersona, documentoIdentidad, nombres, apellidos, telefono, email, fechaNacimiento, genero);
        this.matriculaProfesional = matriculaProfesional;
        this.consultorio          = consultorio;
        this.idEspecialidad       = idEspecialidad;
        this.nombreEspecialidad   = nombreEspecialidad;
        this.activo               = activo;
    }

    /**
     * Método del diagrama UML: consultarDisponibilidad(fecha, hora)
     * Implementación real delegada al CitaService.
     */
    public boolean consultarDisponibilidad(LocalDate fecha, LocalTime hora) {
        return true; // lógica real en CitaService
    }

    // Getters y Setters
    public String getMatriculaProfesional()         { return matriculaProfesional; }
    public void setMatriculaProfesional(String v)   { this.matriculaProfesional = v; }
    public String getConsultorio()                  { return consultorio; }
    public void setConsultorio(String v)            { this.consultorio = v; }
    public int getIdEspecialidad()                  { return idEspecialidad; }
    public void setIdEspecialidad(int v)            { this.idEspecialidad = v; }
    public String getNombreEspecialidad()           { return nombreEspecialidad; }
    public void setNombreEspecialidad(String v)     { this.nombreEspecialidad = v; }
    public boolean isActivo()                       { return activo; }
    public void setActivo(boolean v)                { this.activo = v; }

    @Override
    public String toString() {
        return "Dr./Dra. " + getNombreCompleto() + " — " + nombreEspecialidad;
    }
}
