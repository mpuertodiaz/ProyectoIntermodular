# backend/

API de MindSprint hecha con **Java Servlets** y **Maven**.

## Organización en capas

Cada clase tiene una sola responsabilidad. Una petición pasa por las capas en este orden:

```
Petición HTTP → Servlet → Servicio → DAO → MySQL
```

| Capa | Carpeta (`src/main/java/com/mindsprint/`) | Qué hace | Qué NO hace |
|---|---|---|---|
| Rutas y controlador | `servlets/` | Lee la petición (id, parámetros, JSON), llama al servicio y responde con el código HTTP | Reglas de negocio ni SQL |
| Servicio | `servicios/` | Valida los datos y aplica las reglas de negocio (RN-01, RN-02, RN-03) | Saber nada de HTTP ni escribir SQL |
| Acceso a datos | `dao/` | Habla con la base de datos con `PreparedStatement` | Decidir si algo está permitido |
| Modelo | `modelo/` | Clases que representan las tablas (`Partida`) | — |
| Utilidades | `util/` | `ConexionBD` (conexión con los datos del `.env`), `ErrorApi` (errores con su código) y `Respuesta` (leer y escribir JSON) | — |

## Clases principales

- `servlets/EstadoServlet.java`: `GET /api/estado` para comprobar que el servidor está arrancado.
- `servlets/PartidaServlet.java`: las cinco rutas de `/api/partidas` y el manejador de errores.
- `servicios/PartidaServicio.java`: validaciones y reglas de negocio de las partidas.
- `dao/PartidaDAO.java` y `dao/UsuarioDAO.java`: las consultas SQL.

Las rutas y las reglas que cubre cada una están en `docs/api.md`.

## Configuración

Los datos de la base de datos se leen del fichero `.env` de la raíz del proyecto, que **no se sube a GitHub**. Copia `.env.example` como `.env` y pon tu usuario y contraseña de MySQL.

## Arrancar

**Eclipse:** clic derecho en el proyecto → *Run As → Maven build…* → Goals: `jetty:run`.

**Consola:**
```bash
cd backend
mvn jetty:run
```

Cuando salga `Started Server`, la API está en http://localhost:8080/api/partidas.

Si después de actualizar el proyecto Eclipse marca errores en `import com.google.gson`, haz clic derecho en el proyecto → *Maven → Update Project…* para que descargue Gson.
