# API de Geo Adopt

Diseño del backend y del CRUD. En el Sprint 1 se decidió cómo será (rutas, datos y respuestas); en el Sprint 2 se programa. Ya está implementada la ruta `GET /api/estado`.

**Stack definitivo:** React + Tailwind CSS (frontend) · **Spring Boot 4 / Java 21** (backend) · **PostgreSQL** (base de datos).

Las historias de usuario (HU) y las reglas de negocio (RN) son las del documento de la primera entrega. Las entidades son las del modelo E/R: `USUARIO`, `REFUGIO`, `REPORTE`, `ANIMAL`, `FOTO` y `SOLICITUD_ADOPCION`.

---

## 1. Backend: Spring Boot + PostgreSQL

| Pieza | Tecnología | Para qué |
|---|---|---|
| Framework | Spring Boot 4 (Java 21) | API REST |
| Base de datos | PostgreSQL | Guardar usuarios, refugios, reportes, animales, fotos y solicitudes |
| Acceso a datos | Spring Data JPA + driver de PostgreSQL | Consultas y repositorios |
| Seguridad | Spring Security (JWT + bcrypt) | Inicio de sesión, contraseñas cifradas y roles |
| Validación | Spring Validation | Comprobar los datos que llegan en cada petición |

Motivos:

1. Es el lenguaje que más domina el equipo (Java, visto en Programación y Acceso a Datos), así que el CRUD del Sprint 2 se programa más rápido y con menos errores.
2. Arquitectura por capas (controller → service → repository) que ya aplicamos en clase y que encaja con los módulos del proyecto.
3. Spring Security cubre JWT, bcrypt y la comprobación de roles en el servidor (RN-05, RN-08) sin librerías sueltas.
4. Spring Data JPA trabaja directamente con PostgreSQL mediante el driver oficial.
5. El repositorio ya estaba creado con Spring Boot: no hay que rehacer el proyecto.

**Cambio respecto a la primera entrega.** El documento mezclaba tecnologías: la tabla 5.1 hablaba de Spring Boot y PostgreSQL, el diagrama de arquitectura mostraba otro backend y el repositorio usaba MySQL. Se unifica todo en **React + Spring Boot + PostgreSQL** en el código, en este documento, en `framework.md`, en los README y en el apartado 5.1 del documento corregido (ver `docs/cambios.md`).

---

## 2. Convenciones de la API

- **Base:** `/api`. Formato **JSON** en peticiones y respuestas.
- **Autenticación:** cabecera `Authorization: Bearer <token>` (JWT). El token se obtiene en `/api/auth/login` y caduca a las 2 horas. Las rutas públicas están en la tabla de permisos.
- **Roles** (campo `rol` de `USUARIO`): `usuario` (ciudadano y adoptante), `refugio` y `admin`. Los permisos se comprueban siempre en el servidor.
- **Ubicación:** `latitud` y `longitud` (números decimales).
- **Fotos:** no se envían en el JSON. La app las sube al almacenamiento de objetos y manda **las URLs** en el campo `fotos`.
- **Estados** (en el JSON van en minúsculas; en la base de datos se guardan igual pero en mayúsculas, p. ej. `EN_RESCATE`):
  - Reporte: `enviado`, `asignado`, `en_rescate`, `rescatado`, `cerrado`.
  - Animal: `disponible`, `en_tramite`, `adoptado`.
  - Solicitud: `pendiente`, `aceptada`, `rechazada`.
  - Refugio: campo `verificado` (`false` hasta que lo apruebe un administrador).
- **Nombres:** los campos del JSON van en camelCase (`capacidadMax`, `idReporte`) y las columnas de la base de datos en snake_case (`capacidad_max`, `id_reporte`). La conversión la hacen los DTO y mappers de cada módulo.

**Tabla de permisos** (rutas implementadas)

