# Pruebas de la API con Thunder Client

En esta carpeta está la colección de pruebas de la API de MindSprint para **Thunder Client**, la extensión de Visual Studio Code. En el Sprint 3 la hemos ampliado: ahora casi todas las rutas piden iniciar sesión, así que la colección empieza haciendo login y guarda los tokens sola.

| Fichero | Qué es |
|---|---|
| `mindsprint_collection.json` | La colección: 49 peticiones con 107 tests |
| `mindsprint_env.json` | El entorno `desarrollo`, con `baseUrl = http://localhost:8080` y las variables que rellenan los tests |
| `run_all_sprint3.png` | Captura de la ejecución completa (Run All) del Sprint 3 |
| `run_all_1.png` y `run_all_2.png` | Capturas del Run All del Sprint 2 |

## Qué se prueba

Las carpetas se ejecutan en este orden:

| Carpeta | Qué comprueba |
|---|---|
| **Auth** (la primera) | Login del usuario y del administrador (guardan `{{token}}` y `{{tokenAdmin}}`), login con contraseña incorrecta (**401**), registro con email repetido (**409**), registro con contraseña débil (**400**) y `/api/auth/yo` con y sin sesión |
| **Estado** | Que el servidor está arrancado |
| **Partidas** | Las cinco rutas del Sprint 2, ahora con token. Además: sin sesión (**401**), un usuario que pide las partidas de otro (**403**), un usuario que intenta modificar o borrar (**403**) y el administrador haciéndolo (**200**), y un minijuego que no existe (**404**) |
| **Minijuegos** | El CRUD de la entidad relacionada: leer sin sesión, crear sin sesión (**401**), crear como usuario (**403**), crear, modificar y borrar como administrador, nombre repetido (**409**) y borrar un minijuego con partidas (**409**) |
| **Usuarios** | La ruta con `JOIN` (`/api/usuarios/{id}/partidas`): el propio usuario (**200**), el historial de otro (**403**), el administrador (**200**) y un usuario que no existe (**404**) |

Las peticiones que empiezan por `ERROR` son las que deben fallar, con el código que indica su nombre.

### Cómo se usa el token

1. **Login usuario** tiene en su pestaña *Tests* dos filas de tipo **Set Env Variable**:
   - `json.token` → `{{token}}`;
   - `json.usuario.id_usuario` → `{{idUsuario}}`.
2. **Login admin** guarda `json.token` en `{{tokenAdmin}}`.
3. Cada petición protegida lleva en su pestaña **Auth → Bearer** el valor `{{token}}`, o `{{tokenAdmin}}` si es una acción de administrador. Las pruebas de **401** tienen **Auth → None**.

Las peticiones de crear partidas y minijuegos también guardan el id que devuelve la base de datos (`{{idPartida}}`, `{{idPartida2}}` y `{{idMinijuego}}`). Las de modificar y borrar usan esas variables, y al final se borra todo lo que se ha creado. Así **la colección se puede ejecutar todas las veces que haga falta** y la base de datos se queda como estaba.

## Cómo usarla

1. Ejecuta `database/schema.sql` y `database/datos_prueba.sql`, para partir siempre de los mismos datos.
2. Arranca el backend (`mvn jetty:run`).
3. En Thunder Client, si tienes la colección del Sprint 2, bórrala (**…** → **Delete**). Después: **Collections** → **≡** → **Import** → `mindsprint_collection.json`.
4. Pestaña **Env**: el entorno `desarrollo` con la variable `baseUrl = http://localhost:8080`, marcado con la estrella ★ (activo). Las variables `token`, `tokenAdmin` y los ids se rellenan solas al ejecutar.

   La guía usa el nombre `local`, pero la versión actual de Thunder Client reserva `local` y `global` para sus entornos internos, así que lo hemos llamado `desarrollo`.
5. En la colección **MindSprint**, pulsa **…** → **Run All**. Tienen que salir todas las peticiones en verde.
