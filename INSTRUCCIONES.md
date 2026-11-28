# ColmenaPro

Software web para apicultores pequeños y medianos de Colombia. Reúne en un solo lugar tres cosas:

1. **Control de las colmenas:** un panel con el estado de cada colmena (sana, por revisar, en riesgo o sin revisar hace más de 15 días), el historial de revisiones, la reina y las plagas.
2. **Cosechas y trazabilidad:** registro de los kilos que da cada colmena y creación de lotes de miel con un código QR. Quien compra escanea el QR y ve de qué apiario y de qué cosecha viene su miel.
3. **Gestión comercial (Etapa 3, pendiente):** ventas, inventario, clientes y costos.

Proyecto SENA ADSO, ficha 3319488. Equipo: Ginna, Carlos David Betancourt Figueroa, Dumar Rondon, Freddy Pacheco.

## Usuarios y apiarios

Cada apicultor entra con su usuario y solo ve y maneja **su apiario**. El administrador ve y maneja todos.

| Usuario | Clave | Rol | Apiario |
|---|---|---|---|
| admin | 12345 | Administrador | Todos |
| jabura | Jabura2026* | Apicultor | Jabura |
| esperanza | esperanza123 | Apicultor | La Esperanza |
| porvenir | porvenir123 | Apicultor | El Porvenir |

- El apicultor registra revisiones, cosechas, colmenas y lotes, pero solo de su apiario.
- Solo el administrador crea, edita o elimina apiarios.
- Si un apicultor intenta abrir algo de otro apiario, ve la pantalla "No tienes permiso".
- Los usuarios se crean solos al arrancar si no existen. Cambia estas claves antes de entregar el software a un cliente.

## Cómo ejecutarlo (Windows)

1. Instalar Java 21 (JDK) y PostgreSQL con pgAdmin.
2. Crear en PostgreSQL la base de datos `colmenapro` (ver `base_de_datos/crear_bd.sql`). Si ya existía de la versión anterior, bórrala y créala otra vez: la tabla `usuario` ahora se relaciona con la tabla `perfil`.
3. Poner la clave de PostgreSQL en `src/main/resources/application.properties`.
4. En la carpeta del proyecto: `.\mvnw.cmd clean spring-boot:run`
5. Abrir http://localhost:8080

Las tablas se crean solas y los datos de ejemplo se cargan al primer arranque.

## Organización por capas (guías de la profesora)

| Capa | Paquete | Contenido |
|---|---|---|
| Entity | `domain` | Apiario, Colmena, Revision, Cosecha, Lote, Usuario, Perfil |
| DTO | `dto` | FiltroCosecha, FiltroRevision (criterios del filtro multicriterio) |
| DAO | `dao` | Interfaces que extienden CrudRepository |
| Service | `service` | Interfaz `IXService` y su implementación `XService` |
| Controller | `controller` | Un controlador por módulo, con flujo `redirect:/` |
| View | `resources/templates` | Vistas Thymeleaf; estilos en `static/css/style.css` |
| Seguridad | `web/SecurityConfig` | Login, BCryptPasswordEncoder, DaoAuthenticationProvider y rutas de administrador |
| Errores | `controller/ManejoErrores` | Muestra `error/negocio.html` en vez de la página blanca de Spring |

La clase `service/Acceso` es la que comprueba que cada usuario solo toque su apiario.

## QR desde el celular

El QR apunta a la dirección desde la que se abre la página. Para escanearlo desde un celular, abre el sistema con la IP del computador (por ejemplo `http://192.168.1.20:8080`) o agrega en `application.properties` la línea `colmenapro.url-publica=http://192.168.1.20:8080`.

## Cambios de la versión 1.1

- **Tabla `perfil`:** los roles (ADMIN, APICULTOR) están en su propia tabla y `usuario` se relaciona por `id_perfil`.
- **Seguridad como la guía:** `BCryptPasswordEncoder` y `DaoAuthenticationProvider` con `UsuarioDetailsService`.
- **Filtro multicriterio** en Cosechas (apiario, colmena, fechas, tipo de miel, con/sin lote) y Revisiones (apiario, colmena, estado, fechas).
- **Exportar a Excel** los lotes con Apache POI (`/lotes/excel`, botón "Descargar Excel").
- **Eliminar por POST:** apiarios y colmenas ya no se borran con un enlace (protección CSRF).
- **Editar colmena:** el estado, la reina y las plagas solo cambian registrando una revisión.
- **Lotes:** no deja crear más frascos de los que alcanza la miel de la cosecha.
- **Código de cosecha único** y pantalla de error amigable.