| Acción | Sin sesión | Usuario | Refugio | Administrador |
|---|---|---|---|---|
| Ver el estado, registrarse e iniciar sesión | Sí | Sí | Sí | Sí |
| Ver sus propios datos (`/api/auth/yo`) | No (401) | Sí | Sí | Sí |
| Ver refugios verificados | Sí | Sí | Sí | Sí |
| Ver refugios sin verificar | No (401; 404 por id) | Solo el suyo, por id | Solo el suyo, por id | Todos |
| Dar de alta un refugio | No (401) | Sí, uno | Sí, uno | No (403) |
| Editar o borrar un refugio | No (401) | Solo el suyo (403) | Solo el suyo (403) | Sí |
| Verificar un refugio | No (401) | No (403) | No (403) | Sí |
| Crear un reporte | No (401) | Sí | Sí | Sí |
| Ver reportes | No (401) | Los suyos (403) | Los suyos y los asignados a su refugio (403) | Todos |
| Modificar o cancelar un reporte | No (401) | Los suyos (403) | Los que creó (403) | Todos |

**Códigos de respuesta**

| Código | Significado |
|---|---|
| 200 | Correcto |
| 201 | Recurso creado |
| 400 | Datos no válidos o incompletos |
| 401 | Sin sesión o credenciales incorrectas |
| 403 | Sin permisos para esa acción |
| 404 | No existe el recurso |
| 409 | Se incumple una regla de negocio (límites, capacidad, adopción en trámite…) |

**Formato de error** (igual en toda la API; lo genera `common/error/ManejadorErrores.java`):

```json
{ "error": "Mensaje que se entiende" }
```

Cuando fallan varios campos de la petición se añade `detalles` con uno por campo:

```json
{
  "error": "Datos no válidos: especie: es obligatoria, latitud: es obligatoria (RN-02)",
  "detalles": ["especie: es obligatoria", "latitud: es obligatoria (RN-02)"]
}
```

| Situación | Código | Ejemplo de `error` |
|---|---|---|
| Faltan datos, valores fuera de rango o no se cumple RN-02 | 400 | `Todo reporte necesita ubicación y al menos una foto (RN-02)` |
| JSON mal formado o tipo incorrecto (`"latitud": "abc"`) | 400 | `El cuerpo de la petición no es un JSON válido o algún dato tiene un tipo incorrecto` |
| Id que no es un número (`/api/reportes/abc`) | 400 | `El parámetro 'id' debe ser un número` |
| Falta el token | 401 | `Debes iniciar sesión` |
| Token falso o caducado | 401 | `Sesión caducada o token no válido` |
| El rol no lo permite o el dato es de otro usuario | 403 | `No tienes permiso` |
| No existe el recurso | 404 | `Reporte no encontrado` |
| Choca con el estado de los datos (RN-01, reporte cerrado…) | 409 | `Ya tienes 3 reportes abiertos. Cierra alguno para crear otro (RN-01)` |
| Fallo inesperado | 500 | `Error interno del servidor` (el detalle solo se escribe en el log del servidor) |

Los errores de PostgreSQL (claves ajenas, CHECK) nunca se envían tal cual: se responde 409 con un mensaje genérico y el detalle queda en el log.

---

## 3. Tablas de rutas

### 3.1 Autenticación y usuarios

