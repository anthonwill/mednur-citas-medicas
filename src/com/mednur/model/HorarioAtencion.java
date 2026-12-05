package com.mednur.model;

import java.time.LocalTime;

/**
 * HorarioAtencion — Diagrama UML MEDNUR.
 * Atributos: id_horario, dia_semana, hora_inicio, hora_fin, duracion_cita_min.
 * Relación: Medico 1 *-- 1..* HorarioAtencion.
 */
public class HorarioAtencion {
    private int       idHorario;
    private int       idMedico;
    private String    diaSemana;
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private int       duracionCitaMin;
    private boolean   activo;

    public HorarioAtencion() {}

    public HorarioAtencion(int idHorario, int idMedico, String diaSemana,
                            LocalTime horaInicio, LocalTime horaFin,
                            int duracionCitaMin, boolean activo) {
        this.idHorario      = idHorario;
        this.idMedico       = idMedico;
        this.diaSemana      = diaSemana;
        this.horaInicio     = horaInicio;
        this.horaFin        = horaFin;
        this.duracionCitaMin = duracionCitaMin;
        this.activo         = activo;
    }

    /** Método del diagrama UML: esHorarioValido(hora) */
    public boolean esHorarioValido(LocalTime hora) {
        return hora != null && !hora.isBefore(horaInicio) && !hora.isAfter(horaFin);
    }

    public int       getIdHorario()          { return idHorario; }
    public void      setIdHorario(int v)     { this.idHorario = v; }
    public int       getIdMedico()           { return idMedico; }
    public void      setIdMedico(int v)      { this.idMedico = v; }
    public String    getDiaSemana()          { return diaSemana; }
    public void      setDiaSemana(String v)  { this.diaSemana = v; }
    public LocalTime getHoraInicio()         { return horaInicio; }
    public void      setHoraInicio(LocalTime v) { this.horaInicio = v; }
    public LocalTime getHoraFin()            { return horaFin; }
    public void      setHoraFin(LocalTime v)   { this.horaFin = v; }
    public int       getDuracionCitaMin()    { return duracionCitaMin; }
    public void      setDuracionCitaMin(int v) { this.duracionCitaMin = v; }
    public boolean   isActivo()              { return activo; }
    public void      setActivo(boolean v)    { this.activo = v; }

    @Override public String toString() {
        return diaSemana + " " + horaInicio + "-" + horaFin + " (" + duracionCitaMin + "min)";
    }
}
