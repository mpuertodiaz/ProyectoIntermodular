# Planificación hasta el final del proyecto

El proyecto termina el **viernes 19 de febrero de 2027**. Lo que no esté terminado ese día no entra en la versión final, así que antes de las vacaciones hemos repartido en sprints todo lo que falta, empezando por lo que el `alcance.md` marca como **Must**.

## 1. Dónde estamos (final del Sprint 3)

| Ya funciona | Falta |
|---|---|
| Base de datos MySQL con datos de prueba | Las pantallas del juego: Dashboard, partida y resultados |
| API: login con roles, CRUD de partidas con RN-01, RN-02 y RN-03, CRUD de minijuegos e historial con `JOIN` | La lógica de los minijuegos en JavaScript |
| Frontend: guía de estilo, catálogo de componentes, login e historial conectados a la API | Ranking, estadísticas, logros y gestión de la cuenta |
| 107 tests de Thunder Client en verde | Desplegar la aplicación y escribir la memoria final |

## 2. Historias de usuario que quedan

En la primera entrega definimos HU-01 (registro e inicio de sesión) y HU-02 (realizar un minijuego). Para planificar el resto, hemos escrito estas historias a partir del Figma y del `alcance.md`:

| HU | Historia | Prioridad (MoSCoW) |
|---|---|---|
| HU-03 | Como usuario, quiero **registrarme desde la web** con alias, email y contraseña para no depender de nadie | Must |
| HU-04 | Como usuario, quiero ver en el **Dashboard** mi nivel, mi racha, mis puntos y el Reto del Día para saber cómo voy | Must |
| HU-05 | Como usuario, quiero **jugar una partida de 60 segundos** con temporizador, puntos en directo y menú de pausa, y que se guarde al terminar (CU 4.3) | Must |
| HU-06 | Como usuario, quiero ver una **pantalla de resultados** con mi puntuación, precisión y los logros conseguidos | Must |
| HU-07 | Como usuario, quiero tener **al menos un minijuego de cada categoría** (Memoria, Cálculo, Atención y Agilidad verbal) | Must |
| HU-08 | Como usuario, quiero ver la **clasificación del Reto Diario** y el ranking global (top 5) para compararme con otros (RN-01) | Must |
| HU-09 | Como usuario, quiero **gestionar mi cuenta** (cambiar el alias o la contraseña y eliminarla con todos mis datos) (apartado 3.1) | Must |
| HU-10 | Como usuario, quiero ver mis **estadísticas** (% de aciertos y mejor puntuación por categoría) | Should |
| HU-11 | Como usuario, quiero ver mis **insignias y logros** en el perfil (RN-03) | Should |
| HU-12 | Como administrador, quiero una **pantalla para gestionar los minijuegos** sin usar Thunder Client | Could |
| HU-13 | Como usuario, quiero **más de un minijuego por categoría** | Could |
| HU-14 | Como usuario, quiero un **modo oscuro** | Could |

## 3. Sprints que quedan

| Sprint | Fechas | Objetivo | Historias de usuario | Responsables |
|---|---|---|---|---|
| **4** | 11 - 29 ene | Poder jugar de principio a fin: registrarse, ver el Dashboard, jugar un minijuego, ver los resultados y que la partida se guarde | HU-03, HU-04, HU-05 y HU-06, con el minijuego **Cálculo Exprés** | Pablo (pantallas y lógica del juego) · Manuel (API del Dashboard, rutas de logros y estadísticas, ampliar la colección) |
| **5** | 1 - 12 feb | Completar el resto de lo que es Must y lo que más aporta de Should | HU-07 (los otros 3 minijuegos), HU-08, HU-09, HU-10 y HU-11 | Pablo (minijuegos de Memoria, Atención y Verbal; pantallas de ranking y perfil) · Manuel (rutas de ranking, cuenta y estadísticas; reglas en el servidor; pruebas) |
| **6** | 15 - 19 feb | Desplegar, revisar y entregar | Correcciones de la revisión del Sprint 5, despliegue según `docs/despliegue.md`, memoria final y ensayo de la presentación | Todo el equipo |

