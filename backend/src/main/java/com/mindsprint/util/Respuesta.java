package com.mindsprint.util;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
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

        // Si el JSON está mal escrito, Gson lanza JsonSyntaxException
        // y el Servlet la convierte en un 400
        return GSON.fromJson(texto.toString(), clase);
    }

    private static void prepararCabeceras(HttpServletResponse response) {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        // Permite que el frontend llame a la API (CORS)
        response.setHeader("Access-Control-Allow-Origin", "*");
    }

    /** Clase pequeña solo para generar { "error": "..." } */
    private static class MensajeError {
        private final String error;

        MensajeError(String error) {
            this.error = error;
        }
    }
}
