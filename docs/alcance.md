# Alcance del producto mínimo viable (PMV) de MindSprint

En este documento dejamos por escrito qué vamos a entregar al final del proyecto y qué no. Lo hemos hecho ahora, después de tener la base de datos y la API funcionando, porque ya sabemos cuánto nos cuesta cada parte y podemos ser realistas. Tiene tres partes: los objetivos que queremos conseguir, qué funcionalidades entran y cuáles no, y las condiciones que tiene que cumplir cualquier tarea para darla por terminada.

## 1. Objetivos medibles

Hemos escrito cada objetivo de forma que se pueda comprobar si lo hemos cumplido o no, y con una fecha.

| Objetivo | Cómo se mide | Fecha |
|---|---|---|
| Un usuario nuevo se registra y juega su primera partida sin ayuda | Prueba con 5 compañeros de clase que no conocen la app: los 5 se registran y terminan una partida de 60 segundos en menos de 2 minutos, sin preguntarnos nada | Final del proyecto (mayo 2027) |
| La API cumple todas las reglas de negocio | El 100 % de los tests de la colección de Thunder Client salen en verde al hacer *Run All* (hoy: 20 peticiones y 45 tests en verde) | Al final de cada sprint |
| La app es rápida y funciona en PC y en móvil | Guardar una partida (`POST /api/partidas`) tarda menos de 500 ms, y las 4 pantallas principales se ven bien en un móvil (375 px de ancho) y en un PC (1920 px) | Final del Sprint 4 |

## 2. Qué entra y qué no (MoSCoW)

Hemos clasificado las funcionalidades de MindSprint en cuatro grupos. Lo más importante para nosotros es la última columna: decidir desde ahora lo que **no** vamos a hacer nos ayuda a no meternos en más trabajo del que podemos sacar adelante entre dos personas.

| Debe tener (Must) | Debería tener (Should) | Podría tener (Could) | No tendrá en este proyecto (Won't) |
|---|---|---|---|
| Registro e inicio de sesión con contraseña cifrada (HU-01, HU-03) | Rachas de días seguidos e insignia de 7 días (RN-03, HU-11) | Más logros (Sin fallos, Explorador…) | App nativa para iOS o Android |
| Jugar minijuegos de 60 segundos (HU-02, HU-05), uno por categoría (HU-07) | Pantalla de estadísticas con el % de aciertos (HU-10) | Recomendaciones según las categorías en las que falla más el usuario | Partidas multijugador en tiempo real |
| Puntuación calculada en el servidor (RN-02) | Menú de pausa durante la partida | Compartir la puntuación en redes sociales | Pagos o versión premium |
| Reto Diario y su clasificación, y ranking global (RN-01, HU-08) | Animaciones de acierto y fallo del prototipo de Figma | | Modo de apostar puntos entre jugadores |
| Guardar las partidas, ver el historial y la pantalla de resultados (HU-06) | | | Publicidad dentro de la app |
| Dashboard con nivel, racha y puntos totales (HU-04) | | | Pantalla de administración de minijuegos (HU-12) *· Sprint 3* |
| Gestionar y eliminar la cuenta con todos sus datos (apartado 3.1, HU-09) | | | Más de un minijuego por categoría (HU-13) *· Sprint 3* |
| | | | Modo oscuro (HU-14) *· Sprint 3* |

Por qué hemos puesto estas cosas en **Won't**:

- **App nativa:** elegimos hacer una aplicación web precisamente para que funcione en cualquier dispositivo sin instalar nada (apartado 1.1).
- **Multijugador en tiempo real:** necesitaría WebSockets y un servidor siempre conectado, y no entra en el tiempo que tenemos.
- **Pagos o versión premium:** es un proyecto de clase con coste cero.
- **Apostar puntos:** era parte de otra de las ideas que propusimos al principio (la app de tareas del hogar) y complicaría mucho las reglas de puntuación.
- **Publicidad:** no aporta nada a los objetivos y va en contra de la minimización de datos del apartado 3.1.

**Actualización del Sprint 3.** Al planificar los sprints que quedan hasta el 19 de febrero (`docs/planificacion.md`), hemos visto que tres historias no caben, así que las hemos pasado a **Won't**:

- **Pantalla de administración de minijuegos (HU-12):** la API ya permite gestionarlos con el rol de administrador, así que se puede hacer desde Thunder Client.
- **Más de un minijuego por categoría (HU-13):** con uno por categoría se cumple el objetivo de la app. Estaba en *Could*.
- **Modo oscuro (HU-14):** no aporta a los objetivos. Estaba en *Could*.

## 3. Definition of Done

Partimos de la del Sprint 1 y la hemos ampliado con las pruebas. Una tarea solo está terminada cuando cumple **todas** estas condiciones:

- El código está en `develop` mediante una **Pull Request revisada y aprobada por el otro miembro**, con al menos un comentario.
- Los commits siguen la convención acordada: `feat:`, `fix:`, `test:`, `docs:` y `style:`.
- Las peticiones de la tarea están en la **colección de Thunder Client**, con al menos un caso de error por ruta, y **todos sus tests pasan** en verde.
- Las reglas de negocio se comprueban **en el servidor**, aunque el formulario también las compruebe.
- Los errores devuelven el código HTTP correcto y el formato `{ "error": "..." }`.
- `docs/api.md` y el `README` están actualizados si la tarea cambia alguna ruta o la forma de arrancar el proyecto.
- No se sube ninguna contraseña: los datos de conexión están en el `.env`, que está en el `.gitignore`.
- La tarjeta de Trello está en **"Hecho"**, con su checklist completa.
- **Funciona en el ordenador del otro compañero** siguiendo solo el README.
