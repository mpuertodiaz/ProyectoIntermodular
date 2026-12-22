package com.mindsprint.util;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;

/**
 * Crea y comprueba los tokens JWT que entrega el login.
 *
 * Un JWT tiene tres partes separadas por puntos: cabecera.datos.firma
 *  - cabecera: el algoritmo (HS256)
 *  - datos: el id del usuario, su rol y cuándo caduca (en 2 horas)
 *  - firma: HMAC-SHA256 de las dos primeras partes con la clave JWT_SECRET del .env
 *
 * Si alguien cambia los datos del token (por ejemplo pone "rol":"admin"),
 * la firma ya no coincide y el token se rechaza. La clave secreta nunca está en el código.
 *
 * Usamos las clases de cifrado que trae Java (Mac y Base64), así que no hace falta
 * ninguna librería más.
 */
public class Token {

    private static final long DURACION_SEGUNDOS = 2 * 60 * 60;   // 2 horas
    private static final String MENSAJE_NO_VALIDO = "Sesión caducada o token no válido";

    /** Crea el token para un usuario que acaba de iniciar sesión. */
    public static String crear(int idUsuario, String rol) {
        String cabecera = codificar("{\"alg\":\"HS256\",\"typ\":\"JWT\"}");

        JsonObject datos = new JsonObject();
        datos.addProperty("id", idUsuario);
        datos.addProperty("rol", rol);
        datos.addProperty("exp", Instant.now().getEpochSecond() + DURACION_SEGUNDOS);
        String cuerpo = codificar(datos.toString());

        String firma = firmar(cabecera + "." + cuerpo);
        return cabecera + "." + cuerpo + "." + firma;
    }

    /**
     * Comprueba que el token es nuestro y no ha caducado.
     * Devuelve quién es el usuario o lanza un 401.
     */
    public static UsuarioSesion verificar(String token) {
        String[] partes = token.split("\\.");
        if (partes.length != 3) {
            throw new ErrorApi(401, MENSAJE_NO_VALIDO);
        }

        // 1. La firma tiene que ser la que calcularíamos nosotros con la clave secreta
        String firmaCorrecta = firmar(partes[0] + "." + partes[1]);
        boolean firmaValida = MessageDigest.isEqual(
                firmaCorrecta.getBytes(StandardCharsets.UTF_8),
                partes[2].getBytes(StandardCharsets.UTF_8));
        if (!firmaValida) {
            throw new ErrorApi(401, MENSAJE_NO_VALIDO);
        }

        // 2. Leemos los datos y comprobamos que no ha caducado
        try {
            String json = new String(Base64.getUrlDecoder().decode(partes[1]), StandardCharsets.UTF_8);
            JsonObject datos = JsonParser.parseString(json).getAsJsonObject();

            long caducidad = datos.get("exp").getAsLong();
            if (caducidad < Instant.now().getEpochSecond()) {
                throw new ErrorApi(401, MENSAJE_NO_VALIDO);
            }
            return new UsuarioSesion(datos.get("id").getAsInt(), datos.get("rol").getAsString());
        } catch (ErrorApi e) {
            throw e;
        } catch (Exception e) {
            throw new ErrorApi(401, MENSAJE_NO_VALIDO);
        }
    }

    // ---------- Métodos de ayuda ----------

    private static String codificar(String texto) {
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(texto.getBytes(StandardCharsets.UTF_8));
    }

    private static String firmar(String texto) {
        String secreto = Config.get("JWT_SECRET", "");
        if (secreto.isEmpty()) {
            // Error de configuración del servidor: el manejador de errores lo convierte en un 500
            throw new IllegalStateException("Falta JWT_SECRET en el .env");
        }
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secreto.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] firma = mac.doFinal(texto.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(firma);
        } catch (Exception e) {
            throw new IllegalStateException("No se ha podido firmar el token", e);
        }
    }
}
