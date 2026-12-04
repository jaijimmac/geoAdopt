# Pruebas de la API con Postman · Sprint 2

La guía del sprint propone Thunder Client. El equipo usa **Postman** (aplicación de escritorio), que hace lo mismo: colecciones con carpetas, entornos con variables y tests automáticos en cada petición. Los archivos exportados se pueden importar tanto en Postman como en Thunder Client (Collections → Import).

## Archivos

| Archivo | Contenido |
|---|---|
| `geoadopt.postman_collection.json` | Colección **GeoAdopt**, con las carpetas *Estado* y *Reportes* y 16 peticiones con tests |
| `local.postman_environment.json` | Entorno **local** con la variable `baseUrl` = `http://localhost:8080` |
| `capturas/` | Una captura por petición y dos de la ejecución completa (Run) |

## Cómo ejecutarla

1. Cargar la base de datos limpia: `database/schema.sql` y después `database/datos_prueba.sql`.
2. Arrancar el backend (`backend/README.md`).
3. En Postman: **Import** → seleccionar los dos archivos `.json` de esta carpeta.
4. Arriba a la derecha, elegir el entorno **local**.
5. Para lanzar una petición: abrirla y pulsar **Send**. Los tests aparecen en la pestaña **Test Results** de la respuesta.
6. Para lanzar todas: en la colección GeoAdopt, menú **⋯** → **Run collection** → **Run GeoAdopt**. Se ejecutan en orden.

Todas las URL usan `{{baseUrl}}`. Si la API cambia de puerto o se despliega, basta con cambiar la variable del entorno.

La petición *06 Crear reporte* guarda el id del reporte creado en la variable de colección `idReporteNuevo`. La usan *10 Modificar* y *13 Cancelar*, así que cada ejecución completa deja la base de datos como estaba: el reporte nuevo acaba cerrado y no cuenta para RN-01.

## Peticiones y tests

Cada ruta tiene al menos un caso correcto y un caso de error.

| # | Petición | Método y ruta | Espera | Tests |
|---|---|---|---|---|
| — | Estado del servidor | GET `/api/estado` | 200 | `ok` es `true`, base de datos conectada |
| 01 | Listar reportes | GET `/api/reportes` | 200 | Es una lista con al menos 9 reportes |
| 02 | Listar con estado no válido | GET `/api/reportes?estado=perdido` | 400 | `error` contiene "Estado no válido" |
| 03 | Obtener reporte 1 | GET `/api/reportes/1` | 200 | `id` = 1 y trae fotos |
| 04 | Obtener reporte que no existe | GET `/api/reportes/999` | 404 | `error` contiene "no encontrado" |
| 05 | Obtener con id no numérico | GET `/api/reportes/abc` | 400 | `error` contiene "debe ser un número" |
| 06 | Crear reporte | POST `/api/reportes` | 201 | Tiene `id`; **RN-03**: `asignado` al refugio 1 |
| 07 | Crear sin fotos | POST `/api/reportes` | 400 | `error` contiene "RN-02" |
| 08 | Crear con 3 abiertos (usuario 10) | POST `/api/reportes` | 409 | `error` contiene "RN-01" |
| 09 | Crear sin datos obligatorios | POST `/api/reportes` | 400 | "Datos no válidos" y lista de `detalles` |
| 10 | Modificar reporte nuevo | PUT `/api/reportes/{{idReporteNuevo}}` | 200 | Descripción actualizada |
| 11 | Modificar reporte que no existe | PUT `/api/reportes/999` | 404 | `error` contiene "no encontrado" |
| 12 | Modificar reporte en rescate | PUT `/api/reportes/4` | 409 | `error` contiene "solo se puede modificar" |
| 13 | Cancelar reporte nuevo | DELETE `/api/reportes/{{idReporteNuevo}}` | 200 | `estado` = `cerrado` |
| 14 | Cancelar reporte ya cerrado | DELETE `/api/reportes/5` | 409 | `error` contiene "ya está cerrado" |
| 15 | Cancelar reporte que no existe | DELETE `/api/reportes/999` | 404 | `error` contiene "no encontrado" |

## Capturas

Hechas el 4 de diciembre de 2026 con el backend conectado a la base de datos de Neon, recién cargada con `schema.sql` y `datos_prueba.sql`. Cada captura muestra la petición, el código de respuesta, el JSON devuelto y el número de tests que pasan.

| Petición | Código | Captura |
|---|---|---|
| Estado del servidor | 200 | [`00-estado-servidor.png`](capturas/00-estado-servidor.png) |
| 01 Listar reportes | 200 | [`01-listar-reportes.png`](capturas/01-listar-reportes.png) |
| 02 Listar con estado no válido | 400 | [`02-listar-estado-no-valido.png`](capturas/02-listar-estado-no-valido.png) |
| 03 Obtener reporte 1 | 200 | [`03-obtener-reporte-1.png`](capturas/03-obtener-reporte-1.png) |
| 04 Obtener reporte que no existe | 404 | [`04-obtener-reporte-no-existe.png`](capturas/04-obtener-reporte-no-existe.png) |
| 05 Obtener con id no numérico | 400 | [`05-obtener-reporte-id-no-numerico.png`](capturas/05-obtener-reporte-id-no-numerico.png) |
| 06 Crear reporte (RN-03: asignado al refugio 1) | 201 | [`06-crear-reporte.png`](capturas/06-crear-reporte.png) |
| 07 Crear sin fotos (RN-02) | 400 | [`07-crear-sin-fotos-rn02.png`](capturas/07-crear-sin-fotos-rn02.png) |
| 08 Crear con 3 abiertos (RN-01) | 409 | [`08-crear-tres-abiertos-rn01.png`](capturas/08-crear-tres-abiertos-rn01.png) |
| 09 Crear sin datos obligatorios | 400 | [`09-crear-sin-datos-obligatorios.png`](capturas/09-crear-sin-datos-obligatorios.png) |
| 10 Modificar reporte nuevo | 200 | [`10-modificar-reporte.png`](capturas/10-modificar-reporte.png) |
| 11 Modificar reporte que no existe | 404 | [`11-modificar-no-existe.png`](capturas/11-modificar-no-existe.png) |
| 12 Modificar reporte en rescate | 409 | [`12-modificar-en-rescate.png`](capturas/12-modificar-en-rescate.png) |
| 13 Cancelar reporte nuevo | 200 | [`13-cancelar-reporte.png`](capturas/13-cancelar-reporte.png) |
| 14 Cancelar reporte ya cerrado | 409 | [`14-cancelar-ya-cerrado.png`](capturas/14-cancelar-ya-cerrado.png) |
| 15 Cancelar reporte que no existe | 404 | [`15-cancelar-no-existe.png`](capturas/15-cancelar-no-existe.png) |

### Ejecución completa (Run)

Resultado: **16 peticiones, 37 tests, 37 correctos, 0 fallos y 0 errores** (entorno `local`).

![Run de la colección, inicio](capturas/run-coleccion-1.png)

![Run de la colección, final](capturas/run-coleccion-2.png)