| Método | Ruta | Qué hace | Qué recibe | Devuelve | HU / RN |
|---|---|---|---|---|---|
| POST | `/api/auth/registro` | Crea una cuenta con rol `usuario`. **Implementada** (el email de confirmación está pendiente) | `nombre`, `email`, `password`, `telefono` (opcional), `aceptaPrivacidad` | 201, 400 o 409 (email ya registrado) | HU-01 |
| GET | `/api/auth/confirmar/:token` | Activa la cuenta con el enlace del email | `token` en la ruta | 200 o 400 | HU-01 |
| POST | `/api/auth/login` | Inicia sesión. **Implementada** | `email`, `password` | 200 + `{ token, usuario }`, o 401 (sin decir qué dato falló) | HU-02 |
| GET | `/api/auth/yo` | Datos del usuario del token, sin la contraseña. **Implementada** | token | 200 o 401 | HU-02 |
| GET | `/api/usuarios/:id/reportes` | Reportes de un usuario con el nombre del refugio. **Implementada** | `estado` (opcional) | 200, 400, 401, 403 o 404 | HU-06 |
| GET | `/api/usuarios/me` | Muestra los datos del usuario autenticado | token | 200 o 401 | HU-15 |
| PUT | `/api/usuarios/me` | Edita nombre y teléfono | `nombre`, `telefono` | 200, 400 o 401 | HU-15 |
| GET | `/api/usuarios/me/datos` | Descarga todos sus datos en JSON | token | 200 o 401 | HU-15 |
| DELETE | `/api/usuarios/me` | Elimina la cuenta: borra datos personales y anonimiza los reportes | token | 200 o 401 | HU-15 |

### 3.2 Refugios

Implementadas en el Sprint 3 (`backend/src/main/java/org/example/geoadopt/shelter/`).

| Método | Ruta | Quién | Qué hace | Qué recibe | Devuelve | HU / RN |
|---|---|---|---|---|---|---|
| POST | `/api/refugios` | Usuario, refugio | Da de alta su refugio (queda `verificado: false`) | `nombre`, `cif`, `direccion`, `latitud`, `longitud`, `capacidadMax` | 201, 400, 401, 403 o 409 (CIF repetido o ya tiene refugio) | HU-03 |
| GET | `/api/refugios` | Público | Lista los verificados. El administrador ve todos y puede filtrar con `?verificado=false` | `verificado` (opcional) | 200, 400, 401 o 403 | HU-04 |
| GET | `/api/refugios/:id` | Público | Muestra un refugio | `id` en la ruta | 200, 400 o 404 | HU-11 |
| GET | `/api/refugios/:id/reportes` | Su gestor, admin | Reportes asignados al refugio | `estado` (opcional) | 200, 400, 401, 403 o 404 | HU-08, RN-08 |
| PUT | `/api/refugios/:id` | Su gestor, admin | Edita los datos y la capacidad | los mismos campos que el POST | 200, 400, 401, 403, 404 o 409 (CIF repetido o capacidad menor que los animales que tiene) | HU-03, RN-06 |
| PATCH | `/api/refugios/:id/verificar` | Admin | Aprueba el refugio y da el rol `refugio` a su gestor | `id` en la ruta | 200, 401, 403 o 404 | HU-04, RN-05 |
| DELETE | `/api/refugios/:id` | Su gestor, admin | Borra el refugio; su gestor vuelve a ser `usuario` | `id` en la ruta | 200, 401, 403, 404 o 409 (tiene animales o reportes abiertos) | HU-03 |

El rol va dentro del token: tras verificar o borrar un refugio, su gestor tiene que volver a iniciar sesión para que el cambio de rol se aplique.

### 3.3 Reportes (entidad principal)

