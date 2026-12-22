package com.mindsprint.servicios;

import com.mindsprint.dao.PartidaDAO;
import com.mindsprint.dao.UsuarioDAO;
import com.mindsprint.modelo.Partida;
import com.mindsprint.util.ErrorApi;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Lógica de las partidas: validaciones y reglas de negocio.
 * No sabe nada de peticiones HTTP (eso es del Servlet)
 * ni escribe SQL (eso es de los DAO).
 */
public class PartidaServicio {

    // Ids de los logros en la tabla "logro" (datos_prueba.sql)
    private static final int LOGRO_PRIMERA_PARTIDA = 1;
    private static final int LOGRO_RACHA_7_DIAS = 2;
    private static final int LOGRO_MIL_PUNTOS = 3;

    private final PartidaDAO partidaDAO = new PartidaDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    // ===================== CONSULTAS =====================

    public List<Partida> listar(Integer idUsuario) throws SQLException {
        if (idUsuario == null) {
            return partidaDAO.listar();
        }
        return partidaDAO.listarPorUsuario(idUsuario);
    }

    /**
     * Partidas de un usuario con el nombre y la categoría de cada minijuego (JOIN).
     * Se usa en GET /api/usuarios/{id}/partidas y en el historial del frontend.
     */
    public List<Partida> listarConMinijuego(int idUsuario) throws SQLException {
        if (!usuarioDAO.existe(idUsuario)) {
            throw new ErrorApi(404, "Usuario no encontrado");
        }
        return partidaDAO.listarConMinijuegoPorUsuario(idUsuario);
    }

    public Partida obtener(int id) throws SQLException {
        Partida partida = partidaDAO.buscarPorId(id);
        if (partida == null) {
            throw new ErrorApi(404, "Partida no encontrada");
        }
        return partida;
    }

    // ===================== CREAR =====================

    /**
     * Guarda una partida terminada.
     * La partida se guarda siempre a nombre del usuario que ha iniciado sesión (el del token),
     * aunque en el JSON venga otro id_usuario: así nadie puede guardar partidas en nombre de otro.
     * Aplica RN-02 (puntuación), RN-01 (reto diario) y RN-03 (racha y logros).
     */
    public Partida crear(Partida datos, int idUsuarioSesion) throws SQLException {
        // Datos obligatorios
        if (datos.getIdMinijuego() == null) {
            throw new ErrorApi(400, "Faltan datos: id_minijuego es obligatorio");
        }
        validarResultados(datos);

        datos.setIdUsuario(idUsuarioSesion);
        if (!usuarioDAO.existe(idUsuarioSesion)) {
            throw new ErrorApi(404, "El usuario de la sesión ya no existe");
        }
        // Integridad: la partida tiene que ser de un minijuego que exista
        if (!partidaDAO.existeMinijuego(datos.getIdMinijuego())) {
            throw new ErrorApi(404, "El minijuego indicado no existe");
        }

        LocalDate hoy = LocalDate.now();

        // RN-02: la puntuación la calcula siempre el servidor.
        // Si el frontend manda una puntuación, la ignoramos.
        datos.setPuntuacion(calcularPuntuacion(datos.getAciertos(), datos.getFallos(), datos.getTiempoEmpleado()));

        // RN-01: solo la primera partida del día cuenta para el Reto Diario
        boolean yaTieneReto = partidaDAO.tieneRetoDiario(datos.getIdUsuario(), hoy);
        datos.setEsRetoDiario(!yaTieneReto);

        // Guardamos la partida y sumamos los puntos al usuario
        int idNuevo = partidaDAO.insertar(datos);
        usuarioDAO.sumarPuntos(datos.getIdUsuario(), datos.getPuntuacion());

        // RN-03: racha de días seguidos y logros
        int racha = actualizarRacha(datos.getIdUsuario(), hoy);
        List<String> logrosNuevos = comprobarLogros(datos.getIdUsuario(), racha, datos.getPuntuacion());

        // Devolvemos la partida tal como ha quedado en la base de datos
        Partida creada = partidaDAO.buscarPorId(idNuevo);
        creada.setRachaActual(racha);
        creada.setLogrosNuevos(logrosNuevos);
        return creada;
    }

    // ===================== MODIFICAR =====================

