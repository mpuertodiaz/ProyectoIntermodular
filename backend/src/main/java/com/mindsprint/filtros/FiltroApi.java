package com.mindsprint.filtros;

import com.mindsprint.util.Config;
import com.mindsprint.util.ErrorApi;
import com.mindsprint.util.Respuesta;
import com.mindsprint.util.Sesion;
import com.mindsprint.util.Token;
import com.mindsprint.util.UsuarioSesion;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Filtro que se ejecuta ANTES de cualquier Servlet de /api/*.
 *
 * 1. CORS: permite que el frontend (Live Server, puerto 5500) llame a la API (puerto 8080).
 *    La dirección del frontend se lee de FRONTEND_URL en el .env.
 * 2. Token: si la petición trae "Authorization: Bearer ...", lo comprueba y guarda
 *    quién es el usuario para que los Servlets lo usen (clase Sesion).
 *    Si el token es falso o ha caducado responde 401 y la petición no sigue.
 *    Si no trae token, sigue: cada Servlet decide si esa ruta es pública o no.
 */
@WebFilter("/api/*")
public class FiltroApi implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        // ---------- 1. CORS ----------
        response.setHeader("Access-Control-Allow-Origin", Config.get("FRONTEND_URL", "*"));
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");

        // El navegador pregunta antes con OPTIONS si puede hacer la petición
        if ("OPTIONS".equals(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_NO_CONTENT);
            return;
        }

        // ---------- 2. Token ----------
        String cabecera = request.getHeader("Authorization");
        if (cabecera != null && cabecera.startsWith("Bearer ")) {
            String token = cabecera.substring(7);
            try {
                UsuarioSesion usuario = Token.verificar(token);
                request.setAttribute(Sesion.ATRIBUTO, usuario);
            } catch (ErrorApi e) {
                Respuesta.enviarError(response, e.getStatus(), e.getMessage());
                return;
            } catch (Exception e) {
                e.printStackTrace();
                Respuesta.enviarError(response, 500, "Error interno del servidor");
                return;
            }
        }

        chain.doFilter(req, res);
    }
}
