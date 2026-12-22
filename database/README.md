# database/

Scripts de la base de datos MySQL.

- `schema.sql`: borra y crea la base de datos `mindsprint` con sus tablas.
- `datos_prueba.sql`: inserta los datos de prueba. Se ejecuta después de `schema.sql`.
  - 6 usuarios con la contraseña `Prueba123`, guardada como hash BCrypt. Uno de ellos es el administrador: `admin@mindsprint.es`.
  - 5 minijuegos, 5 logros, 16 partidas y 12 logros conseguidos.

**Cambio del Sprint 3:** la tabla `usuario` tiene la columna `rol` (`'usuario'` o `'admin'`, por defecto `'usuario'`), que la API usa para los permisos.
- Diagrama de la base de datos generado con MySQL Workbench.

Cómo ejecutarlos: ver el `README.md` principal.
