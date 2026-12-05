package com.mednur.model;

import java.util.List;

/**
 * Especialidad — Diagrama UML MEDNUR.
 * Atributos: id_especialidad, nombre, descripcion, estado.
 * Relación: Medico N→1 Especialidad.
 */
public class Especialidad {
    private int     idEspecialidad;
    private String  nombre;
    private String  descripcion;
    private boolean estado;

    public Especialidad() {}

    public Especialidad(int idEspecialidad, String nombre, String descripcion, boolean estado) {
        this.idEspecialidad = idEspecialidad;
        this.nombre         = nombre;
        this.descripcion    = descripcion;
        this.estado         = estado;
    }

    /** Método del diagrama UML: listarMedicos() — delegado al DAO */
    public List<Medico> listarMedicos() { return null; }

    public int     getIdEspecialidad()          { return idEspecialidad; }
    public void    setIdEspecialidad(int v)     { this.idEspecialidad = v; }
    public String  getNombre()                  { return nombre; }
    public void    setNombre(String v)          { this.nombre = v; }
    public String  getDescripcion()             { return descripcion; }
    public void    setDescripcion(String v)     { this.descripcion = v; }
    public boolean isEstado()                   { return estado; }
    public void    setEstado(boolean v)         { this.estado = v; }

    @Override public String toString()          { return nombre; }
}
