package com.mindsprint.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Lee la configuración del proyecto (base de datos, clave del token, dirección del frontend).
 *
 * - En nuestro ordenador los valores están en el fichero .env de la raíz del proyecto.
 * - En el servidor de producción no hay .env: los valores se ponen como variables
 *   de entorno en el panel del servicio (ver docs/despliegue.md).
 *
 * Por eso primero se mira la variable de entorno y, si no existe, el .env.
 */
public class Config {

    private static final Properties ficheroEnv = new Properties();

    static {
        // El backend se arranca desde la carpeta backend/, por eso el .env está en ../
        try (FileInputStream fichero = new FileInputStream("../.env")) {
            ficheroEnv.load(fichero);
        } catch (IOException e) {
            System.out.println("No se ha encontrado el fichero .env (en producción es normal): " + e.getMessage());
        }
    }

    public static String get(String nombre, String valorPorDefecto) {
        String valor = System.getenv(nombre);
        if (valor == null || valor.isEmpty()) {
            valor = ficheroEnv.getProperty(nombre, valorPorDefecto);
        }
        return valor;
    }
}