| Método | Ruta | Qué hace | Qué recibe | Devuelve | HU / RN |
|---|---|---|---|---|---|
| GET | `/api/reportes` | Lista los reportes del usuario autenticado | `estado` (opcional) | 200 + lista | HU-06 |
| GET | `/api/reportes/cercanos` | El refugio ve en el mapa los reportes pendientes cercanos | `lat`, `lng`, `radioKm`, `especie` y `urgencia` (opcionales) | 200 + lista (sin datos personales del ciudadano) o 403 | HU-07, RN-08 |
| GET | `/api/reportes/:id` | Muestra un reporte y su estado | `id` en la ruta | 200, 403 o 404 | HU-06, RN-08 |
| POST | `/api/reportes` | Crea un reporte y lo asigna al refugio más cercano con plazas | `especie`, `descripcion` (opcional), `latitud`, `longitud`, `fotos` | 201 (nuevo), 200 (vinculado a uno existente), 400 o 409 | HU-05, RN-01, RN-02, RN-03 |
| PUT | `/api/reportes/:id` | Cambia especie o descripción mientras esté en estado `enviado` | campos a cambiar | 200, 400, 403 o 404 | HU-05 |
| PATCH | `/api/reportes/:id/estado` | El refugio actualiza el estado (`en_rescate`, `rescatado`, `cerrado`) | `estado` | 200, 400, 403 o 404 | HU-06 |
| POST | `/api/reportes/:id/aceptar` | El refugio acepta el rescate y el ciudadano recibe un aviso | `id` en la ruta | 200, 403, 404 o 409 (sin plazas) | HU-08, RN-06 |
| POST | `/api/reportes/:id/rechazar` | El refugio rechaza y el reporte pasa al siguiente refugio | `id` en la ruta | 200, 403 o 404 | HU-08, RN-04 |
| DELETE | `/api/reportes/:id` | El ciudadano cancela su reporte (pasa a `cerrado`, no se borra) | `id` en la ruta | 200, 403 o 404 | HU-06 |

#### CRUD implementado en el Sprint 2

Las cinco operaciones de la entidad principal están programadas y trabajan contra PostgreSQL (tablas `reporte` y `foto`). Código: `backend/src/main/java/org/example/geoadopt/report/`.

| Método | Ruta | Qué hace | Respuesta correcta | Si algo falla |
|---|---|---|---|---|
| GET | `/api/reportes` | Lista los reportes, ordenados por id. Filtros opcionales `?estado=enviado` y `?idUsuario=1` | 200 + lista JSON (vacía si no hay) | 400 si el estado no existe |
| GET | `/api/reportes/:id` | Devuelve un reporte con sus fotos | 200 + objeto JSON | 404 si no existe |
| POST | `/api/reportes` | Crea un reporte y guarda sus fotos | 201 + reporte creado con su `id` | 400 si los datos no valen |
| PUT | `/api/reportes/:id` | Modifica `especie` y `descripcion` | 200 + reporte modificado | 400 o 404 |
| DELETE | `/api/reportes/:id` | Cancela el reporte: pasa a `cerrado` y no se borra la fila | 200 + reporte cancelado | 404 si no existe |

Con el inicio de sesión del Sprint 3:

- **El autor del reporte sale del token.** Si se envía `idUsuario` en el cuerpo del POST, se ignora.
- **`GET /api/reportes` devuelve solo los reportes que el usuario puede ver** (tabla de permisos). `?idUsuario=` sirve al administrador para filtrar; pedir los de otro usuario da 403.
- **Todas las rutas necesitan token** (401) y comprueban de quién es el reporte (403).
- La respuesta incluye `nombreRefugio`, que se obtiene con un JOIN de `reporte` y `refugio`.

Cuerpo de `POST /api/reportes`:

```json
{
  "especie": "Perro",
  "descripcion": "Perro mediano de pelo marrón, parece herido en una pata",
  "latitud": 37.3891,
  "longitud": -5.9845,
  "fotos": ["https://geoadopt.es/fotos/reporte-nuevo.jpg"]
}
```

Cuerpo de `PUT /api/reportes/:id`:

```json
{
  "especie": "Perro",
  "descripcion": "Perro mediano, cojea de la pata trasera izquierda"
}
```

#### Reglas de negocio programadas (Sprint 2)

Las reglas se comprueban en el servidor, en `report/service/ReporteService.java`, aunque el formulario también lo haga: con Postman cualquiera puede saltarse el frontend.

