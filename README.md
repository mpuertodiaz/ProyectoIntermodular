# MindSprint

Aplicación web de agilidad mental: minijuegos de 60 segundos de cálculo, memoria, lógica, atención y agilidad verbal, con puntuaciones, rachas, logros y ranking.

**Equipo:** Manuel Puerto Díaz (backend y base de datos) y Pablo de la Rosa (frontend).

## Estructura del proyecto

```
ProyectoIntermodular/
├── backend/        API en Java Servlets (Maven)
├── frontend/       Interfaz: HTML, CSS propio y JavaScript
├── database/       schema.sql y datos_prueba.sql
├── docs/           Documentación (api.md, despliegue.md, planificación, pruebas...)
├── .env.example    Plantilla de configuración (sin contraseñas)
├── .gitignore
└── README.md
```

## Qué hace falta instalar

- **Java 17** o superior (JDK)
- **Eclipse** ("Enterprise Java and Web Developers") o IntelliJ. Los dos traen Maven incluido
- **MySQL 8**: XAMPP o MySQL Server con MySQL Workbench
- **Visual Studio Code** con las extensiones *Live Server* (para el frontend) y *Thunder Client* (para las pruebas)

## 1. Configuración (variables de entorno)

Copia el fichero `.env.example` y llámalo `.env`. Déjalo en la raíz del proyecto y rellena tus datos:

| Variable | Para qué sirve | Ejemplo |
|---|---|---|
| `DB_HOST`, `DB_PORT`, `DB_NAME` | Dónde está la base de datos | `localhost`, `3306`, `mindsprint` |
| `DB_USER`, `DB_PASSWORD` | Usuario y contraseña de MySQL | `root` y tu contraseña |
| `DB_PARAMETROS` | Parámetros extra de la conexión. En local se deja vacío (solo hace falta en producción) | *(vacío)* |
| `JWT_SECRET` | Clave secreta para firmar los tokens de inicio de sesión. **Obligatoria**: sin ella el login da error 500 | Una cadena larga y aleatoria, por ejemplo de 40 letras y números |
| `FRONTEND_URL` | Dirección desde la que se abre el frontend, para permitir las peticiones (CORS) | `http://127.0.0.1:5500` |

El fichero `.env` no se sube a GitHub (está en el `.gitignore`), así que cada uno tiene el suyo. Antes de cada `git push`, comprobad con `git status` que no aparece.

## 2. Crear la base de datos y los datos de prueba

Con MySQL arrancado, ejecuta los dos scripts **en este orden**.

**Opción A, con MySQL Workbench:**
1. Abre *File → Open SQL Script* y elige `database/schema.sql`. Ejecútalo con el rayo.
2. Haz lo mismo con `database/datos_prueba.sql`.

**Opción B, desde la consola:**
```bash
mysql -u root -p < database/schema.sql
mysql -u root -p < database/datos_prueba.sql
```

`schema.sql` borra la base de datos y la crea de nuevo, así que con estos dos scripts cualquiera puede dejar la base de datos igual que al principio. Ejecutadlos también antes de lanzar la colección de Thunder Client.

### Usuarios de prueba

Todos tienen la contraseña **`Prueba123`**:

| Email | Rol | Para qué sirve |
|---|---|---|
| `ana.garcia@example.com` | usuario | Usuaria normal con 8 partidas y racha de 7 días |
| `luis.romero@example.com` | usuario | Otro usuario, para comprobar que Ana no puede ver sus partidas (403) |
| `admin@mindsprint.es` | admin | Administrador: puede corregir y borrar partidas y gestionar los minijuegos |

En la base de datos solo se guarda el hash BCrypt de la contraseña, nunca la contraseña.

## 3. Arrancar el backend

**Desde Eclipse:**
1. *File → Import… → Maven → Existing Maven Projects* y elige la carpeta `backend`.
2. Clic derecho en el proyecto `mindsprint-backend` → *Maven → Update Project…* (descarga las librerías).
3. Clic derecho → *Run As → Maven build…*. En **Goals** escribe `jetty:run` (con dos puntos) y pulsa *Run*.
4. Cuando en la consola salga `Started Server`, abre http://localhost:8080/api/estado.

**Desde la consola:**
```bash
cd backend
mvn jetty:run
```

Tiene que aparecer `{ "ok": true }`. Para parar el servidor, pulsa `Ctrl + C` o el botón rojo de la consola de Eclipse.

## 4. Abrir el frontend

1. Abre la carpeta del proyecto en VS Code.
2. Haz clic derecho en `frontend/login.html` → **Open with Live Server**. Se abrirá en `http://127.0.0.1:5500/frontend/login.html`.
3. Entra con uno de los usuarios de prueba. Verás tu historial de partidas con los datos reales de la base de datos.

| Página | Qué es |
|---|---|
| `login.html` | Inicio de sesión. Muestra los errores de la API (por ejemplo, contraseña incorrecta) |
| `partidas.html` | Historial del usuario (pantalla protegida). Sin sesión, o con la sesión caducada, vuelve al login |
| `index.html` | Guía de estilo (Sprint 1) |
| `componentes.html` | Catálogo de componentes (Sprint 1) |

El backend tiene que estar arrancado. La dirección de la API está en un solo sitio: `frontend/js/api.js`.

## 5. Probar la API con Thunder Client

La colección y las instrucciones están en `docs/pruebas/`. Resumen: importa `mindsprint_collection.json`, crea el entorno con `baseUrl = http://localhost:8080` y pulsa **Run All**. La carpeta **Auth** inicia sesión y guarda los tokens solos.

## Documentación

| Documento | Qué contiene |
|---|---|
| `docs/api.md` | Elección del backend, seguridad, tabla de permisos, todas las rutas y ejemplos JSON |
| `docs/despliegue.md` | Plan para publicar la aplicación en internet |
| `docs/planificacion.md` | Sprints hasta el final del proyecto (19 de febrero) |
| `docs/alcance.md` | Objetivos, MoSCoW y Definition of Done |
| `docs/framework_css.md` | Elección del CSS |
| `docs/pruebas/` | Colección de Thunder Client y capturas |
| `docs/capturas/` | Capturas de las pantallas del frontend |

## Forma de trabajar con Git

- `main`: versiones estables. Protegida. Al final de cada sprint se fusiona `develop` y se crea una etiqueta (`v0.3` en el Sprint 3).
- `develop`: rama de desarrollo. Protegida.
- `feature/...`: una rama por tarea, creada desde `develop`. Se une a `develop` mediante una Pull Request revisada por el compañero.
- Commits: `feat:` (nueva función), `fix:` (corrección), `docs:` (documentación), `style:` (estilos) y `test:` (pruebas).
