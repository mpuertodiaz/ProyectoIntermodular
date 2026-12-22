package com.mindsprint.dao;

import com.mindsprint.modelo.Usuario;
import com.mindsprint.util.ConexionBD;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Acceso a datos de la tabla "usuario":
 * registro e inicio de sesión (Sprint 3) y los puntos, la racha y los logros
 * que se actualizan al guardar partidas (Sprint 2).
 */
public class UsuarioDAO {

    // Formato de las fechas en el JSON: 2026-11-11T18:40:00
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private static final String COLUMNAS =
            "id_usuario, username, email, rol, fecha_registro, nivel_general, "
            + "puntos_totales, racha_actual, ultimo_dia_jugado";

    // ===================== REGISTRO E INICIO DE SESIÓN =====================

    /** Crea un usuario nuevo con rol "usuario" y devuelve su id. */
    public int insertar(String username, String email, String passwordHash) throws SQLException {
        String sql = "INSERT INTO usuario (username, email, password_hash) VALUES (?, ?, ?)";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, username);
            ps.setString(2, email);
            ps.setString(3, passwordHash);
            ps.executeUpdate();

            try (ResultSet claves = ps.getGeneratedKeys()) {
                claves.next();
                return claves.getInt(1);
            }
        }
    }

    /** Devuelve el usuario (sin la contraseña) o null si no existe. */
    public Usuario buscarPorId(int idUsuario) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM usuario WHERE id_usuario = ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return leerUsuario(rs);
                }
                return null;
            }
        }
    }

    /**
     * Busca un usuario por su email para el login.
     * Es el único método que lee la contraseña cifrada, porque hace falta compararla.
     */
    public Usuario buscarPorEmailConPassword(String email) throws SQLException {
        String sql = "SELECT " + COLUMNAS + ", password_hash FROM usuario WHERE email = ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuario usuario = leerUsuario(rs);
                    usuario.setPasswordHash(rs.getString("password_hash"));
                    return usuario;
                }
                return null;
            }
        }
    }

    /** ¿Hay ya un usuario con ese email? */
    public boolean existeEmail(String email) throws SQLException {
        return contar("SELECT COUNT(*) FROM usuario WHERE email = ?", email) > 0;
    }

    /** ¿Hay ya un usuario con ese alias? */
    public boolean existeUsername(String username) throws SQLException {
        return contar("SELECT COUNT(*) FROM usuario WHERE username = ?", username) > 0;
    }

    // ===================== PARTIDAS: PUNTOS, RACHA Y LOGROS =====================

    /** ¿Existe el usuario? */
    public boolean existe(int idUsuario) throws SQLException {
        String sql = "SELECT COUNT(*) FROM usuario WHERE id_usuario = ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    /**
     * Suma (o resta, si es negativo) puntos al usuario y recalcula su nivel.
     * El nivel sube 1 cada 5000 puntos.
     */
    public void sumarPuntos(int idUsuario, int puntos) throws SQLException {
        String sql = "UPDATE usuario SET puntos_totales = GREATEST(0, puntos_totales + ?), "
                + "nivel_general = 1 + puntos_totales DIV 5000 WHERE id_usuario = ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, puntos);
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
        }
    }

    /** Último día que jugó el usuario (null si nunca ha jugado). */
    public LocalDate obtenerUltimoDiaJugado(int idUsuario) throws SQLException {
        String sql = "SELECT ultimo_dia_jugado FROM usuario WHERE id_usuario = ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getDate("ultimo_dia_jugado") != null) {
                    return rs.getDate("ultimo_dia_jugado").toLocalDate();
                }
                return null;
            }
        }
    }

    /** Racha actual del usuario. */
    public int obtenerRacha(int idUsuario) throws SQLException {
        String sql = "SELECT racha_actual FROM usuario WHERE id_usuario = ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt("racha_actual");
            }
        }
    }

    /** Guarda la nueva racha y el día en que ha jugado. */
    public void actualizarRacha(int idUsuario, int racha, LocalDate dia) throws SQLException {
        String sql = "UPDATE usuario SET racha_actual = ?, ultimo_dia_jugado = ? WHERE id_usuario = ?";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, racha);
            ps.setDate(2, Date.valueOf(dia));
            ps.setInt(3, idUsuario);
            ps.executeUpdate();
        }
    }

    /**
     * Da un logro al usuario si todavía no lo tenía.
     * Devuelve true si es nuevo. INSERT IGNORE no hace nada si ya lo tenía,
     * porque la clave primaria de usuario_logro es (id_usuario, id_logro).
     */
    public boolean darLogro(int idUsuario, int idLogro) throws SQLException {
        String sql = "INSERT IGNORE INTO usuario_logro (id_usuario, id_logro) VALUES (?, ?)";

        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idLogro);
            return ps.executeUpdate() > 0;
        }
    }

    // ===================== MÉTODOS PRIVADOS =====================

    private int contar(String sql, String valor) throws SQLException {
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, valor);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private Usuario leerUsuario(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setIdUsuario(rs.getInt("id_usuario"));
        u.setUsername(rs.getString("username"));
        u.setEmail(rs.getString("email"));
        u.setRol(rs.getString("rol"));
        u.setFechaRegistro(rs.getTimestamp("fecha_registro").toLocalDateTime().format(FORMATO_FECHA));
        u.setNivelGeneral(rs.getInt("nivel_general"));
        u.setPuntosTotales(rs.getInt("puntos_totales"));
        u.setRachaActual(rs.getInt("racha_actual"));
        if (rs.getDate("ultimo_dia_jugado") != null) {
            u.setUltimoDiaJugado(rs.getDate("ultimo_dia_jugado").toString());
        }
        return u;
    }
}
