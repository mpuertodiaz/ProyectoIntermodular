package com.mindsprint.util;

/**
 * Error que lanzamos nosotros cuando una petición no es válida.
 * Lleva el código HTTP que hay que devolver (400, 404...) y el mensaje
 * que verá el usuario.
 *
 * Ejemplo: throw new ErrorApi(404, "Partida no encontrada");
 */
public class ErrorApi extends RuntimeException {

    private final int status;

    public ErrorApi(int status, String mensaje) {
        super(mensaje);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}
