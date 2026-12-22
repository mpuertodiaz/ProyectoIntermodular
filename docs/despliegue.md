# Plan de despliegue de MindSprint

Todavía no hemos publicado la aplicación en internet, pero en este documento dejamos escrito cómo lo haremos al final del proyecto (Sprint 6, del 15 al 19 de febrero). Lo hemos pensado para que no cueste dinero, porque es un proyecto de clase, y para que cualquiera del equipo pueda hacerlo siguiendo los pasos.

## 1. Dónde

La aplicación tiene tres partes y cada una irá a un sitio:

| Parte | Dónde irá | Por qué |
|---|---|---|
| **Backend** (Java Servlets) | **Render**, como *Web Service* con Docker, plan gratuito | Se conecta a GitHub y despliega solo. Render no tiene Java "de serie", así que usaremos un `Dockerfile` que compila el proyecto con Maven y lo arranca en un Tomcat 10.1 |
| **Base de datos** (MySQL) | **TiDB Cloud Starter**, plan gratuito | Es una base de datos en la nube compatible con MySQL, así que no hay que cambiar el código ni los scripts: solo los datos de conexión |
| **Frontend** (HTML, CSS y JavaScript) | **Render**, como *Static Site*, gratis | Son ficheros estáticos, así que no necesitan un servidor propio |

Quedaría así:

```
Navegador ──> Frontend (Render Static Site) ──fetch──> API (Render Web Service) ──JDBC──> MySQL (TiDB Cloud)
```

**Por qué no Aiven.** Al principio pensamos en Aiven for MySQL, pero Aiven ha quitado su plan gratuito de MySQL: desde noviembre de 2026 no se pueden crear servicios nuevos gratis. TiDB Cloud Starter sigue teniendo plan gratuito y es compatible con MySQL. Solo hemos comprobado que no usamos nada de lo que no admite (*triggers* y procedimientos almacenados).

**Limitación del plan gratuito de Render.** El backend "se duerme" si nadie lo usa durante un rato, y la primera petición después tarda unos segundos en responder. Para la demo final, abriremos `/api/estado` un par de minutos antes.

## 2. Requisitos

- **Java 17** y **Maven 3.9**. No hace falta instalarlos en Render: los trae la imagen de Docker.
- Un **`Dockerfile`** en la carpeta `backend/` (lo crearemos en el Sprint 6) con dos pasos:
  1. `maven:3.9-eclipse-temurin-17`: ejecuta `mvn package` y genera `mindsprint.war`;
  2. `tomcat:10.1-jdk17`: copia el `.war` como `ROOT.war` y arranca Tomcat.
- Una cuenta de **Render** conectada al repositorio de GitHub.
- Una cuenta de **TiDB Cloud** con una instancia *Starter* (MySQL-compatible) creada.
- **MySQL Workbench**, para cargar los scripts en la base de datos de la nube.

## 3. Variables de entorno

En producción no hay fichero `.env`. Las variables se ponen en el panel de Render (*Environment*) y la clase `Config` del backend las lee de ahí (`System.getenv`). Son las mismas que en el `.env.example`:

| Variable | Qué valor tendrá en producción |
|---|---|
| `DB_HOST` | El *host* que da TiDB Cloud en *Connect* |
| `DB_PORT` | `4000` (el puerto de TiDB Cloud) |
| `DB_NAME` | `mindsprint` |
| `DB_USER` | El usuario que da TiDB Cloud |
| `DB_PASSWORD` | La contraseña que genera TiDB Cloud |
| `DB_PARAMETROS` | `sslMode=VERIFY_IDENTITY`, porque TiDB Cloud solo acepta conexiones cifradas. En local se deja vacía |
| `JWT_SECRET` | Una clave larga y aleatoria **distinta de la de desarrollo** |
| `FRONTEND_URL` | La dirección del Static Site de Render, por ejemplo `https://mindsprint.onrender.com` |

El puerto del servidor lo pone Render. Además, en el frontend hay que cambiar la constante `API_URL` de `frontend/js/api.js` por la dirección del Web Service. Es el único sitio donde está escrita.

