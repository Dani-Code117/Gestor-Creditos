package com.valenzuela.gestorcreditos;

public class MovimientoActividad {
    private int id;
    private String matricula;
    private int id_subtipo;
    private String fecha;
    private int horas;
    private String descripcion;
    private String nombre_subtipo;
    private int sincronizado; // 0 = Pendiente, 1 = Sincronizado

    public MovimientoActividad() {
    }

    public MovimientoActividad(String matricula, int id_subtipo, String fecha, int horas, String descripcion) {
        this.matricula = matricula;
        this.id_subtipo = id_subtipo;
        this.fecha = fecha;
        this.horas = horas;
        this.descripcion = descripcion;
        this.sincronizado = 0;
    }

    public MovimientoActividad(String matricula, int id_subtipo, String nombre_subtipo, String fecha, int horas, String descripcion, int sincronizado) {
        this.matricula = matricula;
        this.id_subtipo = id_subtipo;
        this.nombre_subtipo = nombre_subtipo;
        this.fecha = fecha;
        this.horas = horas;
        this.descripcion = descripcion;
        this.sincronizado = sincronizado;
    }

    public MovimientoActividad(int id, String matricula, int id_subtipo, String nombre_subtipo, String fecha, int horas, String descripcion, int sincronizado) {
        this.id = id;
        this.matricula = matricula;
        this.id_subtipo = id_subtipo;
        this.nombre_subtipo = nombre_subtipo;
        this.fecha = fecha;
        this.horas = horas;
        this.descripcion = descripcion;
        this.sincronizado = sincronizado;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public int getId_subtipo() {
        return id_subtipo;
    }

    public void setId_subtipo(int id_subtipo) {
        this.id_subtipo = id_subtipo;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public int getHoras() {
        return horas;
    }

    public void setHoras(int horas) {
        this.horas = horas;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getNombre_subtipo() {
        return nombre_subtipo;
    }

    public void setNombre_subtipo(String nombre_subtipo) {
        this.nombre_subtipo = nombre_subtipo;
    }

    public int getSincronizado() {
        return sincronizado;
    }

    public void setSincronizado(int sincronizado) {
        this.sincronizado = sincronizado;
    }
}
