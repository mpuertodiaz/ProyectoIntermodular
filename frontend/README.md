# frontend/

Interfaz de la aplicación: **HTML, CSS propio y JavaScript**, conectada a la API.

## Páginas

| Página | Qué es |
|---|---|
| `login.html` | Inicio de sesión con `POST /api/auth/login`. Si la API responde 401, muestra su mensaje |
| `partidas.html` | Historial del usuario (pantalla protegida). Pide los datos con el token a `GET /api/auth/yo` y `GET /api/usuarios/{id}/partidas`. Sin sesión, o con el token caducado, vuelve al login |
| `index.html` | Guía de estilo (Sprint 1) |
| `componentes.html` | Catálogo de componentes (Sprint 1): botones, campos y tarjetas |

## CSS

- `css/estilos.css`: guía de estilo de Figma en variables CSS (colores, fuentes, tamaños, espacios y esquinas).
- `css/componentes.css`: los componentes del Sprint 1. Las pantallas nuevas los reutilizan (`.btn`, `.campo`, `.tarjeta`, `.etiqueta`…).
- `css/paginas.css`: solo la colocación de las pantallas de login e historial.

## JavaScript

- `js/api.js`: **la dirección de la API está solo aquí** (`API_URL`). También tiene las funciones comunes:
  - guardar y borrar la sesión (el token va en `sessionStorage`, que se borra al cerrar la pestaña);
  - hacer peticiones con el token;
  - volver al login si la API responde 401.
- `js/login.js`: el formulario de inicio de sesión.
- `js/partidas.js`: pinta el resumen y las tarjetas de las partidas con los datos reales.

## Cómo abrirlo

Con el backend arrancado, abre `login.html` con **Live Server** de VS Code (clic derecho → *Open with Live Server*). Tiene que abrirse en `http://127.0.0.1:5500`, que es la dirección que permite la API en `FRONTEND_URL`. Los usuarios de prueba están en el README principal.