## 4. Pasos

Para poner la aplicación en marcha desde cero:

1. **Base de datos.** En TiDB Cloud, crear una instancia **Starter** (MySQL-compatible), en la región más cercana (Frankfurt). En *Connect*, generar la contraseña y apuntar el host, el puerto, el usuario y la contraseña.
2. **Cargar los datos.** En MySQL Workbench, crear una conexión nueva con esos datos, activando SSL en la pestaña *SSL* (*Use SSL: Require*). Ejecutar `database/schema.sql` y después `database/datos_prueba.sql`.
3. **Backend.** En Render: *New → Web Service* → elegir el repositorio de GitHub, rama `main`, carpeta raíz `backend`, entorno **Docker**, plan **Free**.
4. **Variables.** En la pestaña *Environment* del Web Service, añadir las variables del apartado 3.
5. **Desplegar** y esperar a que Render diga *Live*. Comprobar en el navegador que `https://<backend>.onrender.com/api/estado` devuelve `{ "ok": true }`.
6. **Frontend.** Cambiar `API_URL` en `frontend/js/api.js` por la dirección del backend, hacer commit en `main` (mediante una Pull Request) y, en Render, crear un *New → Static Site* con carpeta `frontend` y sin comando de build.
7. **CORS.** Poner la dirección del Static Site en la variable `FRONTEND_URL` del backend y volver a desplegarlo.
8. **Comprobar** que todo funciona (apartado 6).
9. **Cambiar las contraseñas de prueba.** Los usuarios de `datos_prueba.sql` tienen la contraseña `Prueba123`, que aparece en el README. En producción hay que cambiar la del administrador.

## 5. Base de datos

- **Cómo se crea:** las tablas las crea `database/schema.sql`. Lo ejecutamos una sola vez desde MySQL Workbench conectado a TiDB Cloud.
- **Datos iniciales:** `database/datos_prueba.sql` carga los minijuegos, los logros y los usuarios de prueba, incluido el administrador.
- **Copias de seguridad:** TiDB Cloud hace copias automáticas, pero no nos queremos fiar solo de eso. Haremos también una **copia semanal** con `mysqldump`:
  ```bash
  mysqldump -h <host> -P 4000 -u <usuario> -p --ssl-mode=VERIFY_IDENTITY mindsprint > copia_AAAA-MM-DD.sql
  ```
  La guardaremos fuera del repositorio, porque contiene los datos y los hashes de los usuarios.
- **Cuidado:** `schema.sql` empieza con `DROP DATABASE`. En producción **nunca** se vuelve a ejecutar si hay datos de usuarios reales, solo al montar la base de datos por primera vez.

## 6. Comprobación

Para saber que todo funciona después de desplegar:

1. `GET https://<backend>.onrender.com/api/estado` devuelve `{ "ok": true }`.
2. En Thunder Client, crear un entorno **`produccion`** con `baseUrl = https://<backend>.onrender.com` y lanzar la colección con **Run All**. Todos los tests tienen que salir en verde.
3. Abrir el frontend publicado, iniciar sesión con un usuario de prueba y comprobar que salen sus partidas.
4. Mirar los *Logs* del Web Service en Render: no tiene que haber errores.

## 7. Vuelta atrás

Si la nueva versión falla:

1. **Backend.** En Render, pestaña *Events*, elegir el último despliegue que funcionaba y pulsar **Rollback**. También se puede volver en `main` a la etiqueta de la versión anterior (por ejemplo `v0.3`) y desplegar de nuevo.
2. **Frontend.** Igual: *Rollback* en el Static Site.
3. **Base de datos.** Si la nueva versión estropeó los datos, restaurar la última copia:
   ```bash
   mysql -h <host> -P 4000 -u <usuario> -p --ssl-mode=VERIFY_IDENTITY mindsprint < copia_AAAA-MM-DD.sql
   ```
4. **Avisar** al compañero y apuntar en Trello qué falló, para corregirlo en una rama `fix/...` antes de volver a desplegar.
