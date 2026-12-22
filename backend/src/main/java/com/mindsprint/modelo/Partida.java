package com.mindsprint.modelo;

import java.util.List;

/**
 * Una partida de 60 segundos de un usuario en un minijuego.
 * Corresponde a la tabla "partida" de la base de datos.
 *
 * Gson convierte los nombres de los atributos a JSON con guion bajo:
 * idUsuario -> id_usuario, tiempoEmpleado -> tiempo_empleado...
 */
public class Partida {

    private Integer idPartida;
    private Integer idUsuario;
    private Integer idMinijuego;
    private Integer puntuacion;
    private Integer aciertos;
    private Integer fallos;
    private Integer tiempoEmpleado;
    private String fechaPartida;
    private Boolean esRetoDiario;

    // Solo se rellena en las rutas que hacen JOIN con la tabla minijuego
    // (por ejemplo GET /api/usuarios/{id}/partidas). Si es null, Gson no lo incluye.
    private Minijuego minijuego;

    // Solo se rellenan en la respuesta al crear una partida (RN-03).
    // Si están a null, Gson no los incluye en el JSON.
    private Integer rachaActual;
    private List<String> logrosNuevos;

    public Partida() {
    }

    public Integer getIdPartida() {
        return idPartida;
    }

    public void setIdPartida(Integer idPartida) {
        this.idPartida = idPartida;
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Integer idUsuario) {
        this.idUsuario = idUsuario;
    }

    public Integer getIdMinijuego() {
        return idMinijuego;
    }

    public void setIdMinijuego(Integer idMinijuego) {
        this.idMinijuego = idMinijuego;
    }

    public Integer getPuntuacion() {
        return puntuacion;
    }

    public void setPuntuacion(Integer puntuacion) {
        this.puntuacion = puntuacion;
    }

    public Integer getAciertos() {
        return aciertos;
    }

    public void setAciertos(Integer aciertos) {
        this.aciertos = aciertos;
    }

    public Integer getFallos() {
        return fallos;
    }

    public void setFallos(Integer fallos) {
        this.fallos = fallos;
    }

    public Integer getTiempoEmpleado() {
        return tiempoEmpleado;
    }

    public void setTiempoEmpleado(Integer tiempoEmpleado) {
        this.tiempoEmpleado = tiempoEmpleado;
    }

    public String getFechaPartida() {
        return fechaPartida;
    }

    public void setFechaPartida(String fechaPartida) {
        this.fechaPartida = fechaPartida;
    }

    public Boolean getEsRetoDiario() {
        return esRetoDiario;
    }

    public void setEsRetoDiario(Boolean esRetoDiario) {
        this.esRetoDiario = esRetoDiario;
    }

    public Minijuego getMinijuego() {
        return minijuego;
    }

    public void setMinijuego(Minijuego minijuego) {
        this.minijuego = minijuego;
    }

    public Integer getRachaActual() {
        return rachaActual;
    }

    public void setRachaActual(Integer rachaActual) {
        this.rachaActual = rachaActual;
    }

    public List<String> getLogrosNuevos() {
        return logrosNuevos;
    }

    public void setLogrosNuevos(List<String> logrosNuevos) {
        this.logrosNuevos = logrosNuevos;
    }
}
