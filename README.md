# ColmenaPro

Software web para apicultores pequeños y medianos de Colombia. Reúne en un solo lugar el control de las colmenas, las revisiones, las cosechas y los lotes de miel con código QR, para que quien compra conozca de qué apiario y de qué cosecha viene su miel.

Proyecto formativo SENA · Análisis y Desarrollo de Software · Ficha 3319488 · GAES N.° 6

## Equipo

| Integrante | Rol en Scrum |
|---|---|
| Dumar Rondón | Scrum Master |
| David Betancourt | Equipo de desarrollo |
| Alexander Pacheco | Equipo de desarrollo |

## Módulos

| Etapa | Módulos | Estado |
|---|---|---|
| Etapa 1 | Inicio de sesión, apiarios, panel de colmenas, colmenas y revisiones | Implementada |
| Etapa 2 | Cosechas, lotes con código QR, página de origen y reportes en Excel | Implementada |
| Etapa 3 | Ventas, inventario, clientes y costos | Pendiente |

Además: usuarios y perfiles (administrador y apicultor), registro de cuentas y filtros por varios criterios en cosechas y revisiones.

## Tecnologías

Java 21 · Spring Boot 3.5.6 (Web, Data JPA, Validation, Security, Thymeleaf) · PostgreSQL · Apache POI · ZXing · Lombok · Maven

## Cómo ejecutarlo

1. Instalar Java 21 (JDK) y PostgreSQL con pgAdmin.
2. Crear la base de datos `colmenapro` con `base_de_datos/crear_bd.sql`.
3. Escribir la contraseña de PostgreSQL en `src/main/resources/application.properties`.
4. En la carpeta del proyecto: `.\mvnw.cmd clean spring-boot:run`
5. Abrir http://localhost:8080

Las tablas se crean solas y los datos de ejemplo se cargan al primer arranque. Los usuarios de prueba están en [INSTRUCCIONES.md](INSTRUCCIONES.md).

## Documentación

| Carpeta | Contenido |
|---|---|
| [docs/01_Documento_Tecnico](docs/01_Documento_Tecnico) | Documento técnico versión 5.0 |
| [docs/02_Requerimientos](docs/02_Requerimientos) | Requerimientos funcionales y no funcionales, historias de usuario y product backlog |
| [docs/03_Diagramas](docs/03_Diagramas) | Casos de uso, MER, clases, paquetes, componentes y despliegue (`.drawio` editable e imágenes) |
| [docs/04_Arquitectura](docs/04_Arquitectura) | Documento de arquitectura |
| [docs/05_Diseno_Interfaces](docs/05_Diseno_Interfaces) | Diseño de interfaces |
| [docs/06_Calidad](docs/06_Calidad) | Calidad de software, métricas, plan de gestión de calidad y propuesta PDCA |
| [docs/07_Sustentacion](docs/07_Sustentacion) | Presentación de la sustentación del quinto trimestre |
| [docs/08_Sprints](docs/08_Sprints/Sprints.md) | Sprints del proyecto y responsables |

Los diagramas se abren y editan en [app.diagrams.net](https://app.diagrams.net) (Archivo › Abrir desde › Dispositivo).

## Sprints

El seguimiento se hace con las herramientas de GitHub:

- **Milestones:** cada sprint es un milestone con su fecha de cierre.
- **Issues:** cada historia de usuario es un issue con su historia, criterios de aceptación, criticidad y responsable.
- **Etiquetas:** el nombre del responsable, el módulo y la criticidad.

El resumen está en [docs/08_Sprints/Sprints.md](docs/08_Sprints/Sprints.md).
