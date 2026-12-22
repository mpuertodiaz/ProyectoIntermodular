package com.mindsprint.servlets;

import com.mindsprint.modelo.Minijuego;
import com.mindsprint.servicios.MinijuegoServicio;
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
 * CRUD de minijuegos (entidad relacionada con las partidas):
 *
 *   GET    /api/minijuegos            -> lista (?categoria=Memoria)   · público
 *   GET    /api/minijuegos/{id}       -> un minijuego                 · público
 *   POST   /api/minijuegos            -> crea                         · solo admin
 *   PUT    /api/minijuegos/{id}       -> modifica                     · solo admin
 *   DELETE /api/minijuegos/{id}       -> borra (409 si tiene partidas) · solo admin
 */
@WebServlet("/api/minijuegos/*")
public class MinijuegoServlet extends HttpServlet {

    private final MinijuegoServicio servicio = new MinijuegoServicio();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Integer id = leerId(request);
            if (id == null) {
                List<Minijuego> lista = servicio.listar(request.getParameter("categoria"));
                Respuesta.enviarJson(response, 200, lista);
            } else {
                Respuesta.enviarJson(response, 200, servicio.obtener(id));
            }
        } catch (Exception e) {
            Respuesta.gestionarError(response, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            UsuarioSesion sesion = Sesion.obligatoria(request);   // 401
            Sesion.soloAdmin(sesion);                             // 403
            if (leerId(request) != null) {
                throw new ErrorApi(400, "Para crear un minijuego usa POST /api/minijuegos, sin id");
            }
            Minijuego datos = Respuesta.leerJson(request, Minijuego.class);
            Respuesta.enviarJson(response, 201, servicio.crear(datos));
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
                throw new ErrorApi(400, "Falta el id del minijuego: PUT /api/minijuegos/{id}");
            }
            Minijuego datos = Respuesta.leerJson(request, Minijuego.class);
            Respuesta.enviarJson(response, 200, servicio.modificar(id, datos));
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
                throw new ErrorApi(400, "Falta el id del minijuego: DELETE /api/minijuegos/{id}");
            }
            servicio.borrar(id);
            Respuesta.enviarJson(response, 200, new MensajeOk("Minijuego " + id + " borrado"));
        } catch (Exception e) {
            Respuesta.gestionarError(response, e);
        }
    }

    /** /api/minijuegos/5 -> 5 · sin id -> null · no es un número -> 400 */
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

    private static class MensajeOk {
        private final String mensaje;

        MensajeOk(String mensaje) {
            this.mensaje = mensaje;
        }
    }
}
