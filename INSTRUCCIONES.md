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
- Los usuarios de prueba se crean solos al arrancar si no existen (`service/UsuariosIniciales`). Cambia estas claves antes de entregar el software a un cliente.

## Módulo de usuarios y perfiles (solo administrador)

Menú **Administración › Usuarios** (`/usuarios`). Solo lo ve y lo usa el perfil ADMIN: la ruta está protegida en `SecurityConfig` (`hasRole("ADMIN")`) y `UsuarioService` lo vuelve a revisar.

| Ruta | Qué hace |
|---|---|
| `GET /usuarios` | Lista: nombre, usuario, perfil, apiario, estado (Activo / Inactivo) y acciones |
| `GET /usuarios/nuevo` | Formulario para crear |
| `GET /usuarios/editar/{id}` | Formulario para editar (la contraseña nunca se muestra) |
| `POST /usuarios/guardar` | Crea o actualiza |
| `POST /usuarios/estado/{id}` | Activa o desactiva (los usuarios no se borran) |

Reglas (en `UsuarioService`, con mensajes junto a cada campo):

- Nombre, usuario y perfil obligatorios; el usuario no se puede repetir (sin importar mayúsculas).
- El perfil sale de la tabla `perfil`. APICULTOR necesita apiario; ADMIN no lleva apiario.
- Contraseña de mínimo 8 caracteres, obligatoria al crear. Al editar, si se deja vacía se conserva la actual. Se guarda cifrada con BCrypt (el `PasswordEncoder` de `SecurityConfig`).
- El administrador no puede desactivarse a sí mismo, ni quitarse el perfil ADMIN, ni cambiar su propio usuario mientras tiene la sesión abierta.
- Siempre queda al menos un ADMIN activo.
- Un usuario inactivo no puede iniciar sesión: `UsuarioDetailsService` lo marca como deshabilitado y el login muestra "Tu cuenta está desactivada". Ese aviso solo aparece si la contraseña es correcta, para no revelar qué cuentas existen.

Los formularios usan el DTO `UsuarioForm`, no la entidad, para que el hash de la contraseña nunca llegue a la vista.

## Reportes en Excel

Los tres reportes usan la misma plantilla con la identidad de ColmenaPro (`service/ExcelPlantilla`): logo, título café, "Generado el … por …" con el usuario y su apiario, fila de títulos color miel, filas alternadas, fechas reales dd/mm/yyyy, etiquetas de estado con color, fila de totales con fórmulas, paneles inmovilizados, autofiltro y configuración de impresión (horizontal, 1 página de ancho, pie "ColmenaPro · Página X de Y").

| Botón | Ruta | Exporta | Total | Archivo |
|---|---|---|---|---|
| Lotes › Descargar Excel | `GET /lotes/excel` | Todos los lotes que el usuario puede ver | Frascos y kg envasados | `lotes_colmenapro_yyyy-MM-dd.xlsx` |
| Cosechas › Descargar Excel | `GET /cosechas/excel` | Lo mismo que muestra el filtro multicriterio | Kg cosechados | `cosechas_colmenapro_yyyy-MM-dd.xlsx` |
| Revisiones › Descargar Excel | `GET /revisiones/excel` | Lo mismo que muestra el filtro (sin filtro: las últimas 30) | Cantidad de revisiones | `revisiones_colmenapro_yyyy-MM-dd.xlsx` |

- El botón lleva los parámetros del filtro actual, y el controlador recibe el mismo `FiltroCosecha` / `FiltroRevision` y llama a `filtrar(f)`: así el Excel trae exactamente las filas de la tabla.
- Debajo del encabezado sale "Filtros aplicados: …" con los criterios usados, o "Sin filtros".
- Respeta el permiso por apiario: el apicultor solo exporta lo suyo.
- Clases: `ExcelPlantilla` (todo el trabajo de Apache POI), `ExcelBase` (usuario, apiario y nombre del archivo) y `ExcelLotesService`, `ExcelCosechasService`, `ExcelRevisionesService` (columnas, filas y totales de cada reporte).

## Usabilidad y accesibilidad

