package com.mindsprint.util;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;

/**
 * Métodos de ayuda para leer y escribir JSON en los Servlets.
 * Así no repetimos el mismo código en cada Servlet.
 */
public class Respuesta {

    // Gson configurado para que los atributos salgan con guion bajo (id_usuario)
    public static final Gson GSON = new GsonBuilder()
            .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
            .create();

    /** Envía un objeto como JSON con el código indicado (200, 201...). */
    public static void enviarJson(HttpServletResponse response, int status, Object objeto) throws IOException {
        prepararCabeceras(response);
        response.setStatus(status);
        response.getWriter().write(GSON.toJson(objeto));
    }

    /** Envía un error con el formato { "error": "mensaje" }. */
    public static void enviarError(HttpServletResponse response, int status, String mensaje) throws IOException {
        prepararCabeceras(response);
        response.setStatus(status);
        MensajeError error = new MensajeError(mensaje);
        response.getWriter().write(GSON.toJson(error));
    }

    /**
     * Manejador de errores común a todos los Servlets: convierte cualquier excepción en JSON.
     * - ErrorApi: el código y mensaje que hemos decidido nosotros (400, 401, 403, 404, 409).
     * - JSON mal escrito o con tipos incorrectos: 400.
     * - Cualquier otro error (por ejemplo de MySQL): 500 sin dar detalles;
     *   el detalle solo se ve en la consola del servidor.
     */
    public static void gestionarError(HttpServletResponse response, Exception e) throws IOException {
        if (e instanceof ErrorApi) {
            ErrorApi error = (ErrorApi) e;
            enviarError(response, error.getStatus(), error.getMessage());
        } else if (e instanceof JsonParseException) {
            enviarError(response, 400, "El JSON enviado no es válido");
        } else {
            e.printStackTrace();
            enviarError(response, 500, "Error interno del servidor");
        }
    }

    /** Lee el cuerpo de la petición y lo convierte en un objeto de la clase indicada. */
    public static <T> T leerJson(HttpServletRequest request, Class<T> clase) throws IOException {
        StringBuilder texto = new StringBuilder();
        BufferedReader lector = request.getReader();
        String linea;
        while ((linea = lector.readLine()) != null) {
            texto.append(linea);
        }

        if (texto.toString().trim().isEmpty()) {
            throw new ErrorApi(400, "Falta el cuerpo de la petición en formato JSON");
        }

        // Si el JSON está mal escrito, Gson lanza JsonSyntaxException (un tipo de JsonParseException)
        // y gestionarError la convierte en un 400
        try {
            return GSON.fromJson(texto.toString(), clase);
        } catch (IllegalStateException e) {
            // Por ejemplo, si envían una lista [ ] en lugar de un objeto { }
            throw new ErrorApi(400, "El JSON enviado no es válido");
        }
    }

    /**
     * Saca el número de un trozo de la URL o de un parámetro (?usuario=3).
     * Si no es un número entero positivo, lanza un 400.
     */
    public static int convertirANumero(String texto, String mensajeError) {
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
     * Devuelve los trozos de la URL que van después de la ruta del Servlet.
     * Ejemplo en /api/usuarios/*: "/3/partidas" -> ["3", "partidas"]. Sin nada -> [].
     */
    public static String[] trozosRuta(HttpServletRequest request) {
        String ruta = request.getPathInfo();   // "/3/partidas", "/" o null
        if (ruta == null || ruta.equals("/")) {
            return new String[0];
        }
        if (ruta.startsWith("/")) {
            ruta = ruta.substring(1);
        }
        if (ruta.endsWith("/")) {
            ruta = ruta.substring(0, ruta.length() - 1);
        }
        return ruta.split("/");
    }

    private static void prepararCabeceras(HttpServletResponse response) {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
    }

    /** Clase pequeña solo para generar { "error": "..." } */
    private static class MensajeError {
        private final String error;

        MensajeError(String error) {
            this.error = error;
        }
    }
}
