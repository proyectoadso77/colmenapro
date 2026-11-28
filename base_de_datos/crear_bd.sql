-- ColmenaPro - base de datos en PostgreSQL.
-- Ejecutar en pgAdmin (Query Tool) conectado a la base "postgres", o con psql.
-- Las tablas las crea Spring Boot solo al arrancar (ddl-auto=update) y los datos
-- de ejemplo, perfiles y usuarios se cargan solos al primer arranque.
--
-- IMPORTANTE (versión con tabla perfil): si ya tenías la base creada con la
-- versión anterior, bórrala y créala de nuevo con estas dos líneas, porque la
-- tabla usuario cambió (antes tenía la columna rol, ahora tiene id_perfil).
-- Cierra la aplicación antes de ejecutar el DROP. En pgAdmin ejecuta cada línea
-- por separado (selecciónala y presiona F5), porque PostgreSQL no deja borrar
-- y crear una base en la misma ejecución.

DROP DATABASE IF EXISTS colmenapro;
CREATE DATABASE colmenapro;

-- Consultas útiles para la sustentación (ejecutar ya dentro de la base colmenapro):
-- SELECT * FROM perfil;
-- SELECT u.id, u.username, u.password, p.nombre AS perfil, u.apiario_id
--   FROM usuario u JOIN perfil p ON p.id = u.id_perfil;
