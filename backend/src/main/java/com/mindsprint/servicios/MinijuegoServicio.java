package com.mindsprint.servicios;

import com.mindsprint.dao.MinijuegoDAO;
import com.mindsprint.modelo.Minijuego;
import com.mindsprint.util.ErrorApi;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

/**
 * Lógica del catálogo de minijuegos (entidad relacionada con las partidas).
 * Cualquiera puede consultarlo; solo el administrador lo modifica (eso lo comprueba el Servlet).
 */
public class MinijuegoServicio {

    // Los mismos valores que el ENUM de la tabla minijuego
    private static final List<String> CATEGORIAS =
            Arrays.asList("Memoria", "Calculo", "Logica", "Atencion", "Verbal");

    private final MinijuegoDAO minijuegoDAO = new MinijuegoDAO();

    public List<Minijuego> listar(String categoria) throws SQLException {
        if (categoria != null && !CATEGORIAS.contains(categoria)) {
            throw new ErrorApi(400, "Categoría no válida. Usa: " + String.join(", ", CATEGORIAS));
        }
        return minijuegoDAO.listar(categoria);
    }

    public Minijuego obtener(int id) throws SQLException {
        Minijuego minijuego = minijuegoDAO.buscarPorId(id);
        if (minijuego == null) {
            throw new ErrorApi(404, "Minijuego no encontrado");
        }
        return minijuego;
    }

    public Minijuego crear(Minijuego datos) throws SQLException {
        validar(datos, 0);
        int idNuevo = minijuegoDAO.insertar(datos);
        return minijuegoDAO.buscarPorId(idNuevo);
    }

    public Minijuego modificar(int id, Minijuego datos) throws SQLException {
        obtener(id);   // lanza 404 si no existe
        validar(datos, id);
        datos.setIdMinijuego(id);
        minijuegoDAO.actualizar(datos);
        return minijuegoDAO.buscarPorId(id);
    }

    /**
     * Integridad: no se puede borrar un minijuego que ya tiene partidas,
     * porque se perderían las estadísticas de quien lo ha jugado.
     */
    public void borrar(int id) throws SQLException {
        obtener(id);   // lanza 404 si no existe
        if (minijuegoDAO.tienePartidas(id)) {
            throw new ErrorApi(409, "El minijuego tiene partidas jugadas y no se puede borrar");
        }
        minijuegoDAO.borrar(id);
    }

    /** Validaciones comunes a POST y PUT. */
    private void validar(Minijuego datos, int idActual) throws SQLException {
        if (datos.getNombre() == null || datos.getNombre().trim().isEmpty()
                || datos.getCategoria() == null || datos.getNivelDificultadBase() == null) {
            throw new ErrorApi(400, "Faltan datos: nombre, categoria y nivel_dificultad_base son obligatorios");
        }
        datos.setNombre(datos.getNombre().trim());
        if (!CATEGORIAS.contains(datos.getCategoria())) {
            throw new ErrorApi(400, "Categoría no válida. Usa: " + String.join(", ", CATEGORIAS));
        }
        if (datos.getNivelDificultadBase() < 1 || datos.getNivelDificultadBase() > 5) {
            throw new ErrorApi(400, "El nivel de dificultad debe estar entre 1 y 5");
        }
        if (minijuegoDAO.existeNombre(datos.getNombre(), idActual)) {
            throw new ErrorApi(409, "Ya existe un minijuego con ese nombre");
        }
    }
}
