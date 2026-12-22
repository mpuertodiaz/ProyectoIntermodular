package com.mindsprint.modelo;

/**
 * Un usuario registrado. Corresponde a la tabla "usuario".
 *
 * passwordHash es "transient": Gson nunca lo mete en el JSON,
 * así que la contraseña cifrada no sale en ninguna respuesta de la API.
 */
public class Usuario {

    private Integer idUsuario;
    private String username;
    private String email;
    private String rol;
    private String fechaRegistro;
    private Integer nivelGeneral;
    private Integer puntosTotales;
    private Integer rachaActual;
    private String ultimoDiaJugado;

    private transient String passwordHash;

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Integer idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public String getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(String fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public Integer getNivelGeneral() {
        return nivelGeneral;
    }

    public void setNivelGeneral(Integer nivelGeneral) {
        this.nivelGeneral = nivelGeneral;
    }

    public Integer getPuntosTotales() {
        return puntosTotales;
    }

    public void setPuntosTotales(Integer puntosTotales) {
        this.puntosTotales = puntosTotales;
    }

    public Integer getRachaActual() {
        return rachaActual;
    }

    public void setRachaActual(Integer rachaActual) {
        this.rachaActual = rachaActual;
    }

    public String getUltimoDiaJugado() {
        return ultimoDiaJugado;
    }

    public void setUltimoDiaJugado(String ultimoDiaJugado) {
        this.ultimoDiaJugado = ultimoDiaJugado;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
}
