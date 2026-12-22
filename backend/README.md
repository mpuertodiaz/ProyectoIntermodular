# backend/

API de MindSprint hecha con **Java Servlets** y **Maven**.

## Organización en capas

Cada clase tiene una sola responsabilidad. Una petición pasa por las capas en este orden:

```
Petición HTTP → FiltroApi (CORS y token) → Servlet (permisos) → Servicio → DAO → MySQL
```

| Capa | Carpeta (`src/main/java/com/mindsprint/`) | Qué hace | Qué NO hace |
|---|---|---|---|
| Filtro | `filtros/` | Antes de cada petición a `/api/*`: añade las cabeceras CORS y, si viene un token, lo comprueba y guarda quién es el usuario | Decidir los permisos de cada ruta |
| Rutas y controlador | `servlets/` | Lee la petición (id, parámetros, JSON), llama al servicio y responde con el código HTTP | Reglas de negocio ni SQL |
| Servicio | `servicios/` | Valida los datos y aplica las reglas de negocio (RN-01, RN-02, RN-03) | Saber nada de HTTP ni escribir SQL |
| Acceso a datos | `dao/` | Habla con la base de datos con `PreparedStatement` | Decidir si algo está permitido |
| Modelo | `modelo/` | Clases que representan las tablas (`Partida`, `Usuario`, `Minijuego`) y los datos del login (`Credenciales`) | — |
| Utilidades | `util/` | `Config` (lee el `.env` o las variables de entorno), `ConexionBD`, `ErrorApi` (errores con su código), `Respuesta` (JSON y manejador de errores), `Token` (JWT), `Sesion` y `UsuarioSesion` (permisos) | — |

## Clases principales

- `servlets/EstadoServlet.java`: `GET /api/estado` para comprobar que el servidor está arrancado.
- `filtros/FiltroApi.java`: CORS y comprobación del token.
- `servlets/AuthServlet.java`: registro, login y `/api/auth/yo`.
- `servlets/PartidaServlet.java`: las cinco rutas de `/api/partidas`, con sus permisos.
- `servlets/MinijuegoServlet.java`: CRUD de minijuegos (leer público; modificar, solo el admin).
- `servlets/UsuarioServlet.java`: `/api/usuarios/{id}/partidas`, el historial con `JOIN`.
- `servicios/`: `AuthServicio` (BCrypt y token), `PartidaServicio` (RN-01, RN-02 y RN-03) y `MinijuegoServicio`.
- `dao/`: `PartidaDAO`, `UsuarioDAO` y `MinijuegoDAO`, con las consultas SQL.

Las rutas y las reglas que cubre cada una están en `docs/api.md`.

## Configuración

Los datos de la base de datos y la clave `JWT_SECRET` se leen del fichero `.env` de la raíz del proyecto, que **no se sube a GitHub**. Copia `.env.example` como `.env` y rellénalo (las variables están explicadas en el README principal). Sin `JWT_SECRET`, el login da error 500.

## Arrancar

**Eclipse:** clic derecho en el proyecto → *Run As → Maven build…* → Goals: `jetty:run`.

**Consola:**
```bash
cd backend
mvn jetty:run
```

Cuando salga `Started Server`, la API está en http://localhost:8080/api/partidas.

Si después de actualizar el proyecto Eclipse marca errores en `import com.google.gson`, haz clic derecho en el proyecto → *Maven → Update Project…* para que descargue Gson.
