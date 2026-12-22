package com.mindsprint.dao;

import com.mindsprint.modelo.Minijuego;
import com.mindsprint.modelo.Partida;
import com.mindsprint.util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de la tabla "partida".
 * Aquí solo hay SQL: las reglas de negocio están en PartidaServicio.
 * Todas las consultas usan PreparedStatement con ? para evitar la inyección SQL.
 */
public class PartidaDAO {

    // Formato de la fecha en el JSON: 2026-11-11T18:40:00
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private static final String COLUMNAS =
            "id_partida, id_usuario, id_minijuego, puntuacion, aciertos, fallos, "
            + "tiempo_empleado, fecha_partida, es_reto_diario";

    /** Devuelve todas las partidas, de la más reciente a la más antigua. */
    public List<Partida> listar() throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM partida ORDER BY fecha_partida DESC";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return leerLista(rs);
        }
    }

    /** Devuelve las partidas de un usuario (para su historial). */
    public List<Partida> listarPorUsuario(int idUsuario) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM partida WHERE id_usuario = ? ORDER BY fecha_partida DESC";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                return leerLista(rs);
            }
        }
    }

    /**
     * Partidas de un usuario con los datos de su minijuego (nombre y categoría).
     * Combina dos tablas con un JOIN: es lo que en MongoDB sería populate().
     */
    public List<Partida> listarConMinijuegoPorUsuario(int idUsuario) throws SQLException {
        String sql = "SELECT p.id_partida, p.id_usuario, p.id_minijuego, p.puntuacion, p.aciertos, "
                + "p.fallos, p.tiempo_empleado, p.fecha_partida, p.es_reto_diario, "
                + "m.nombre, m.categoria, m.descripcion, m.nivel_dificultad_base "
                + "FROM partida p JOIN minijuego m ON p.id_minijuego = m.id_minijuego "
                + "WHERE p.id_usuario = ? ORDER BY p.fecha_partida DESC";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                List<Partida> partidas = new ArrayList<>();
                while (rs.next()) {
                    Partida p = leerPartida(rs);

                    Minijuego m = new Minijuego();
                    m.setIdMinijuego(rs.getInt("id_minijuego"));
                    m.setNombre(rs.getString("nombre"));
                    m.setCategoria(rs.getString("categoria"));
                    m.setDescripcion(rs.getString("descripcion"));
                    m.setNivelDificultadBase(rs.getInt("nivel_dificultad_base"));
                    p.setMinijuego(m);

                    partidas.add(p);
                }
                return partidas;
            }
        }
    }

    /** Devuelve una partida o null si no existe. */
    public Partida buscarPorId(int id) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM partida WHERE id_partida = ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return leerPartida(rs);
                }
                return null;
            }
        }
    }

    /** Inserta la partida y devuelve el id que le ha dado la base de datos. */
    public int insertar(Partida p) throws SQLException {
        String sql = "INSERT INTO partida (id_usuario, id_minijuego, puntuacion, aciertos, fallos, "
                + "tiempo_empleado, es_reto_diario) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getIdUsuario());
            ps.setInt(2, p.getIdMinijuego());
            ps.setInt(3, p.getPuntuacion());
            ps.setInt(4, p.getAciertos());
            ps.setInt(5, p.getFallos());
            ps.setInt(6, p.getTiempoEmpleado());
            ps.setBoolean(7, p.getEsRetoDiario());
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                claves.next();
                return claves.getInt(1);
            }
        }
    }

    /** Modifica los resultados de una partida. Devuelve true si existía. */
    public boolean actualizar(Partida p) throws SQLException {
        String sql = "UPDATE partida SET aciertos = ?, fallos = ?, tiempo_empleado = ?, puntuacion = ? "
                + "WHERE id_partida = ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, p.getAciertos());
            ps.setInt(2, p.getFallos());
            ps.setInt(3, p.getTiempoEmpleado());
            ps.setInt(4, p.getPuntuacion());
            ps.setInt(5, p.getIdPartida());
            return ps.executeUpdate() > 0;
        }
    }

    /** Borra una partida. Devuelve true si existía. */
    public boolean borrar(int id) throws SQLException {
        String sql = "DELETE FROM partida WHERE id_partida = ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /** RN-01: ¿el usuario ya tiene su partida de reto diario ese día? */
    public boolean tieneRetoDiario(int idUsuario, LocalDate dia) throws SQLException {
        String sql = "SELECT COUNT(*) FROM partida "
                + "WHERE id_usuario = ? AND es_reto_diario = TRUE AND DATE(fecha_partida) = ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setString(2, dia.toString());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    /** ¿Existe el minijuego? */
    public boolean existeMinijuego(int idMinijuego) throws SQLException {
        String sql = "SELECT COUNT(*) FROM minijuego WHERE id_minijuego = ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idMinijuego);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    // ---------- Métodos privados para pasar de ResultSet a objeto ----------

    private List<Partida> leerLista(ResultSet rs) throws SQLException {
        List<Partida> partidas = new ArrayList<>();
        while (rs.next()) {
            partidas.add(leerPartida(rs));
        }
        return partidas;
    }

    private Partida leerPartida(ResultSet rs) throws SQLException {
        Partida p = new Partida();
        p.setIdPartida(rs.getInt("id_partida"));
        p.setIdUsuario(rs.getInt("id_usuario"));
        p.setIdMinijuego(rs.getInt("id_minijuego"));
        p.setPuntuacion(rs.getInt("puntuacion"));
        p.setAciertos(rs.getInt("aciertos"));
        p.setFallos(rs.getInt("fallos"));
        p.setTiempoEmpleado(rs.getInt("tiempo_empleado"));
        p.setFechaPartida(rs.getTimestamp("fecha_partida").toLocalDateTime().format(FORMATO_FECHA));
        p.setEsRetoDiario(rs.getBoolean("es_reto_diario"));
        return p;
    }
}