| Ruta | Regla | Qué comprueba la API | Si no se cumple |
|---|---|---|---|
| POST `/api/reportes` | Datos obligatorios | `especie`, `latitud` y `longitud` presentes y en rango | 400 |
| POST `/api/reportes` | **RN-02** | Ubicación (`latitud`, `longitud`) y al menos una URL en `fotos` | 400 + `...al menos una foto (RN-02)` |
| POST `/api/reportes` | **RN-01** | El usuario no tiene ya 3 reportes abiertos (`enviado`, `asignado` o `en_rescate`) | 409 + `Ya tienes 3 reportes abiertos... (RN-01)` |
| POST `/api/reportes` | **RN-03** | Busca el refugio **verificado** más cercano (fórmula de Haversine) con plazas libres (animales no adoptados < `capacidad_max`). Si lo hay, el reporte queda `asignado` a ese refugio; si no, queda `enviado` sin refugio | — (no es un error) |
| PUT `/api/reportes/:id` | Datos obligatorios | `especie` presente | 400 |
| PUT `/api/reportes/:id` | Modificable | Solo mientras el reporte esté `enviado` o `asignado` (antes del rescate) | 409 |
| DELETE `/api/reportes/:id` | Cancelable | No se cancela un reporte `cerrado` ni `rescatado` | 409 |
| GET `/api/reportes` | Filtro válido | `estado` debe ser uno de los cinco estados | 400 |
| GET, PUT, DELETE `/:id` | Existe | El reporte existe y el id es un número | 404 / 400 |

> **Cambio respecto al diseño del Sprint 1.** El PUT se permite también en estado `asignado`, porque con RN-03 casi todos los reportes nuevos pasan a `asignado` en el momento de crearse.
>
> **Pendiente:** vincular un reporte a otro existente a menos de 100 m en las últimas 48 h (HU-05) y RN-04 (reasignación a las 24 h).

### 3.4 Animales

| Método | Ruta | Qué hace | Qué recibe | Devuelve | HU / RN |
|---|---|---|---|---|---|
| GET | `/api/animales` | Busca animales (solo `disponible`) | `especie`, `tamano`, `edadMax`, `lat`, `lng`, `radioKm` (todos opcionales) | 200 + lista (lista vacía si no hay resultados) | HU-10 |
| GET | `/api/animales/:id` | Muestra la ficha completa | `id` en la ruta | 200 o 404 | HU-11 |
| POST | `/api/animales` | El refugio publica la ficha de un animal | `especie`, `edadAprox`, `sexo`, `estadoSalud`, `vacunado`, `fotos` (mín. 1), `nombre`, `tamano`, `idReporte` (opcionales) | 201, 400, 403 (refugio no verificado) o 409 (capacidad llena) | HU-09, RN-05, RN-06 |
| PUT | `/api/animales/:id` | El refugio edita la ficha | campos a cambiar | 200, 400, 403 o 404 | HU-09 |
| DELETE | `/api/animales/:id` | El refugio retira la ficha | `id` en la ruta | 200, 403 o 404 | HU-09 |

### 3.5 Solicitudes de adopción

| Método | Ruta | Qué hace | Qué recibe | Devuelve | HU / RN |
|---|---|---|---|---|---|
| POST | `/api/solicitudes` | El adoptante envía una solicitud (queda `pendiente`) | `idAnimal`, `vivienda`, `experiencia`, `familia` | 201, 400, 404 o 409 (animal con adopción en trámite o ya tiene 2 pendientes) | HU-12, RN-07 |
| GET | `/api/solicitudes` | Adoptante: sus solicitudes. Refugio: las de sus animales | `estado` (opcional) | 200 + lista | HU-12, HU-13, RN-08 |
| GET | `/api/solicitudes/:id` | Muestra una solicitud | `id` en la ruta | 200, 403 o 404 | HU-13 |
| PATCH | `/api/solicitudes/:id` | El refugio acepta o rechaza. Al aceptar, el animal pasa a `en_tramite` | `estado` (`aceptada` o `rechazada`) | 200, 400, 403, 404 o 409 | HU-13, RN-07 |
| DELETE | `/api/solicitudes/:id` | El adoptante retira una solicitud pendiente | `id` en la ruta | 200, 403 o 404 | HU-12 |

