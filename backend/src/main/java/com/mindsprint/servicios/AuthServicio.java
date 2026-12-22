package com.mindsprint.servicios;

import com.mindsprint.dao.UsuarioDAO;
import com.mindsprint.modelo.Credenciales;
import com.mindsprint.modelo.Usuario;
import com.mindsprint.util.ErrorApi;
import com.mindsprint.util.Token;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;

/**
 * Registro e inicio de sesión (HU-01).
 *
 * - La contraseña nunca se guarda tal cual: se guarda su hash BCrypt (irreversible).
 * - Al iniciar sesión se compara la contraseña con el hash y, si es correcta,
 *   se entrega un token JWT que el frontend envía en cada petición.
 */
public class AuthServicio {

    private static final int COSTE_BCRYPT = 10;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    /** Crea un usuario nuevo con rol "usuario". */
    public Usuario registrar(Credenciales datos) throws SQLException {
        String username = datos.getUsername();
        String email = datos.getEmail();
        String password = datos.getPassword();

        if (estaVacio(username) || estaVacio(email) || estaVacio(password)) {
            throw new ErrorApi(400, "Alias, email y contraseña son obligatorios");
        }
        username = username.trim();
        email = email.trim().toLowerCase();

        if (username.length() < 3 || username.length() > 30) {
            throw new ErrorApi(400, "El alias debe tener entre 3 y 30 caracteres");
        }
        if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new ErrorApi(400, "El email no tiene un formato válido");
        }
        // HU-01: mínimo 8 caracteres, una mayúscula y un número
        if (password.length() < 8 || !password.matches(".*[A-Z].*") || !password.matches(".*[0-9].*")) {
            throw new ErrorApi(400, "La contraseña debe tener mínimo 8 caracteres, una mayúscula y un número");
        }
        if (usuarioDAO.existeEmail(email)) {
            throw new ErrorApi(409, "Ya existe una cuenta con ese email");
        }
        if (usuarioDAO.existeUsername(username)) {
            throw new ErrorApi(409, "Ese alias ya está en uso");
        }

        String passwordHash = BCrypt.hashpw(password, BCrypt.gensalt(COSTE_BCRYPT));
        int idNuevo = usuarioDAO.insertar(username, email, passwordHash);
        return usuarioDAO.buscarPorId(idNuevo);
    }

    /**
     * Comprueba email y contraseña y devuelve el token y los datos del usuario.
     * Si falla el email o la contraseña damos el mismo mensaje, para no decir
     * a un atacante qué emails existen.
     */
    public RespuestaLogin login(Credenciales datos) throws SQLException {
        if (estaVacio(datos.getEmail()) || estaVacio(datos.getPassword())) {
            throw new ErrorApi(400, "Email y contraseña son obligatorios");
        }

        Usuario usuario = usuarioDAO.buscarPorEmailConPassword(datos.getEmail().trim().toLowerCase());
        boolean correcto = usuario != null && BCrypt.checkpw(datos.getPassword(), usuario.getPasswordHash());
        if (!correcto) {
            throw new ErrorApi(401, "Email o contraseña incorrectos");
        }

        String token = Token.crear(usuario.getIdUsuario(), usuario.getRol());
        return new RespuestaLogin(token, usuario);
    }

    /** Datos del usuario que ha iniciado sesión (GET /api/auth/yo). */
    public Usuario yo(int idUsuario) throws SQLException {
        Usuario usuario = usuarioDAO.buscarPorId(idUsuario);
        if (usuario == null) {
            throw new ErrorApi(401, "El usuario de la sesión ya no existe");
        }
        return usuario;
    }

    private boolean estaVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    /** Lo que devuelve el login: { "token": "...", "usuario": { ... } } */
    public static class RespuestaLogin {
        private final String token;
        private final Usuario usuario;

        public RespuestaLogin(String token, Usuario usuario) {
            this.token = token;
            this.usuario = usuario;
        }
    }
}
