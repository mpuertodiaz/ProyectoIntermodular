package com.mindsprint.modelo;

/**
 * Datos que envía el frontend para registrarse o iniciar sesión.
 *   Registro: { "username": "...", "email": "...", "password": "..." }
 *   Login:    { "email": "...", "password": "..." }
 * Esta clase solo se usa para leer la petición; nunca se devuelve en una respuesta.
 */
public class Credenciales {

    private String username;
    private String email;
    private String password;

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }
}