### 3.6 Estado del servidor

| Método | Ruta | Qué hace | Qué recibe | Devuelve | HU / RN |
|---|---|---|---|---|---|
| GET | `/api/estado` | Comprueba que el servidor está funcionando y si hay conexión con PostgreSQL. **Implementada** (`common/estado/EstadoController.java`) | nada | 200 + `{ "ok": true, "servicio", "baseDatos", "fecha" }` | — |

Ejemplo de respuesta:

```json
{
  "ok": true,
  "servicio": "geoadopt-api",
  "baseDatos": "conectada",
  "fecha": "2026-12-03T14:00:00+01:00"
}
```

Si PostgreSQL no responde, la ruta sigue devolviendo 200 con `"baseDatos": "sin conexión"`: así se distingue un fallo de la API de un fallo de la base de datos.

---

## 4. Ejemplos JSON: `POST /api/reportes`

Respuestas reales de la API con los datos de `database/datos_prueba.sql`.

**Petición**

```http
POST /api/reportes
Authorization: Bearer <token>
Content-Type: application/json
```

```json
{
  "especie": "Perro",
  "descripcion": "Perro mediano de pelo marrón, parece herido en una pata",
  "latitud": 37.3891,
  "longitud": -5.9845,
  "fotos": ["https://geoadopt.es/fotos/reporte-nuevo.jpg"]
}
```

**Respuesta 201** (reporte creado y asignado al refugio más cercano con plazas, RN-03: el 1, Refugio Patitas de Sevilla)

```json
{
  "id": 10,
  "idUsuario": 1,
  "idRefugio": 1,
  "nombreRefugio": "Refugio Patitas",
  "especie": "Perro",
  "descripcion": "Perro mediano de pelo marrón, parece herido en una pata",
  "latitud": 37.3891,
  "longitud": -5.9845,
  "estado": "asignado",
  "fecha": "2026-12-04T15:18:34.009+01:00",
  "fotos": ["https://geoadopt.es/fotos/reporte-nuevo.jpg"]
}
```

**Respuesta 400** (sin fotos, RN-02)

```json
{ "error": "Todo reporte necesita ubicación y al menos una foto (RN-02)" }
```

**Respuesta 409** (con el token de Ana, que ya tiene 3 reportes abiertos, RN-01)

```json
{ "error": "Ya tienes 3 reportes abiertos. Cierra alguno para crear otro (RN-01)" }
```

---

## 5. Notas de diseño

- **RN-03 (asignación al refugio más cercano):** se resuelve dentro del `POST /api/reportes`, con una consulta en PostgreSQL que calcula la distancia (fórmula de Haversine sobre `latitud` y `longitud`) y elige el refugio verificado más cercano con plazas.
- **RN-04 (reasignación a las 24 h):** no es una ruta, sino una tarea programada del servidor (`@Scheduled` de Spring) que mueve al siguiente refugio los reportes sin respuesta. Rechazar un reporte hace lo mismo al instante.
- **Contraseñas:** se guardan con bcrypt (`BCryptPasswordEncoder`, columna `usuario.password_hash`).
- **RN-08 (privacidad):** el teléfono y la ubicación exacta del usuario solo aparecen en las respuestas del refugio al que está asignado el caso.
- **RN-05 (refugio verificado):** las rutas de animales y de rescates devuelven 403 si el refugio tiene `verificado: false`.

---

## 6. Arrancar el backend

Requisitos: JDK 21 o superior y PostgreSQL con la base de datos cargada (`database/README.md`).

```bash
cp .env .env          # en la raíz; rellena DB_USER y DB_PASSWORD
cd backend
./mvnw spring-boot:run        # en Windows: mvnw.cmd spring-boot:run
```

Comprobación:

```bash
curl http://localhost:8080/api/estado
# {"ok":true,"servicio":"geoadopt-api","baseDatos":"conectada","fecha":"..."}
```

Más detalles en `backend/README.md`.
