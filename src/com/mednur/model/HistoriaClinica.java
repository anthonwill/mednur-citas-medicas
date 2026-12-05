package com.mednur.model;

import java.time.LocalDateTime;

/** HistoriaClinica — BCNF: separada de ConsultaMedica para evitar dependencias transitivas. */
public class HistoriaClinica {
    private int           idHistoria;
    private int           idPaciente;
    private LocalDateTime fechaCreacion;
    private String        antecedentesPersonales;
    private String        antecedentesFamiliares;
    private String        alergias;
    private String        observacionesGenerales;

    public HistoriaClinica() {}

    public HistoriaClinica(int idHistoria, int idPaciente, LocalDateTime fechaCreacion,
                            String antecedentesPersonales, String antecedentesFamiliares,
                            String alergias, String observacionesGenerales) {
        this.idHistoria             = idHistoria;
        this.idPaciente             = idPaciente;
        this.fechaCreacion          = fechaCreacion;
        this.antecedentesPersonales = antecedentesPersonales;
        this.antecedentesFamiliares = antecedentesFamiliares;
        this.alergias               = alergias;
        this.observacionesGenerales = observacionesGenerales;
    }

    public int           getIdHistoria()                    { return idHistoria; }
    public void          setIdHistoria(int v)               { this.idHistoria = v; }
    public int           getIdPaciente()                    { return idPaciente; }
    public void          setIdPaciente(int v)               { this.idPaciente = v; }
    public LocalDateTime getFechaCreacion()                 { return fechaCreacion; }
    public void          setFechaCreacion(LocalDateTime v)  { this.fechaCreacion = v; }
    public String        getAntecedentesPersonales()        { return antecedentesPersonales; }
    public void          setAntecedentesPersonales(String v){ this.antecedentesPersonales = v; }
    public String        getAntecedentesFamiliares()        { return antecedentesFamiliares; }
    public void          setAntecedentesFamiliares(String v){ this.antecedentesFamiliares = v; }
    public String        getAlergias()                      { return alergias; }
    public void          setAlergias(String v)              { this.alergias = v; }
    public String        getObservacionesGenerales()        { return observacionesGenerales; }
    public void          setObservacionesGenerales(String v){ this.observacionesGenerales = v; }
}
