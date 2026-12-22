package com.mindsprint.servlets;

import com.mindsprint.modelo.Credenciales;
import com.mindsprint.modelo.Usuario;
import com.mindsprint.servicios.AuthServicio;
import com.mindsprint.util.ErrorApi;
import com.mindsprint.util.Respuesta;
import com.mindsprint.util.Sesion;
import com.mindsprint.util.UsuarioSesion;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Rutas de autenticación:
 *
 *   POST /api/auth/registro  -> crea un usuario (público)
 *   POST /api/auth/login     -> devuelve { token, usuario } (público)
 *   GET  /api/auth/yo        -> datos del usuario del token (con sesión)
 */
@WebServlet("/api/auth/*")
public class AuthServlet extends HttpServlet {

    private final AuthServicio servicio = new AuthServicio();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String accion = accion(request);

            if (accion.equals("registro")) {
                Credenciales datos = Respuesta.leerJson(request, Credenciales.class);
                Usuario nuevo = servicio.registrar(datos);
                Respuesta.enviarJson(response, 201, nuevo);
            } else if (accion.equals("login")) {
                Credenciales datos = Respuesta.leerJson(request, Credenciales.class);
                AuthServicio.RespuestaLogin resultado = servicio.login(datos);
                Respuesta.enviarJson(response, 200, resultado);
            } else {
                throw new ErrorApi(404, "Ruta no encontrada");
            }
        } catch (Exception e) {
            Respuesta.gestionarError(response, e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            if (!accion(request).equals("yo")) {
                throw new ErrorApi(404, "Ruta no encontrada");
            }
            UsuarioSesion sesion = Sesion.obligatoria(request);   // 401 si no hay token
            Usuario usuario = servicio.yo(sesion.getIdUsuario());
            Respuesta.enviarJson(response, 200, usuario);
        } catch (Exception e) {
            Respuesta.gestionarError(response, e);
        }
    }

    /** "/login" -> "login" */
    private String accion(HttpServletRequest request) {
        String[] trozos = Respuesta.trozosRuta(request);
        return trozos.length == 1 ? trozos[0] : "";
    }
}
