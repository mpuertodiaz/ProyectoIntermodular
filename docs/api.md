# API de MindSprint (Tarea 5)

En esta tarea hemos decidido con qué tecnología vamos a hacer el backend y hemos diseñado todas las rutas que va a tener nuestra API. Todavía no hemos programado el CRUD; eso lo haremos en el Sprint 2. De momento hemos dejado preparado un proyecto que arranca y responde a una ruta de prueba, para comprobar que todo funciona antes de empezar a programar.

## 1. Qué backend hemos elegido y por qué

Antes de decidirnos, comparamos tres opciones:

| Opción | Lenguaje | Lo que nos gustó | Lo que no nos convenció |
|---|---|---|---|
| **Java Servlets (Jakarta EE) + Jetty/Tomcat** | Java | Ya lo conocemos de Programación y lo hemos usado con JDBC en Acceso a Datos. Es más ligero que Spring y se entiende bien qué hace cada clase | Hay que hacer a mano algunas cosas, como convertir los datos a JSON o leer las rutas |
| Spring Boot | Java | Trae casi todo hecho: rutas, JSON y conexión a la base de datos | Necesita mucha configuración y hace muchas cosas "por debajo" que todavía no hemos visto en clase |
| Node.js + Express | JavaScript | Usaríamos el mismo lenguaje que en el frontend y se empieza muy rápido | Tendríamos que aprender un lenguaje de servidor nuevo |

Al final nos hemos quedado con **Java Servlets**, que es lo mismo que pusimos en la primera entrega (apartado 5.1), así que no hemos cambiado nada del stack. Lo elegimos por estos motivos:

- Los dos sabemos Java, así que podemos ayudarnos entre nosotros sin problema.
- Con JDBC y `PreparedStatement` cumplimos lo que dijimos en el apartado 3.2: proteger la aplicación contra la inyección SQL.
- Cada ruta de la API es un Servlet distinto, así que es fácil repartirnos el trabajo.

Para no complicarnos con las librerías, hemos usado **Maven**, que se encarga de descargarlas solo. También hemos añadido el plugin de **Jetty**, que nos permite arrancar el backend con un único comando (`mvn jetty:run`) sin tener que instalar Tomcat en cada ordenador. Si algún día queremos usar Tomcat 10.1, también podemos, porque el proyecto genera un `.war` normal.

### Comprobación de que el backend arranca

Hemos creado el proyecto en la carpeta `backend/` con una ruta de prueba. Si el servidor está funcionando, al entrar en esta dirección nos responde así:

```
GET http://localhost:8080/api/estado   →   { "ok": true }
```

Los pasos para arrancarlo están explicados en el `README.md` principal.

## 2. Diseño del CRUD

Hemos decidido que todas las rutas empiecen por `/api` y que el backend reciba y devuelva siempre los datos en **JSON**, porque es lo que mejor entiende el JavaScript del frontend.

Para que el frontend sepa si algo ha ido bien o mal, usamos estos códigos de respuesta. Cuando hay un error, la respuesta siempre tiene el mismo formato: `{ "error": "mensaje" }`.

| Código | Cuándo lo devolvemos |
|---|---|
| 200 | Todo ha ido bien |
| 201 | Se ha creado algo nuevo (un usuario, una partida…) |
| 400 | Los datos que nos han enviado no son correctos |
| 401 | El usuario no ha iniciado sesión o la contraseña es incorrecta |
| 404 | Lo que se busca no existe |
| 409 | Hay un conflicto, por ejemplo un email que ya está registrado |
| 500 | Ha fallado algo inesperado en el servidor. Solo devolvemos `{ "error": "Error interno del servidor" }`; el detalle del error se ve en la consola del servidor, nunca en la respuesta |

A continuación explicamos las rutas de cada entidad.

### 2.1 Usuarios

Estas rutas sirven para registrarse, iniciar sesión, ver el perfil y gestionar la cuenta. Corresponden sobre todo a la historia de usuario HU-01.

| Método | Ruta | Qué hace | Recibe | Devuelve | HU / RN |
|---|---|---|---|---|---|
| POST | `/api/usuarios` | Registra un usuario nuevo | username, email, password | 201 + usuario, 400 (contraseña no válida) o 409 (email repetido) | HU-01 |
| POST | `/api/login` | Inicia sesión | email, password | 200 + usuario o 401 | HU-01 |
| GET | `/api/usuarios/{id}` | Devuelve el perfil que se ve en el Dashboard: nivel, puntos y racha | — | 200 + usuario o 404 | HU-01, RN-03 |
| PUT | `/api/usuarios/{id}` | Cambia el username o la contraseña | username y/o password | 200, 400 o 404 | HU-01 |
| DELETE | `/api/usuarios/{id}` | Elimina la cuenta junto con todas sus partidas y logros | — | 200 o 404 | Apartado 3.1 |

