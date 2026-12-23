# Pruebas de la API con Postman · Sprint 3

El equipo usa **Postman** en lugar de Thunder Client. Los archivos exportados sirven en los dos.

## Cómo ejecutarla

1. Cargar la base de datos limpia: en `backend/`, `./mvnw spring-boot:run -Dspring-boot.run.profiles=seed` (**borra los datos**).
2. Arrancar el backend (`backend/README.md`), con `JWT_SECRET` en el `.env`.
3. En Postman, **Import** de los dos `.json` de esta carpeta (reemplazar los anteriores) y elegir el entorno **local**.
4. Colección GeoAdopt → **⋯** → **Run collection**, completa y en orden.

La carpeta **Auth** va la primera: cada login guarda su token en el entorno (`token`, `tokenAdmin`, `tokenRefugio`, `tokenAna`, `tokenNuevo`) y las demás peticiones lo usan como Bearer.

Cada ejecución registra un usuario nuevo, que se queda en la base de datos. El refugio de prueba se borra al final.

## Peticiones

| Carpeta | Petición | Método y ruta | Espera |
|---|---|---|---|
| Auth | Login usuario (Carlos) | POST `/api/auth/login` | 200 |
| Auth | Login admin | POST `/api/auth/login` | 200 |
| Auth | Login refugio (Patitas) | POST `/api/auth/login` | 200 |
| Auth | Login usuario con 3 reportes (Ana) | POST `/api/auth/login` | 200 |
| Auth | Login con contraseña incorrecta (401) | POST `/api/auth/login` | 401 |
| Auth | Registro correcto | POST `/api/auth/registro` | 201 |
| Auth | Registro con email repetido (409) | POST `/api/auth/registro` | 409 |
| Auth | Registro con datos incompletos (400) | POST `/api/auth/registro` | 400 |
| Auth | Login usuario recién registrado | POST `/api/auth/login` | 200 |
| Auth | Mis datos | GET `/api/auth/yo` | 200 |
| Auth | Mis datos sin sesión (401) | GET `/api/auth/yo` | 401 |
| Auth | Mis datos con token falso (401) | GET `/api/auth/yo` | 401 |
| Estado | Estado del servidor | GET `/api/estado` | 200 |
| Reportes | 01 Listar reportes | GET `/api/reportes` | 200 |
| Reportes | 02 Listar reportes con estado no válido (error) | GET `/api/reportes?estado=perdido` | 400 |
| Reportes | 03 Obtener reporte 1 | GET `/api/reportes/1` | 200 |
| Reportes | 04 Obtener reporte que no existe (error) | GET `/api/reportes/999` | 404 |
| Reportes | 05 Obtener reporte con id no numérico (error) | GET `/api/reportes/abc` | 400 |
| Reportes | 06 Crear reporte | POST `/api/reportes` | 201 |
| Reportes | 07 Crear reporte sin fotos - RN-02 (error) | POST `/api/reportes` | 400 |
| Reportes | 08 Crear reporte con 3 abiertos - RN-01 (error) | POST `/api/reportes` | 409 |
| Reportes | 09 Crear reporte sin datos obligatorios (error) | POST `/api/reportes` | 400 |
| Reportes | 10 Modificar reporte nuevo | PUT `/api/reportes/{{idReporteNuevo}}` | 200 |
| Reportes | 11 Modificar reporte que no existe (error) | PUT `/api/reportes/999` | 404 |
| Reportes | 12 Modificar reporte en rescate (error) | PUT `/api/reportes/4` | 409 |
| Reportes | 13 Cancelar reporte nuevo | DELETE `/api/reportes/{{idReporteNuevo}}` | 200 |
| Reportes | 14 Cancelar reporte ya cerrado (error) | DELETE `/api/reportes/5` | 409 |
| Reportes | 15 Cancelar reporte que no existe (error) | DELETE `/api/reportes/999` | 404 |
| Reportes | 16 Listar como usuario solo devuelve los suyos | GET `/api/reportes` | 200 |
| Reportes | 17 Listar reportes sin sesión (401) | GET `/api/reportes` | 401 |
| Reportes | 18 Ver reporte de otro usuario (403) | GET `/api/reportes/4` | 403 |
| Reportes | 19 Reportes de un usuario con el nombre del refugio | GET `/api/usuarios/1/reportes` | 200 |
| Reportes | 20 Reportes de otro usuario (403) | GET `/api/usuarios/2/reportes` | 403 |
| Reportes | 21 Reportes de usuario que no existe (404) | GET `/api/usuarios/999/reportes` | 404 |
| Refugios | 01 Listar refugios verificados (público) | GET `/api/refugios` | 200 |
| Refugios | 02 Obtener refugio 1 (público) | GET `/api/refugios/1` | 200 |
| Refugios | 03 Obtener refugio que no existe (404) | GET `/api/refugios/999` | 404 |
| Refugios | 04 Obtener refugio con id no numérico (400) | GET `/api/refugios/abc` | 400 |
| Refugios | 05 Listar pendientes sin sesión (401) | GET `/api/refugios?verificado=false` | 401 |
| Refugios | 06 Listar pendientes como usuario (403) | GET `/api/refugios?verificado=false` | 403 |
| Refugios | 07 Crear refugio | POST `/api/refugios` | 201 |
| Refugios | 08 Crear un segundo refugio (409) | POST `/api/refugios` | 409 |
| Refugios | 09 Crear refugio sin datos (400) | POST `/api/refugios` | 400 |
| Refugios | 10 Crear refugio como admin (403) | POST `/api/refugios` | 403 |
| Refugios | 11 Modificar mi refugio | PUT `/api/refugios/{{idRefugioNuevo}}` | 200 |
| Refugios | 12 Modificar refugio de otro (403) | PUT `/api/refugios/{{idRefugioNuevo}}` | 403 |
| Refugios | 13 Verificar refugio como usuario (403) | PATCH `/api/refugios/{{idRefugioNuevo}}/verificar` | 403 |
| Refugios | 14 Verificar refugio como admin | PATCH `/api/refugios/{{idRefugioNuevo}}/verificar` | 200 |
| Refugios | 15 Reportes de mi refugio | GET `/api/refugios/1/reportes` | 200 |
| Refugios | 16 Reportes de otro refugio (403) | GET `/api/refugios/2/reportes` | 403 |
| Refugios | 17 Borrar refugio como usuario normal (403) | DELETE `/api/refugios/{{idRefugioNuevo}}` | 403 |
| Refugios | 18 Borrar refugio con animales (409) | DELETE `/api/refugios/1` | 409 |
| Refugios | 19 Borrar refugio como admin | DELETE `/api/refugios/{{idRefugioNuevo}}` | 200 |

## Ejecución completa (Sprint 3)

![Run de la colección](capturas/sprint3-run.png)