### Sprint 4 (11 - 29 enero)

| Tarea | Responsable | Estimación |
|---|---|---|
| Pantalla de registro conectada a `POST /api/auth/registro` (HU-03) | Pablo | 3 h |
| Dashboard con datos de `GET /api/auth/yo` y tarjetas de categorías (HU-04) | Pablo | 5 h |
| Pantalla de juego: temporizador de 60 s, puntos en directo, pausa y cancelar (HU-05) | Pablo | 8 h |
| Lógica del minijuego Cálculo Exprés (operaciones y 4 respuestas) | Pablo | 5 h |
| Pantalla de resultados con la respuesta del `POST /api/partidas` (HU-06) | Pablo | 4 h |
| `GET /api/usuarios/{id}/logros` y `GET /api/usuarios/{id}/estadisticas` | Manuel | 5 h |
| Ruta del Reto del Día para el Dashboard (qué minijuego toca hoy) | Manuel | 3 h |
| Ampliar la colección de Thunder Client con las rutas nuevas | Manuel | 2 h |

### Sprint 5 (1 - 12 febrero)

| Tarea | Responsable | Estimación |
|---|---|---|
| Minijuegos Parejas Ocultas, Color Trampa y Palabras al Vuelo (HU-07) | Pablo | 12 h |
| Pantalla de clasificación: Reto del Día y top 5 (HU-08) | Pablo | 4 h |
| Pantalla de perfil: estadísticas, logros y gestión de la cuenta (HU-09, HU-10 y HU-11) | Pablo | 6 h |
| `GET /api/ranking` y `GET /api/ranking/reto-diario` (HU-08) | Manuel | 4 h |
| `PUT /api/usuarios/{id}` y `DELETE /api/usuarios/{id}` con sus permisos (HU-09) | Manuel | 4 h |
| Pruebas de todo el flujo y corrección de errores | Los dos | 6 h |

### Sprint 6 (15 - 19 febrero)

| Tarea | Responsable | Estimación |
|---|---|---|
| `Dockerfile` y despliegue en Render y TiDB Cloud (`docs/despliegue.md`) | Manuel | 4 h |
| Desplegar el frontend y cambiar `API_URL` | Pablo | 2 h |
| Run All de Thunder Client contra producción | Manuel | 1 h |
| Memoria final y presentación | Los dos | 6 h |
| `develop` → `main` y etiqueta `v1.0` | Los dos | 0,5 h |

## 4. Lo que no cabe

Con dos personas y unas cinco semanas de clase, no nos da tiempo a todo. Estas historias **no entran en la versión final** y las hemos añadido a la columna **Won't** del `alcance.md`:

- **HU-12. Pantalla de administración de minijuegos.** La API ya permite gestionarlos (rutas de administrador del Sprint 3), así que se puede hacer desde Thunder Client.
- **HU-13. Más de un minijuego por categoría.** Con uno por categoría se cumple el objetivo de la app.
- **HU-14. Modo oscuro.** No aporta a los objetivos del `alcance.md`.

Si en el Sprint 5 nos sobra tiempo, la primera que recuperaríamos es la HU-13, empezando por un segundo minijuego de Cálculo.

## 5. Riesgos

| Riesgo | Qué haremos |
|---|---|
| La lógica de los minijuegos tarda más de lo previsto (es lo más nuevo para nosotros) | Empezamos por Cálculo Exprés en el Sprint 4. Si nos retrasamos, Manuel ayuda con el JavaScript de un minijuego en el Sprint 5 |
| Exámenes de la segunda evaluación a finales de enero | Dejamos las tareas más largas del Sprint 4 para la primera quincena de enero |
| Problemas al desplegar en el Sprint 6 | Hacemos una prueba de despliegue al terminar el Sprint 5, con tiempo para corregir |
