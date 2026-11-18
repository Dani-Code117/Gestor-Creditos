package com.valenzuela.gestorcreditos;

import com.google.gson.annotations.SerializedName;

public class ProgramaEducativo {
    @SerializedName("id")
    private int id;

    @SerializedName("nombre")
    private String nombre;

    @SerializedName("total_creditos_requeridos")
    private int total_creditos_requeridos;

    // Constructor vacío requerido por Gson
    public ProgramaEducativo() {
    }

    // Constructor para CREAR (POST) nuevos registros sin ID previo
    public ProgramaEducativo(String nombre, int total_creditos_requeridos) {
        this.nombre = nombre;
        this.total_creditos_requeridos = total_creditos_requeridos;
    }

    // Constructor completo para ACTUALIZAR (PUT) registros existentes
    public ProgramaEducativo(int id, String nombre, int total_creditos_requeridos) {
        this.id = id;
        this.nombre = nombre;
        this.total_creditos_requeridos = total_creditos_requeridos;
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getTotal_creditos_requeridos() {
        return total_creditos_requeridos;
    }

    public void setTotal_creditos_requeridos(int total_creditos_requeridos) {
        this.total_creditos_requeridos = total_creditos_requeridos;
    }

    @Override
    public String toString() {
        return nombre + " (" + total_creditos_requeridos + " créditos)";
    }
}
