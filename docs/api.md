# API de MindSprint

Este documento explica cómo funciona la API de MindSprint: qué backend usamos, cómo protegemos las rutas con inicio de sesión y roles, y qué hace cada ruta, quién puede usarla y qué responde. Lo empezamos en el Sprint 1 con el diseño, en el Sprint 2 programamos el CRUD de las partidas y en el **Sprint 3** hemos añadido el inicio de sesión, los roles y las entidades relacionadas.

## 1. Qué backend hemos elegido y por qué

Antes de decidirnos, comparamos tres opciones:

| Opción | Lenguaje | Lo que nos gustó | Lo que no nos convenció |
|---|---|---|---|
| **Java Servlets (Jakarta EE) + Jetty/Tomcat** | Java | Ya lo conocemos de Programación y lo hemos usado con JDBC en Acceso a Datos. Es más ligero que Spring y se entiende bien qué hace cada clase | Hay que hacer a mano algunas cosas, como convertir los datos a JSON o leer las rutas |
| Spring Boot | Java | Trae casi todo hecho: rutas, JSON y conexión a la base de datos | Necesita mucha configuración y hace muchas cosas "por debajo" que todavía no hemos visto en clase |
| Node.js + Express | JavaScript | Usaríamos el mismo lenguaje que en el frontend y se empieza muy rápido | Tendríamos que aprender un lenguaje de servidor nuevo |

Nos hemos quedado con **Java Servlets**, que es lo mismo que pusimos en la primera entrega (apartado 5.1). Lo elegimos porque los dos sabemos Java, porque con JDBC y `PreparedStatement` cumplimos lo que dijimos en el apartado 3.2 sobre la inyección SQL, y porque cada ruta es un Servlet distinto, así que es fácil repartirnos el trabajo.

Usamos **Maven** para las librerías y el plugin de **Jetty** para arrancar el backend con un solo comando (`mvn jetty:run`).

**Base de datos.** La guía del Sprint 3 propone pasar a MongoDB, pero también deja seguir con MySQL hablándolo con el profesor. Nosotros **seguimos con MySQL**: todo el Sprint 2 (rutas, reglas de negocio y capas) ya funcionaba con MySQL, y lo que pide el sprint es lo mismo, cambiando `populate()` por un `JOIN`.

### Comprobación de que el backend arranca

```
GET http://localhost:8080/api/estado   →   { "ok": true }
```

## 2. Seguridad: inicio de sesión y roles (Sprint 3)

### 2.1 Cómo funciona

Hemos montado la seguridad con tres piezas:

| Pieza | Qué es | Cómo lo hemos hecho |
|---|---|---|
| Contraseña con hash | La contraseña nunca se guarda tal cual: se guarda un resumen que no se puede descifrar | Librería **jBCrypt**: `BCrypt.hashpw()` al registrarse y `BCrypt.checkpw()` al iniciar sesión (`AuthServicio`) |
| Token | Un "pase" que la API entrega al iniciar sesión y que el frontend envía en cada petición, en la cabecera `Authorization: Bearer ...` | **JWT** firmado con HMAC-SHA256 y la clave `JWT_SECRET` del `.env`. Dura 2 horas (clase `Token`) |
| Roles | Qué puede hacer cada tipo de usuario | Columna `rol` en la tabla `usuario` (`'usuario'` o `'admin'`) y las comprobaciones de la clase `Sesion` |

Así va una petición protegida:

1. El frontend hace `POST /api/auth/login` con el email y la contraseña. Si son correctos, la API devuelve el token.
2. En cada petición, el frontend envía el token en la cabecera `Authorization: Bearer <token>`.
3. Antes de llegar al Servlet, el **`FiltroApi`** comprueba el token: que la firma sea nuestra y que no haya caducado. Si alguien cambia algo del token (por ejemplo, se pone `"rol": "admin"`), la firma deja de coincidir y la API responde **401**.
4. El Servlet comprueba los permisos con la clase `Sesion`, que es lo que en Express serían los middlewares `verificarToken` y `soloRol`:
   - `Sesion.obligatoria()`: si no hay sesión, **401** "Debes iniciar sesión";
   - `Sesion.soloAdmin()`: si no es administrador, **403** "No tienes permiso";
   - `Sesion.propioOAdmin()`: si no es el propio usuario ni un administrador, **403**.

