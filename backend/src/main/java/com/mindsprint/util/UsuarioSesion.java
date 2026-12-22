package com.mindsprint.util;

/**
 * Quién está haciendo la petición: los datos que van dentro del token.
 */
public class UsuarioSesion {

    private final int idUsuario;
    private final String rol;

    public UsuarioSesion(int idUsuario, String rol) {
        this.idUsuario = idUsuario;
        this.rol = rol;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public String getRol() {
        return rol;
    }

    public boolean esAdmin() {
        return "admin".equals(rol);
    }
}
