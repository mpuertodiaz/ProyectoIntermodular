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
 * Rutas que combinan datos de varias tablas:
 *
 *   GET /api/usuarios/{id}/partidas -> historial del usuario con el nombre y la
 *                                      categoría de cada minijuego (JOIN)
 *                                      · el propio usuario o un admin (si no, 403)
 */
@WebServlet("/api/usuarios/*")
public class UsuarioServlet extends HttpServlet {

    private final PartidaServicio partidaServicio = new PartidaServicio();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String[] trozos = Respuesta.trozosRuta(request);
            if (trozos.length != 2 || !trozos[1].equals("partidas")) {
                throw new ErrorApi(404, "Ruta no encontrada");
            }

            UsuarioSesion sesion = Sesion.obligatoria(request);                 // 401
            int idUsuario = Respuesta.convertirANumero(trozos[0], "El id debe ser un número entero");
            Sesion.propioOAdmin(sesion, idUsuario);                             // 403

            List<Partida> partidas = partidaServicio.listarConMinijuego(idUsuario);
            Respuesta.enviarJson(response, 200, partidas);
        } catch (Exception e) {
            Respuesta.gestionarError(response, e);
        }
    }
}
