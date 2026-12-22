package com.mindsprint.servlets;

import com.mindsprint.modelo.Partida;
import com.mindsprint.servicios.PartidaServicio;
import com.mindsprint.util.ErrorApi;
import com.mindsprint.util.Respuesta;
import com.mindsprint.util.Sesion;
import com.mindsprint.util.UsuarioSesion;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * Rutas de las partidas (la entidad principal). Todas necesitan sesión (token).
 *
 *   GET    /api/partidas            -> usuario: sus partidas · admin: todas (o ?usuario=3)
 *   GET    /api/partidas/{id}       -> una partida · solo la suya, o cualquiera si es admin
 *   POST   /api/partidas            -> guarda una partida a nombre del usuario del token
 *   PUT    /api/partidas/{id}       -> corrige una partida · solo admin
 *   DELETE /api/partidas/{id}       -> borra una partida · solo admin
 *
 * El Servlet comprueba la sesión y los permisos, lee la petición, llama al servicio y responde.
 * Las reglas de negocio están en PartidaServicio.
 */
@WebServlet("/api/partidas/*")
public class PartidaServlet extends HttpServlet {

    private final PartidaServicio servicio = new PartidaServicio();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            UsuarioSesion sesion = Sesion.obligatoria(request);   // 401 si no hay token
            Integer id = leerId(request);

            if (id == null) {
                // GET /api/partidas (con ?usuario=3 opcional)
                Integer idUsuario = leerParametroNumero(request, "usuario");
                if (!sesion.esAdmin()) {
                    // Un usuario normal solo puede ver sus propias partidas
                    if (idUsuario != null && idUsuario != sesion.getIdUsuario()) {
                        throw new ErrorApi(403, "No tienes permiso");
                    }
                    idUsuario = sesion.getIdUsuario();
                }
                List<Partida> partidas = servicio.listar(idUsuario);
                Respuesta.enviarJson(response, 200, partidas);
            } else {
                // GET /api/partidas/{id}
                Partida partida = servicio.obtener(id);                       // 404
                Sesion.propioOAdmin(sesion, partida.getIdUsuario());          // 403
                Respuesta.enviarJson(response, 200, partida);
            }
        } catch (Exception e) {
            Respuesta.gestionarError(response, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            UsuarioSesion sesion = Sesion.obligatoria(request);
            if (leerId(request) != null) {
                throw new ErrorApi(400, "Para crear una partida usa POST /api/partidas, sin id");
            }
            Partida datos = Respuesta.leerJson(request, Partida.class);
            Partida creada = servicio.crear(datos, sesion.getIdUsuario());
            Respuesta.enviarJson(response, 201, creada);
        } catch (Exception e) {
            Respuesta.gestionarError(response, e);
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            UsuarioSesion sesion = Sesion.obligatoria(request);
            Sesion.soloAdmin(sesion);
            Integer id = leerId(request);
            if (id == null) {
                throw new ErrorApi(400, "Falta el id de la partida: PUT /api/partidas/{id}");
            }
            Partida datos = Respuesta.leerJson(request, Partida.class);
            Partida modificada = servicio.modificar(id, datos);
            Respuesta.enviarJson(response, 200, modificada);
        } catch (Exception e) {
            Respuesta.gestionarError(response, e);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            UsuarioSesion sesion = Sesion.obligatoria(request);
            Sesion.soloAdmin(sesion);
            Integer id = leerId(request);
            if (id == null) {
                throw new ErrorApi(400, "Falta el id de la partida: DELETE /api/partidas/{id}");
            }
            servicio.borrar(id);
            Respuesta.enviarJson(response, 200, new MensajeOk("Partida " + id + " borrada"));
        } catch (Exception e) {
            Respuesta.gestionarError(response, e);
        }
    }

    // ===================== MÉTODOS DE AYUDA =====================

    /** /api/partidas/5 -> 5 · sin id -> null · no es un número -> 400 */
    private Integer leerId(HttpServletRequest request) {
        String[] trozos = Respuesta.trozosRuta(request);
        if (trozos.length == 0) {
            return null;
        }
        if (trozos.length > 1) {
            throw new ErrorApi(404, "Ruta no encontrada");
        }
        return Respuesta.convertirANumero(trozos[0], "El id debe ser un número entero");
    }

    /** Lee un parámetro de la URL (?usuario=1) como número, o null si no viene. */
    private Integer leerParametroNumero(HttpServletRequest request, String nombre) {
        String valor = request.getParameter(nombre);
        if (valor == null || valor.isEmpty()) {
            return null;
        }
        return Respuesta.convertirANumero(valor, "El parámetro '" + nombre + "' debe ser un número entero");
    }

    /** Clase pequeña para responder { "mensaje": "..." } al borrar. */
    private static class MensajeOk {
        private final String mensaje;

        MensajeOk(String mensaje) {
            this.mensaje = mensaje;
        }
    }
}
