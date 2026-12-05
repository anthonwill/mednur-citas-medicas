package com.mednur.model;

import java.time.LocalDate;
import java.util.List;

/**
 * Paciente — Extiende Persona.
 * Atributos propios del diagrama UML MEDNUR:
 * numero_historia_clinica, direccion, contacto_emergencia.
 */
public class Paciente extends Persona {
    private String numeroHistoriaClinica;
    private String direccion;
    private String contactoEmergencia;
    private String seguroMedico;
    private boolean activo;

    public Paciente() {}

    public Paciente(int idPersona, String documentoIdentidad, String nombres, String apellidos,
                    String telefono, String email, LocalDate fechaNacimiento, String genero,
                    String numeroHistoriaClinica, String direccion,
                    String contactoEmergencia, String seguroMedico, boolean activo) {
        super(idPersona, documentoIdentidad, nombres, apellidos, telefono, email, fechaNacimiento, genero);
        this.numeroHistoriaClinica = numeroHistoriaClinica;
        this.direccion             = direccion;
        this.contactoEmergencia    = contactoEmergencia;
        this.seguroMedico          = seguroMedico;
        this.activo                = activo;
    }

    /** Método del diagrama UML: getHistorialCitas() — implementado en CitaDAO */
    public List<Cita> getHistorialCitas() { return null; } // delegado al DAO

    // Getters y Setters
    public String getNumeroHistoriaClinica()       { return numeroHistoriaClinica; }
    public void setNumeroHistoriaClinica(String v)  { this.numeroHistoriaClinica = v; }
    public String getDireccion()                   { return direccion; }
    public void setDireccion(String v)              { this.direccion = v; }
    public String getContactoEmergencia()          { return contactoEmergencia; }
    public void setContactoEmergencia(String v)     { this.contactoEmergencia = v; }
    public String getSeguroMedico()                { return seguroMedico; }
    public void setSeguroMedico(String v)           { this.seguroMedico = v; }
    public boolean isActivo()                      { return activo; }
    public void setActivo(boolean v)                { this.activo = v; }

    @Override
    public String toString() {
        return "[" + numeroHistoriaClinica + "] " + getNombreCompleto();
    }
}
