package com.mindsprint.util;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Comprobaciones de permisos que usan los Servlets antes de hacer nada.
 * (Es lo que en Express serían los middlewares verificarToken y soloRol.)
 *
 *  - Sin sesión          -> 401 "Debes iniciar sesión"
 *  - Sin el rol adecuado -> 403 "No tienes permiso"
 *
 * El FiltroApi ya ha comprobado el token y ha guardado el usuario en la petición.
 */
public class Sesion {

    public static final String ATRIBUTO = "usuarioSesion";

    /** Devuelve el usuario que ha iniciado sesión o lanza un 401. */
    public static UsuarioSesion obligatoria(HttpServletRequest request) {
        UsuarioSesion usuario = (UsuarioSesion) request.getAttribute(ATRIBUTO);
        if (usuario == null) {
            throw new ErrorApi(401, "Debes iniciar sesión");
        }
        return usuario;
    }

    /** Solo deja pasar a los administradores. */
    public static void soloAdmin(UsuarioSesion usuario) {
        if (!usuario.esAdmin()) {
            throw new ErrorApi(403, "No tienes permiso");
        }
    }

    /** Deja pasar al propio usuario o a un administrador. */
    public static void propioOAdmin(UsuarioSesion usuario, int idUsuario) {
        if (usuario.getIdUsuario() != idUsuario && !usuario.esAdmin()) {
            throw new ErrorApi(403, "No tienes permiso");
        }
    }
}
