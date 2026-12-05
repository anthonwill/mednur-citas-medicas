package com.mednur.model;

import java.time.LocalDate;
import java.time.Period;

/**
 * Persona — Clase abstracta del diagrama UML MEDNUR.
 * Superclase de Paciente y Medico.
 * Atributos según diagrama: documento_identidad, nombres, apellidos,
 * telefono, email, fecha_nacimiento, genero.
 */
public abstract class Persona {
    protected int    idPersona;
    protected String documentoIdentidad;
    protected String nombres;
    protected String apellidos;
    protected String telefono;
    protected String email;
    protected LocalDate fechaNacimiento;
    protected String genero; // M, F, O

    public Persona() {}

    public Persona(int idPersona, String documentoIdentidad, String nombres,
                   String apellidos, String telefono, String email,
                   LocalDate fechaNacimiento, String genero) {
        this.idPersona          = idPersona;
        this.documentoIdentidad = documentoIdentidad;
        this.nombres            = nombres;
        this.apellidos          = apellidos;
        this.telefono           = telefono;
        this.email              = email;
        this.fechaNacimiento    = fechaNacimiento;
        this.genero             = genero;
    }

    /** Método del diagrama UML: getNombreCompleto() */
    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }

    /** Método del diagrama UML: calcularEdad() */
    public int calcularEdad() {
        if (fechaNacimiento == null) return 0;
        return Period.between(fechaNacimiento, LocalDate.now()).getYears();
    }

    // Getters y Setters
    public int getIdPersona()             { return idPersona; }
    public void setIdPersona(int v)       { this.idPersona = v; }
    public String getDocumentoIdentidad() { return documentoIdentidad; }
    public void setDocumentoIdentidad(String v) { this.documentoIdentidad = v; }
    public String getNombres()            { return nombres; }
    public void setNombres(String v)      { this.nombres = v; }
    public String getApellidos()          { return apellidos; }
    public void setApellidos(String v)    { this.apellidos = v; }
    public String getTelefono()           { return telefono; }
    public void setTelefono(String v)     { this.telefono = v; }
    public String getEmail()              { return email; }
    public void setEmail(String v)        { this.email = v; }
    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate v) { this.fechaNacimiento = v; }
    public String getGenero()             { return genero; }
    public void setGenero(String v)       { this.genero = v; }

    @Override
    public String toString() {
        return getNombreCompleto() + " [CI: " + documentoIdentidad + "]";
    }
}
