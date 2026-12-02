# Pruebas de la API con Thunder Client

En esta carpeta está la colección de pruebas de la API de MindSprint para **Thunder Client**, la extensión de Visual Studio Code.

| Fichero | Qué es |
|---|---|
| `mindsprint_collection.json` | La colección: 20 peticiones con sus tests |
| `mindsprint_env.json` | El entorno `desarrollo`, con la variable `baseUrl = http://localhost:8080` |
| `run_all_1.png` y `run_all_2.png` | Capturas de la ejecución completa (Run All): 20 peticiones y todos los tests en verde |

## Qué se prueba

La colección tiene dos carpetas:

- **Estado**: comprueba que el servidor está arrancado (`GET /api/estado`).
- **Partidas**: las cinco rutas de la entidad principal. Para cada ruta hay peticiones que deben funcionar y peticiones que deben fallar (las que empiezan por `ERROR -`).

| Ruta | Casos correctos | Casos de error |
|---|---|---|
| `GET /api/partidas` | Listar todas y listar las de un usuario | Usuario que no es un número (400) |
| `GET /api/partidas/{id}` | Obtener la partida 1 | Partida que no existe (404) e id que no es un número (400) |
| `POST /api/partidas` | Crear partida (RN-02) y segunda partida del día (RN-01 y RN-02) | Faltan datos, más de 60 segundos, usuario que no existe y JSON mal escrito (400) |
| `PUT /api/partidas/{id}` | Modificar partida (RN-02 recalcula la puntuación) | Partida que no existe (404) y faltan datos (400) |
| `DELETE /api/partidas/{id}` | Borrar partida | Partida que ya no existe (404) e id que no es un número (400) |

Cada petición tiene tests: como mínimo el código de respuesta y, además, algún campo del JSON (la puntuación, el mensaje de error…).

Las peticiones de crear partida guardan el id que devuelve la base de datos en las variables `idPartida` e `idPartida2`. Las de modificar y borrar usan esas variables, así que no hay que cambiar ningún id a mano. La última petición borra la partida de prueba que queda, así que **la colección se puede ejecutar todas las veces que haga falta** y la base de datos se queda como estaba.

## Cómo usarla

1. Arranca MySQL y crea la base de datos con `database/schema.sql` y `database/datos_prueba.sql`.
2. Arranca el backend (`mvn jetty:run`, ver el README principal).
3. En VS Code, abre Thunder Client (el icono del rayo).
4. Pestaña **Collections** → menú (≡) → **Import** → elige `mindsprint_collection.json`.
5. Pestaña **Env** → menú (≡) → **New Environment**, llamado `desarrollo`, con la variable `baseUrl` y el valor `http://localhost:8080`. Tiene que quedar marcado con la estrella ★, que indica que es el entorno activo.

   La guía usa el nombre `local`, pero la versión actual de Thunder Client reserva los nombres `local` y `global` para sus entornos internos, así que hemos usado `desarrollo`. El fichero `mindsprint_env.json` es ese entorno exportado.
6. En la colección **MindSprint**, pulsa los tres puntos (…) → **Run All**.

Todos los tests tienen que salir en verde.
