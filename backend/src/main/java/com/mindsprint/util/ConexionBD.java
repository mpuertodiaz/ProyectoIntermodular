package com.mindsprint.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Conexión con la base de datos MySQL.
 * Los datos de conexión se leen con la clase Config (fichero .env o variables de entorno).
 * La usan todas las clases DAO.
 */
public class ConexionBD {

    static {
        // Dentro del servidor (Jetty/Tomcat) hay que cargar el driver a mano,
        // si no da el error "No suitable driver found"
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("No se encuentra el driver de MySQL: " + e.getMessage());
        }
    }

    public static Connection getConexion() throws SQLException {
        String host = Config.get("DB_HOST", "localhost");
        String puerto = Config.get("DB_PORT", "3306");
        String nombre = Config.get("DB_NAME", "mindsprint");
        String usuario = Config.get("DB_USER", "root");
        String password = Config.get("DB_PASSWORD", "");

        String url = "jdbc:mysql://" + host + ":" + puerto + "/" + nombre;

        // Parámetros extra de la conexión. En local se deja vacío; en producción
        // la base de datos en la nube exige conexión cifrada (ver docs/despliegue.md)
        String parametros = Config.get("DB_PARAMETROS", "");
        if (!parametros.isEmpty()) {
            url = url + "?" + parametros;
        }
        return DriverManager.getConnection(url, usuario, password);
    }
}
