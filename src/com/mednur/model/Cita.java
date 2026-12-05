package com.mednur.model;

import com.mednur.model.enums.EstadoCita;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Cita — Entidad central del sistema MEDNUR.
 * Diagrama UML: id_cita, fecha, hora, motivo_consulta, estado, fecha_registro.
 * Relaciones: Paciente 1→0..* Cita, Medico 1→0..* Cita, Cita 1→0..1 ConsultaMedica.
 */
public class Cita {
    private int           idCita;
    private int           idPaciente;
    private int           idMedico;
    private Integer       idHorario;
    private EstadoCita    estado;
    private LocalDate     fecha;
    private LocalTime     hora;
    private String        motivoConsulta;
    private LocalDateTime fechaRegistro;
    private Integer       registradoPor;

    // Campos desnormalizados para UI
    private String nombrePaciente;
    private String ciPaciente;
    private String nombreMedico;
    private String nombreEspecialidad;
    private String consultorio;

    public Cita() {}

    public Cita(int idCita, int idPaciente, int idMedico, Integer idHorario,
                EstadoCita estado, LocalDate fecha, LocalTime hora,
                String motivoConsulta, LocalDateTime fechaRegistro) {
        this.idCita         = idCita;
        this.idPaciente     = idPaciente;
        this.idMedico       = idMedico;
        this.idHorario      = idHorario;
        this.estado         = estado;
        this.fecha          = fecha;
        this.hora           = hora;
        this.motivoConsulta = motivoConsulta;
        this.fechaRegistro  = fechaRegistro;
    }

    /** Método del diagrama UML: validarFechaFutura() */
    public boolean validarFechaFutura() {
        return fecha != null && !fecha.isBefore(LocalDate.now());
    }

    /** Método del diagrama UML: cambiarEstado(nuevoEstado) */
    public void cambiarEstado(EstadoCita nuevoEstado) {
        this.estado = nuevoEstado;
    }

    /** Método del diagrama UML: cancelar(motivo) */
    public void cancelar(String motivo) {
        this.estado         = EstadoCita.CANCELADA;
        this.motivoConsulta = motivo;
    }

    // Getters y Setters
    public int getIdCita()                      { return idCita; }
    public void setIdCita(int v)                { this.idCita = v; }
    public int getIdPaciente()                  { return idPaciente; }
    public void setIdPaciente(int v)            { this.idPaciente = v; }
    public int getIdMedico()                    { return idMedico; }
    public void setIdMedico(int v)              { this.idMedico = v; }
    public Integer getIdHorario()               { return idHorario; }
    public void setIdHorario(Integer v)         { this.idHorario = v; }
    public EstadoCita getEstado()               { return estado; }
    public void setEstado(EstadoCita v)         { this.estado = v; }
    public LocalDate getFecha()                 { return fecha; }
    public void setFecha(LocalDate v)           { this.fecha = v; }
    public LocalTime getHora()                  { return hora; }
    public void setHora(LocalTime v)            { this.hora = v; }
    public String getMotivoConsulta()           { return motivoConsulta; }
    public void setMotivoConsulta(String v)     { this.motivoConsulta = v; }
    public LocalDateTime getFechaRegistro()     { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime v){ this.fechaRegistro = v; }
    public Integer getRegistradoPor()           { return registradoPor; }
    public void setRegistradoPor(Integer v)     { this.registradoPor = v; }
    public String getNombrePaciente()           { return nombrePaciente; }
    public void setNombrePaciente(String v)     { this.nombrePaciente = v; }
    public String getCiPaciente()               { return ciPaciente; }
    public void setCiPaciente(String v)         { this.ciPaciente = v; }
    public String getNombreMedico()             { return nombreMedico; }
    public void setNombreMedico(String v)       { this.nombreMedico = v; }
    public String getNombreEspecialidad()       { return nombreEspecialidad; }
    public void setNombreEspecialidad(String v) { this.nombreEspecialidad = v; }
    public String getConsultorio()              { return consultorio; }
    public void setConsultorio(String v)        { this.consultorio = v; }

    @Override public String toString() {
        return "Cita#" + idCita + " [" + fecha + " " + hora + "] " + estado;
    }
}