Los permisos se comprueban **siempre en el servidor**, no solo ocultando botones en el frontend.

Otras decisiones de seguridad:
- **La contraseña cifrada nunca sale en las respuestas.** En la clase `Usuario` el campo `passwordHash` es `transient`, así que Gson no lo incluye en el JSON.
- **El login da el mismo mensaje** si el email no existe que si la contraseña está mal ("Email o contraseña incorrectos"). Así no se puede averiguar qué emails están registrados.
- **Las partidas se guardan siempre a nombre del usuario del token.** Si en el JSON viene otro `id_usuario`, se ignora. Así nadie puede guardar partidas en nombre de otro.
- **La clave `JWT_SECRET` está en el `.env`**, que no se sube a GitHub. En el `.env.example` aparece vacía.

### 2.2 Tabla de permisos

| Acción | Sin sesión | Usuario | Administrador |
|---|---|---|---|
| Registrarse e iniciar sesión | Sí | — | — |
| Ver los minijuegos | Sí | Sí | Sí |
| Ver sus datos (`/api/auth/yo`) | No (401) | Sí | Sí |
| Ver sus partidas y guardar partidas nuevas | No (401) | Sí | Sí |
| Ver las partidas o el historial de otro usuario | No (401) | No (403) | Sí |
| Corregir o borrar partidas | No (401) | No (403) | Sí |
| Crear, modificar o borrar minijuegos | No (401) | No (403) | Sí |

## 3. Rutas de la API

Todas las rutas empiezan por `/api`. El backend recibe y devuelve **JSON**. Cuando hay un error, la respuesta siempre tiene el mismo formato: `{ "error": "mensaje" }`.

| Código | Cuándo lo devolvemos |
|---|---|
| 200 | Todo ha ido bien |
| 201 | Se ha creado algo nuevo (un usuario, una partida, un minijuego) |
| 400 | Los datos no son correctos: faltan datos, el JSON está mal escrito, un id no es un número… |
| 401 | No has iniciado sesión, el token es falso o ha caducado, o el email o la contraseña son incorrectos |
| 403 | Has iniciado sesión, pero tu rol no tiene permiso para hacer eso |
| 404 | Lo que se busca no existe |
| 409 | Conflicto: email o alias repetido, nombre de minijuego repetido o minijuego con partidas |
| 500 | Ha fallado algo inesperado en el servidor. Solo devolvemos "Error interno del servidor"; el detalle se ve en la consola del servidor, nunca en la respuesta |

En la columna **Quién** ponemos quién puede usar cada ruta: *público* (sin sesión), *usuario* (cualquiera con sesión) o *admin*.

### 3.1 Autenticación (Sprint 3) · HU-01

| Método | Ruta | Qué hace | Quién | Respuestas |
|---|---|---|---|---|
| POST | `/api/auth/registro` | Crea un usuario con la contraseña cifrada y rol `usuario` | Público | 201 + usuario · 400 datos incompletos o contraseña débil · 409 email o alias repetido |
| POST | `/api/auth/login` | Comprueba email y contraseña y devuelve el token | Público | 200 + `{ token, usuario }` · 400 faltan datos · 401 credenciales incorrectas |
| GET | `/api/auth/yo` | Devuelve los datos del usuario del token: nivel, puntos y racha, sin la contraseña | Usuario | 200 · 401 sin token o token no válido |

La contraseña tiene que tener mínimo 8 caracteres, una mayúscula y un número (HU-01).

### 3.2 Partidas (entidad principal) · HU-02, RN-01, RN-02 y RN-03

