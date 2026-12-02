package com.mindsprint.dao;

import com.mindsprint.util.ConexionBD;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Acceso a datos del usuario que necesitamos al guardar partidas:
 * puntos, nivel, racha y logros.
 * (El CRUD completo de usuarios se hará en el Sprint 3.)
 */
public class UsuarioDAO {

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
}