    /**
     * Corrige los resultados de una partida (aciertos, fallos y tiempo).
     * La puntuación se vuelve a calcular con RN-02, así que no se puede
     * poner una puntuación inventada. El usuario, el minijuego y el reto
     * diario no se pueden cambiar.
     */
    public Partida modificar(int id, Partida datos) throws SQLException {
        validarResultados(datos);

        Partida antigua = obtener(id);   // lanza 404 si no existe

        int nuevaPuntuacion = calcularPuntuacion(datos.getAciertos(), datos.getFallos(), datos.getTiempoEmpleado());

        Partida modificada = new Partida();
        modificada.setIdPartida(id);
        modificada.setAciertos(datos.getAciertos());
        modificada.setFallos(datos.getFallos());
        modificada.setTiempoEmpleado(datos.getTiempoEmpleado());
        modificada.setPuntuacion(nuevaPuntuacion);
        partidaDAO.actualizar(modificada);

        // Ajustamos los puntos del usuario con la diferencia
        int diferencia = nuevaPuntuacion - antigua.getPuntuacion();
        usuarioDAO.sumarPuntos(antigua.getIdUsuario(), diferencia);

        return partidaDAO.buscarPorId(id);
    }

    // ===================== BORRAR =====================

    /** Borra una partida y resta sus puntos al usuario. */
    public void borrar(int id) throws SQLException {
        Partida partida = obtener(id);   // lanza 404 si no existe

        partidaDAO.borrar(id);
        usuarioDAO.sumarPuntos(partida.getIdUsuario(), -partida.getPuntuacion());
    }

    // ===================== REGLAS DE NEGOCIO =====================

    /**
     * RN-02: aciertos * 100 - fallos * 25 + segundos que han sobrado.
     * Nunca puede ser negativa.
     */
    public int calcularPuntuacion(int aciertos, int fallos, int tiempoEmpleado) {
        int segundosSobrantes = 60 - tiempoEmpleado;
        int puntuacion = aciertos * 100 - fallos * 25 + segundosSobrantes;

        if (puntuacion < 0) {
            puntuacion = 0;
        }
        return puntuacion;
    }

    /**
     * RN-03: actualiza la racha de días seguidos.
     * - Si ya jugó hoy, la racha no cambia.
     * - Si jugó ayer, la racha sube 1.
     * - Si no, empieza de nuevo en 1.
     */
    private int actualizarRacha(int idUsuario, LocalDate hoy) throws SQLException {
        LocalDate ultimoDia = usuarioDAO.obtenerUltimoDiaJugado(idUsuario);
        int racha = usuarioDAO.obtenerRacha(idUsuario);

        if (ultimoDia != null && ultimoDia.equals(hoy)) {
            return racha;
        }

        if (ultimoDia != null && ultimoDia.equals(hoy.minusDays(1))) {
            racha = racha + 1;
        } else {
            racha = 1;
        }

        usuarioDAO.actualizarRacha(idUsuario, racha, hoy);
        return racha;
    }

    /** Da los logros que se hayan conseguido con esta partida. */
    private List<String> comprobarLogros(int idUsuario, int racha, int puntuacion) throws SQLException {
        List<String> nuevos = new ArrayList<>();

        if (usuarioDAO.darLogro(idUsuario, LOGRO_PRIMERA_PARTIDA)) {
            nuevos.add("Primera partida");
        }
        // RN-03: la insignia solo se da al llegar a 7 días seguidos
        if (racha >= 7 && usuarioDAO.darLogro(idUsuario, LOGRO_RACHA_7_DIAS)) {
            nuevos.add("Racha de 7 dias");
        }
        if (puntuacion >= 1000 && usuarioDAO.darLogro(idUsuario, LOGRO_MIL_PUNTOS)) {
            nuevos.add("Mil puntos");
        }
        return nuevos;
    }

    // ===================== VALIDACIONES =====================

    /** Comprueba aciertos, fallos y tiempo (se usa en POST y PUT). */
    private void validarResultados(Partida datos) {
        if (datos.getAciertos() == null || datos.getFallos() == null || datos.getTiempoEmpleado() == null) {
            throw new ErrorApi(400, "Faltan datos: aciertos, fallos y tiempo_empleado son obligatorios");
        }
        if (datos.getAciertos() < 0 || datos.getFallos() < 0) {
            throw new ErrorApi(400, "Los aciertos y los fallos no pueden ser negativos");
        }
        if (datos.getTiempoEmpleado() < 1 || datos.getTiempoEmpleado() > 60) {
            throw new ErrorApi(400, "El tiempo empleado debe estar entre 1 y 60 segundos");
        }
    }
}