| Método | Ruta | Qué hace | Quién | Respuestas |
|---|---|---|---|---|
| GET | `/api/partidas` | El usuario ve sus partidas; el admin ve todas o las de un usuario (`?usuario=3`) | Usuario | 200 + lista · 401 · 403 si un usuario pide las de otro · 400 si `usuario` no es un número |
| GET | `/api/partidas/{id}` | Devuelve una partida | Usuario (solo las suyas) · admin | 200 · 401 · 403 si es de otro · 404 · 400 si el id no es un número |
| POST | `/api/partidas` | Guarda una partida a nombre del usuario del token y aplica RN-01, RN-02 y RN-03 | Usuario | 201 + partida · 400 datos incorrectos · 401 · 404 si el minijuego no existe |
| PUT | `/api/partidas/{id}` | Corrige aciertos, fallos y tiempo; la puntuación se recalcula (RN-02) | Admin | 200 · 400 · 401 · 403 · 404 |
| DELETE | `/api/partidas/{id}` | Borra la partida y resta sus puntos al usuario | Admin | 200 · 401 · 403 · 404 |

Qué hace el servidor en el `POST /api/partidas`:

1. Comprueba que vienen `id_minijuego`, `aciertos`, `fallos` y `tiempo_empleado`; que los aciertos y los fallos no son negativos, y que el tiempo está entre 1 y 60 segundos. Si no, devuelve **400**.
2. Comprueba que el minijuego existe. Si no, devuelve **404** "El minijuego indicado no existe".
3. **RN-02.** Calcula la puntuación: `aciertos*100 - fallos*25 + (60 - tiempo_empleado)`, con un mínimo de 0. Si el frontend envía una puntuación, se ignora.
4. **RN-01.** Si el usuario todavía no tiene partida de reto diario hoy, esta es su reto del día.
5. Guarda la partida, suma los puntos al usuario y recalcula su nivel.
6. **RN-03.** Actualiza la racha y da los logros que toquen: "Primera partida", "Racha de 7 dias" y "Mil puntos".

| Regla | Dónde se comprueba | Qué pasa si no se cumple |
|---|---|---|
| RN-01 · Reto diario | `PartidaServicio.crear()` | La partida se guarda igual, pero con `es_reto_diario = false` |
| RN-02 · Puntuación | `PartidaServicio.calcularPuntuacion()`, en POST y PUT | Si sale negativa se guarda 0 |
| RN-03 · Racha e insignia | `PartidaServicio.actualizarRacha()` y `comprobarLogros()` | La insignia solo se da al llegar a 7 días seguidos |

### 3.3 Minijuegos (entidad relacionada, Sprint 3)

Cada partida es de un minijuego. Cualquiera puede consultar el catálogo, pero solo el administrador puede cambiarlo.

| Método | Ruta | Qué hace | Quién | Respuestas |
|---|---|---|---|---|
| GET | `/api/minijuegos` | Lista los minijuegos. Se puede filtrar con `?categoria=Memoria` | Público | 200 + lista · 400 categoría no válida |
| GET | `/api/minijuegos/{id}` | Devuelve un minijuego | Público | 200 · 404 · 400 |
| POST | `/api/minijuegos` | Crea un minijuego | Admin | 201 · 400 · 401 · 403 · 409 nombre repetido |
| PUT | `/api/minijuegos/{id}` | Modifica un minijuego | Admin | 200 · 400 · 401 · 403 · 404 · 409 |
| DELETE | `/api/minijuegos/{id}` | Borra un minijuego si nadie lo ha jugado | Admin | 200 · 401 · 403 · 404 · 409 si tiene partidas |

Las categorías válidas son las del `ENUM` de la base de datos: `Memoria`, `Calculo`, `Logica`, `Atencion` y `Verbal`. La dificultad va de 1 a 5.

### 3.4 Rutas que combinan tablas (Sprint 3)

| Método | Ruta | Qué hace | Quién | Respuestas |
|---|---|---|---|---|
| GET | `/api/usuarios/{id}/partidas` | Historial del usuario con el nombre, la categoría y la descripción de cada minijuego | El propio usuario o admin | 200 + lista · 401 · 403 si es de otro · 404 usuario no encontrado |

Para juntar los datos de las dos tablas usamos un `JOIN` en `PartidaDAO.listarConMinijuegoPorUsuario()`. Es lo que en MongoDB sería `populate()`. En la respuesta, cada partida lleva dentro su minijuego:

