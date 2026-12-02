package com.mindsprint.servlets;

import com.google.gson.JsonParseException;
import com.mindsprint.modelo.Partida;
import com.mindsprint.servicios.PartidaServicio;
import com.mindsprint.util.ErrorApi;
import com.mindsprint.util.Respuesta;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * Rutas de las partidas (la entidad principal):
 *
 *   GET    /api/partidas              -> lista todas (o ?usuario=1 para las de un usuario)
 *   GET    /api/partidas/{id}         -> una partida
 *   POST   /api/partidas              -> crea una partida
 *   PUT    /api/partidas/{id}         -> modifica una partida
 *   DELETE /api/partidas/{id}         -> borra una partida
 *
 * El Servlet solo lee la petición, llama al servicio y responde.
 * Las reglas de negocio están en PartidaServicio.
 */
@WebServlet("/api/partidas/*")
public class PartidaServlet extends HttpServlet {

    private final PartidaServicio servicio = new PartidaServicio();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Integer id = leerId(request);

            if (id == null) {
                // GET /api/partidas (con ?usuario=1 opcional)
                Integer idUsuario = leerParametroNumero(request, "usuario");
                List<Partida> partidas = servicio.listar(idUsuario);
                Respuesta.enviarJson(response, 200, partidas);
            } else {
                // GET /api/partidas/{id}
                Partida partida = servicio.obtener(id);
                Respuesta.enviarJson(response, 200, partida);
            }
        } catch (Exception e) {
            gestionarError(response, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            if (leerId(request) != null) {
                throw new ErrorApi(400, "Para crear una partida usa POST /api/partidas, sin id");
            }
            Partida datos = Respuesta.leerJson(request, Partida.class);
            Partida creada = servicio.crear(datos);
            Respuesta.enviarJson(response, 201, creada);
        } catch (Exception e) {
            gestionarError(response, e);
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Integer id = leerId(request);
            if (id == null) {
                throw new ErrorApi(400, "Falta el id de la partida: PUT /api/partidas/{id}");
            }
            Partida datos = Respuesta.leerJson(request, Partida.class);
            Partida modificada = servicio.modificar(id, datos);
            Respuesta.enviarJson(response, 200, modificada);
        } catch (Exception e) {
            gestionarError(response, e);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            Integer id = leerId(request);
            if (id == null) {
                throw new ErrorApi(400, "Falta el id de la partida: DELETE /api/partidas/{id}");
            }
            servicio.borrar(id);
            Respuesta.enviarJson(response, 200, new MensajeOk("Partida " + id + " borrada"));
        } catch (Exception e) {
            gestionarError(response, e);
        }
    }

    // ===================== MÉTODOS DE AYUDA =====================

    /**
     * Saca el id de la URL: /api/partidas/5 -> 5
     * Devuelve null si no hay id. Si no es un número, lanza un 400.
     */
    private Integer leerId(HttpServletRequest request) {
        String ruta = request.getPathInfo();   // "/5", "/" o null
        if (ruta == null || ruta.equals("/")) {
            return null;
        }
        String texto = ruta.substring(1);
        if (texto.endsWith("/")) {
            texto = texto.substring(0, texto.length() - 1);
        }
        return convertirANumero(texto, "El id debe ser un número entero");
    }

    /** Lee un parámetro de la URL (?usuario=1) como número, o null si no viene. */
    private Integer leerParametroNumero(HttpServletRequest request, String nombre) {
        String valor = request.getParameter(nombre);
        if (valor == null || valor.isEmpty()) {
            return null;
        }
        return convertirANumero(valor, "El parámetro '" + nombre + "' debe ser un número entero");
    }

    private Integer convertirANumero(String texto, String mensajeError) {
        try {
            int numero = Integer.parseInt(texto);
            if (numero <= 0) {
                throw new ErrorApi(400, mensajeError);
            }
            return numero;
        } catch (NumberFormatException e) {
            throw new ErrorApi(400, mensajeError);
        }
    }

    /**
     * Manejador de errores: convierte cualquier excepción en una respuesta JSON.
     * - ErrorApi: el código y mensaje que hemos decidido nosotros (400, 404...).
     * - JSON mal escrito: 400.
     * - Cualquier otro error (por ejemplo de MySQL): 500 sin dar detalles,
     *   que el detalle solo se ve en la consola del servidor.
     */
    private void gestionarError(HttpServletResponse response, Exception e) throws IOException {
        if (e instanceof ErrorApi) {
            ErrorApi error = (ErrorApi) e;
            Respuesta.enviarError(response, error.getStatus(), error.getMessage());
        } else if (e instanceof JsonParseException || e instanceof IllegalStateException) {
            Respuesta.enviarError(response, 400, "El JSON enviado no es válido");
        } else {
            e.printStackTrace();
            Respuesta.enviarError(response, 500, "Error interno del servidor");
        }
    }

    /** Clase pequeña para responder { "mensaje": "..." } al borrar. */
    private static class MensajeOk {
        private final String mensaje;

        MensajeOk(String mensaje) {
            this.mensaje = mensaje;
        }
    }
}