Al registrarse, comprobaremos que la contraseña tiene como mínimo 8 caracteres, una mayúscula y un número, tal como dice la HU-01. La contraseña se guarda cifrada con BCrypt y nunca la devolvemos en el JSON. La ruta DELETE la hemos añadido para cumplir lo que dijimos en el apartado 3.1: que el usuario pueda borrar su cuenta y todos sus datos.

### 2.2 Minijuegos

Con estas rutas el frontend puede mostrar el catálogo de juegos y nosotros podemos gestionarlo. Corresponden a la HU-02.

| Método | Ruta | Qué hace | Recibe | Devuelve | HU / RN |
|---|---|---|---|---|---|
| GET | `/api/minijuegos` | Lista los minijuegos. Se puede filtrar por categoría con `?categoria=Memoria` | — | 200 + lista | HU-02 |
| GET | `/api/minijuegos/{id}` | Devuelve un minijuego con sus instrucciones | — | 200 o 404 | HU-02, CU 4.3 |
| POST | `/api/minijuegos` | Añade un minijuego nuevo al catálogo | nombre, categoria, descripcion, nivel_dificultad_base | 201 o 400 | HU-02 |
| PUT | `/api/minijuegos/{id}` | Modifica un minijuego | los mismos campos | 200, 400 o 404 | HU-02 |
| DELETE | `/api/minijuegos/{id}` | Borra un minijuego, pero solo si nadie lo ha jugado todavía | — | 200, 404 o 409 (tiene partidas) | HU-02 |

No dejamos borrar un minijuego que ya tiene partidas, porque se perderían las estadísticas de los usuarios que lo han jugado.

### 2.3 Partidas (la entidad principal) · programado en el Sprint 2

La partida es la parte más importante de la aplicación, porque es donde se aplican las tres reglas de negocio. En el Sprint 2 hemos programado sus cinco operaciones contra la base de datos real.

| Método | Ruta | Qué hace | Recibe | Devuelve | HU / RN |
|---|---|---|---|---|---|
| GET | `/api/partidas` | Lista todas las partidas, de la más reciente a la más antigua. Con `?usuario={id}` lista solo las de un usuario | — | 200 + lista. 400 si `usuario` no es un número | HU-02 |
| GET | `/api/partidas/{id}` | Devuelve una partida (pantalla de resumen) | — | 200 + partida. 404 si no existe. 400 si el id no es un número | HU-02 |
| POST | `/api/partidas` | Guarda la partida cuando el tiempo llega a 0 | id_usuario, id_minijuego, aciertos, fallos, tiempo_empleado | 201 + partida creada. 400 si faltan datos, no son válidos o el usuario o el minijuego no existen | HU-02, CU 4.3, **RN-01, RN-02, RN-03** |
| PUT | `/api/partidas/{id}` | Corrige los resultados de una partida | aciertos, fallos, tiempo_empleado | 200 + partida modificada. 400 o 404 | HU-02, **RN-02** |
| DELETE | `/api/partidas/{id}` | Borra una partida y resta sus puntos al usuario | — | 200 + mensaje. 404 si no existe | HU-02 |

**Cambio respecto al Sprint 1.** En el diseño dijimos que las partidas no tendrían PUT ni DELETE, para que nadie pudiera cambiar su puntuación. En el Sprint 2 la guía pide las cinco operaciones, así que las hemos añadido, pero sin perder esa protección:

- En el **PUT** solo se pueden cambiar los aciertos, los fallos y el tiempo. **La puntuación la vuelve a calcular el servidor** con la RN-02. Aunque alguien envíe una puntuación inventada, se ignora. Tampoco se puede cambiar el usuario, el minijuego ni si era el reto diario. Si la puntuación cambia, se suma o se resta la diferencia en los puntos totales del usuario.
- El **DELETE** resta al usuario los puntos de esa partida, para que su total siga cuadrando.

Qué hace el servidor en el `POST /api/partidas`:

1. Comprueba que vienen todos los datos, que los aciertos y los fallos no son negativos, que `tiempo_empleado` está entre 1 y 60 segundos, y que el usuario y el minijuego existen. Si algo falla, devuelve un 400.
2. **RN-02.** Calcula la puntuación con la fórmula `aciertos*100 - fallos*25 + (60 - tiempo_empleado)`. Si el resultado es negativo, guarda un 0. La puntuación la calcula siempre el servidor; si el frontend envía una, se ignora.
3. **RN-01.** Mira si el usuario ya tiene una partida marcada como reto diario ese día. Si no la tiene, esta partida es su reto del día (`es_reto_diario = true`). Si ya la tiene, se guarda como partida de práctica.
4. Guarda la partida en la tabla `partida`, suma los puntos a `puntos_totales` y recalcula el nivel (sube 1 cada 5000 puntos).
5. **RN-03.** Actualiza la racha: si jugó ayer, sube 1; si ya había jugado hoy, no cambia; si no, vuelve a 1. Si la racha llega a 7 días, le da el logro "Racha de 7 dias". También da los logros "Primera partida" y "Mil puntos" cuando toca.

