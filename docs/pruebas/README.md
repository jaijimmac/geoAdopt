# Pruebas de la API con Postman · Sprint 2

La guía del sprint propone Thunder Client. El equipo usa **Postman** (aplicación de escritorio), que hace lo mismo: colecciones con carpetas, entornos con variables y tests automáticos en cada petición. Los archivos exportados se pueden importar tanto en Postman como en Thunder Client (Collections → Import).

## Archivos

| Archivo | Contenido |
|---|---|
| `geoadopt.postman_collection.json` | Colección **GeoAdopt**, con las carpetas *Estado* y *Reportes* y 16 peticiones con tests |
| `local.postman_environment.json` | Entorno **local** con la variable `baseUrl` = `http://localhost:8080` |
| `capturas/` | Una captura por petición y otra de la ejecución completa (Run) |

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

Las capturas se hacen con la API conectada a la base de datos de prueba y se guardan en `capturas/` con el número de la petición (`01-listar-reportes.png`…). `capturas/00-run-coleccion.png` es la ejecución completa de la colección.

> **Pendiente:** las capturas se añadirán cuando la base de datos (Neon) esté disponible. Sin base de datos, la API responde 500 en las rutas de reportes.
