package com.mindsprint.modelo;

/**
 * Un minijuego del catálogo. Corresponde a la tabla "minijuego".
 */
public class Minijuego {

    private Integer idMinijuego;
    private String nombre;
    private String categoria;
    private String descripcion;
    private Integer nivelDificultadBase;

    public Integer getIdMinijuego() {
        return idMinijuego;
    }

    public void setIdMinijuego(Integer idMinijuego) {
        this.idMinijuego = idMinijuego;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Integer getNivelDificultadBase() {
        return nivelDificultadBase;
    }

    public void setNivelDificultadBase(Integer nivelDificultadBase) {
        this.nivelDificultadBase = nivelDificultadBase;
    }
}