### Dónde está programada cada regla

| Regla | Dónde se comprueba | Qué pasa si no se cumple |
|---|---|---|
| RN-01 · Reto diario | `PartidaServicio.crear()` | La partida se guarda igual, pero con `es_reto_diario = false` |
| RN-02 · Puntuación | `PartidaServicio.calcularPuntuacion()`, en POST y PUT | Si sale negativa se guarda 0. Se ignora cualquier puntuación que mande el frontend |
| RN-03 · Racha e insignia | `PartidaServicio.actualizarRacha()` y `comprobarLogros()` | La insignia solo se da al llegar a 7 días seguidos |

### 2.4 Logros

| Método | Ruta | Qué hace | Recibe | Devuelve | HU / RN |
|---|---|---|---|---|---|
| GET | `/api/logros` | Lista todos los logros que existen | — | 200 + lista | RN-03 |
| GET | `/api/usuarios/{id}/logros` | Lista los logros que ha conseguido un usuario | — | 200 + lista o 404 | RN-03 |

Los logros no tienen POST porque el usuario no los crea: el backend los da automáticamente al guardar una partida, cuando se cumple la condición de cada uno.

### 2.5 Ranking y estadísticas

Estas rutas no forman parte del CRUD como tal, pero las necesitamos para las pantallas de Clasificación y de Estadísticas que diseñamos en Figma.

| Método | Ruta | Qué hace | Devuelve | HU / RN |
|---|---|---|---|---|
| GET | `/api/ranking` | Devuelve los 5 usuarios con más puntos | 200 + lista | Pantalla de Clasificación |
| GET | `/api/ranking/reto-diario?fecha=2026-11-10` | Devuelve el ranking del reto de un día concreto. Si no se indica fecha, el de hoy | 200 + lista | RN-01 |
| GET | `/api/usuarios/{id}/estadisticas` | Devuelve las partidas jugadas, el % de aciertos y la mejor puntuación | 200 o 404 | Pantalla de Estadísticas |

## 3. Ejemplos de JSON del POST de partidas

Para que quede claro cómo se van a comunicar el frontend y el backend, hemos preparado un ejemplo completo de cómo se guarda una partida.

### Lo que envía el frontend

Cuando termina el tiempo, el frontend envía solo los datos de la partida. No envía la puntuación, porque la calcula el servidor.

```http
POST /api/partidas
Content-Type: application/json
```
```json
{
  "id_usuario": 1,
  "id_minijuego": 3,
  "aciertos": 11,
  "fallos": 0,
  "tiempo_empleado": 52
}
```

### Lo que responde el backend si todo va bien (201 Created)

El backend devuelve la partida ya guardada, con la puntuación calculada, si cuenta como reto diario, la racha actualizada y los logros nuevos que se hayan conseguido. Con esto el frontend puede pintar directamente la pantalla de resumen.

```json
{
  "id_partida": 17,
  "id_usuario": 1,
  "id_minijuego": 3,
  "aciertos": 11,
  "fallos": 0,
  "tiempo_empleado": 52,
  "puntuacion": 1108,
  "es_reto_diario": true,
  "fecha_partida": "2026-11-11T18:40:00",
  "racha_actual": 7,
  "logros_nuevos": ["Racha de 7 dias"]
}
```

La puntuación sale de aplicar la RN-02: `11*100 - 0*25 + (60 - 52) = 1108`.

### Lo que responde el backend si hay un error (400 Bad Request)

Si los datos no son válidos, el backend responde con un mensaje que el frontend puede mostrar al usuario:

```json
{ "error": "El tiempo empleado debe estar entre 1 y 60 segundos" }
```

### Lo que responde el backend al borrar (DELETE /api/partidas/17)

```json
{ "mensaje": "Partida 17 borrada" }
```

### Otro ejemplo: registro de un usuario (POST /api/usuarios)

También hemos preparado un ejemplo del registro. Esto es lo que envía el frontend:

```json
{ "username": "ana_sprint", "email": "ana.garcia@example.com", "password": "Prueba123" }
```

Y si ese email ya está registrado, el backend responde con un 409:

```json
{ "error": "Ya existe una cuenta con ese email" }
```