```json
{
  "id_partida": 7,
  "id_usuario": 1,
  "id_minijuego": 3,
  "puntuacion": 1108,
  "aciertos": 11,
  "fallos": 0,
  "tiempo_empleado": 52,
  "fecha_partida": "2026-11-11T18:40:00",
  "es_reto_diario": true,
  "minijuego": {
    "id_minijuego": 3,
    "nombre": "Color Trampa",
    "categoria": "Atencion",
    "descripcion": "Pulsa el color en el que esta escrita la palabra",
    "nivel_dificultad_base": 3
  }
}
```

No copiamos el nombre del minijuego dentro de la partida: la partida solo guarda `id_minijuego` y el nombre se busca con el `JOIN`. Así, si se cambia el nombre de un minijuego, el cambio se ve en todas sus partidas.

### 3.5 Integridad de los datos

| Caso | Respuesta |
|---|---|
| Un id que no es un número (`/api/partidas/abc`) | 400 "El id debe ser un número entero" |
| Guardar una partida de un minijuego que no existe | 404 "El minijuego indicado no existe" |
| Borrar un minijuego que tiene partidas | 409 "El minijuego tiene partidas jugadas y no se puede borrar" |
| Un usuario pide las partidas de otro usuario | 403 "No tienes permiso" |
| JSON mal escrito o con un texto donde va un número | 400 "El JSON enviado no es válido" |

Además, la base de datos tiene claves ajenas: al borrar un usuario se borran sus partidas y sus logros (`ON DELETE CASCADE`).

### 3.6 Rutas pendientes (Sprint 4)

Estas rutas están diseñadas, pero las programaremos en el Sprint 4 (ver `docs/planificacion.md`):

| Método | Ruta | Qué hará | Quién |
|---|---|---|---|
| GET | `/api/ranking` | Los 5 usuarios con más puntos | Público |
| GET | `/api/ranking/reto-diario?fecha=2026-11-10` | Ranking del reto de un día (RN-01) | Público |
| GET | `/api/usuarios/{id}/logros` | Logros de un usuario (RN-03) | El propio usuario o admin |
| GET | `/api/usuarios/{id}/estadisticas` | Partidas jugadas, % de aciertos y mejor puntuación | El propio usuario o admin |
| PUT / DELETE | `/api/usuarios/{id}` | Cambiar alias o contraseña y borrar la cuenta (apartado 3.1) | El propio usuario o admin |

## 4. Ejemplos de JSON

### Iniciar sesión

```http
POST /api/auth/login
Content-Type: application/json
```
```json
{ "email": "ana.garcia@example.com", "password": "Prueba123" }
```

Respuesta **200**:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpZCI6MSwicm9sIjoidXN1YXJpbyIsImV4cCI6...",
  "usuario": {
    "id_usuario": 1,
    "username": "ana_sprint",
    "email": "ana.garcia@example.com",
    "rol": "usuario",
    "nivel_general": 2,
    "puntos_totales": 8015,
    "racha_actual": 7
  }
}
```

Respuesta **401**, si la contraseña está mal:
```json
{ "error": "Email o contraseña incorrectos" }
```

### Guardar una partida

```http
POST /api/partidas
Content-Type: application/json
Authorization: Bearer eyJhbGciOiJIUzI1NiIs...
```
```json
{ "id_minijuego": 3, "aciertos": 11, "fallos": 0, "tiempo_empleado": 52 }
```

Respuesta **201**:
```json
{
  "id_partida": 17,
  "id_usuario": 1,
  "id_minijuego": 3,
  "puntuacion": 1108,
  "aciertos": 11,
  "fallos": 0,
  "tiempo_empleado": 52,
  "fecha_partida": "2026-12-22T18:40:00",
  "es_reto_diario": true,
  "racha_actual": 1,
  "logros_nuevos": ["Mil puntos"]
}
```

La puntuación sale de aplicar la RN-02: `11*100 - 0*25 + (60 - 52) = 1108`.

### Errores de permisos

Sin token (**401**):
```json
{ "error": "Debes iniciar sesión" }
```

Un usuario normal intenta borrar una partida (**403**):
```json
{ "error": "No tienes permiso" }
```

### Registro con un email repetido (409)

```json
{ "username": "ana_copia", "email": "ana.garcia@example.com", "password": "Prueba123" }
```
```json
{ "error": "Ya existe una cuenta con ese email" }
```