- Cada campo tiene `<label for>`; los obligatorios llevan `*` y la nota "Campo obligatorio". Los errores salen junto al campo.
- Textos de ayuda en los campos menos obvios (cuadros, año de la reina, humedad, gramos por frasco, plagas…).
- Menú con la página actual marcada (`aria-current="page"`), migas de pan (Panel › Apiarios › …) y enlace "Saltar al contenido".
- Foco visible al navegar con el teclado y contraste WCAG AA en textos, botones y etiquetas.
- En el celular: menú plegable con el botón "Menú", tablas con desplazamiento horizontal y panal ajustado al ancho.
- Estados vacíos que dicen qué hacer, y mensajes de éxito después de guardar o eliminar.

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
| DTO | `dto` | FiltroCosecha, FiltroRevision (criterios del filtro multicriterio) y UsuarioForm (formulario de usuarios, sin el hash de la contraseña) |
| DAO | `dao` | Interfaces que extienden CrudRepository (ApiarioDao, ColmenaDao, RevisionDao, CosechaDao, LoteDao, UsuarioDao, PerfilDao) |
| Service | `service` | Interfaz `IXService` y su implementación `XService` (Apiario, Colmena, Revision, Cosecha, Lote, Resumen, Usuario) |
| Reportes | `service` | `ExcelPlantilla`, `ExcelBase`, `ExcelLotesService`, `ExcelCosechasService`, `ExcelRevisionesService` |
| Permisos | `service/Acceso` | Comprueba que cada usuario solo toque su apiario |
| Controller | `controller` | Un controlador por módulo, con flujo `redirect:/` y mensajes de éxito o error |
| View | `resources/templates` | Vistas Thymeleaf con fragmentos comunes en `fragments/layout.html`; estilos en `static/css/style.css` |
| Seguridad | `web/SecurityConfig` | Login, BCryptPasswordEncoder, DaoAuthenticationProvider, rutas de administrador y cuenta desactivada |
| Errores | `controller/ManejoErrores` | Muestra `error/negocio.html` en vez de la página blanca de Spring |

Todas las clases de `service`, los controladores, `SecurityConfig`, `Acceso` y los DTO tienen Javadoc en español: qué hace la clase y cada método público (`@param`, `@return`, `@throws`). Los métodos de las clases `XService` heredan el Javadoc de su interfaz `IXService`.

## Patrones de diseño usados

| Patrón | Dónde está en el código | Cómo se ve |
|---|---|---|
| **MVC** | `controller` (Controlador), `domain` + `service` (Modelo), `resources/templates` (Vista) | El controlador recibe la petición, pide los datos al servicio, los pone en el `Model` y devuelve el nombre de la vista Thymeleaf. |
| **DAO** | Paquete `dao` (por ejemplo `UsuarioDao extends CrudRepository<Usuario, Integer>`) | El acceso a la base de datos queda separado en interfaces; el resto del código no escribe SQL. |
| **Singleton** | Los beans de Spring: clases con `@Service`, `@Controller`, `@Component`, `@Configuration` y los `@Bean` de `SecurityConfig` (por ejemplo `passwordEncoder()`) | Spring crea una sola instancia de cada bean y la inyecta con `@Autowired` donde se necesite. |
| **Builder** | `service/UsuarioDetailsService`: `User.builder().username(...).password(...).roles(...).disabled(...).build()` | El usuario de Spring Security se arma paso a paso y se termina con `build()`. |
| **Chain of Responsibility** | `web/SecurityConfig.filterChain(...)` (`SecurityFilterChain`) | Cada petición pasa por una cadena de filtros (sesión, CSRF, login, permisos); cada uno hace su parte y pasa al siguiente o la detiene. |
| **Proxy** | Métodos con `@Transactional` en las clases `XService`, y las interfaces de `dao` | Spring envuelve el servicio en un proxy que abre y cierra la transacción; Spring Data crea en tiempo de ejecución la clase que implementa cada DAO. |
| **Facade** | Capa `service` (por ejemplo `CosechaService`, `UsuarioService`) | El controlador hace una sola llamada (`guardar`, `filtrar`) y el servicio reúne DAO, permisos (`Acceso`) y reglas de negocio. |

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

## Cambios de la lista de chequeo

- **Módulo de usuarios y perfiles** para el administrador (crear, editar, activar y desactivar; ver arriba).
- **Reportes en Excel desde los filtros** de cosechas y revisiones, con la misma plantilla de lotes.
- **Usabilidad y accesibilidad** en todas las páginas internas.
- **Documentación técnica:** Javadoc en español y la sección de patrones de diseño.
- La base de datos no se recrea: con `ddl-auto=update` las tablas existentes se conservan.
