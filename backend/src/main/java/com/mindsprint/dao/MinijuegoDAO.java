package com.mindsprint.dao;

import com.mindsprint.modelo.Minijuego;
import com.mindsprint.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de la tabla "minijuego" (entidad relacionada con partida).
 * Todas las consultas usan PreparedStatement.
 */
public class MinijuegoDAO {

    private static final String COLUMNAS =
            "id_minijuego, nombre, categoria, descripcion, nivel_dificultad_base";

    /** Lista todos los minijuegos, o solo los de una categoría si no es null. */
    public List<Minijuego> listar(String categoria) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM minijuego";
        if (categoria != null) {
            sql += " WHERE categoria = ?";
        }
        sql += " ORDER BY id_minijuego";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (categoria != null) {
                ps.setString(1, categoria);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Minijuego> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(leerMinijuego(rs));
                }
                return lista;
            }
        }
    }

    /** Devuelve un minijuego o null si no existe. */
    public Minijuego buscarPorId(int id) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM minijuego WHERE id_minijuego = ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return leerMinijuego(rs);
                }
                return null;
            }
        }
    }

    /** Inserta el minijuego y devuelve su id. */
    public int insertar(Minijuego m) throws SQLException {
        String sql = "INSERT INTO minijuego (nombre, categoria, descripcion, nivel_dificultad_base) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getNombre());
            ps.setString(2, m.getCategoria());
            ps.setString(3, m.getDescripcion());
            ps.setInt(4, m.getNivelDificultadBase());
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                claves.next();
                return claves.getInt(1);
            }
        }
    }

    /** Modifica un minijuego. Devuelve true si existía. */
    public boolean actualizar(Minijuego m) throws SQLException {
        String sql = "UPDATE minijuego SET nombre = ?, categoria = ?, descripcion = ?, "
                + "nivel_dificultad_base = ? WHERE id_minijuego = ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, m.getNombre());
            ps.setString(2, m.getCategoria());
            ps.setString(3, m.getDescripcion());
            ps.setInt(4, m.getNivelDificultadBase());
            ps.setInt(5, m.getIdMinijuego());
            return ps.executeUpdate() > 0;
        }
    }

    /** Borra un minijuego. Devuelve true si existía. */
    public boolean borrar(int id) throws SQLException {
        String sql = "DELETE FROM minijuego WHERE id_minijuego = ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /** ¿Hay partidas jugadas a este minijuego? (para no borrarlo) */
    public boolean tienePartidas(int id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM partida WHERE id_minijuego = ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    /** ¿Hay otro minijuego con ese nombre? (sin contar el propio, al modificar) */
    public boolean existeNombre(String nombre, int idExcluir) throws SQLException {
        String sql = "SELECT COUNT(*) FROM minijuego WHERE nombre = ? AND id_minijuego <> ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setInt(2, idExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    private Minijuego leerMinijuego(ResultSet rs) throws SQLException {
        Minijuego m = new Minijuego();
        m.setIdMinijuego(rs.getInt("id_minijuego"));
        m.setNombre(rs.getString("nombre"));
        m.setCategoria(rs.getString("categoria"));
        m.setDescripcion(rs.getString("descripcion"));
        m.setNivelDificultadBase(rs.getInt("nivel_dificultad_base"));
        return m;
    }
}
