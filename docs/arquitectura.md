# Arquitectura del backend · capas y configuración

El backend de GeoAdopt (Spring Boot) está organizado **en capas**: cada clase tiene una única responsabilidad. Así es más fácil repartir el trabajo, encontrar errores y cambiar una parte sin romper las demás.

## 1. Recorrido de una petición

```mermaid
flowchart LR
    C[Cliente<br/>Postman / React] -->|HTTP + JSON| CT[Controlador<br/>ReporteController]
    CT -->|DTO| S[Servicio<br/>ReporteService]
    S -->|Entidad| R[Repositorio<br/>ReporteRepository]
    R -->|SQL preparado| BD[(PostgreSQL)]
    S -. error .-> E[ManejadorErrores]
    E -->|"{ error: ... }"| C
```

Ejemplo con `POST /api/reportes`:

1. **Controlador** (`ReporteController`): recibe el JSON, comprueba el formato con `@Valid` y llama a `servicio.crear(datos)`. Si todo va bien, responde **201**.
2. **Servicio** (`ReporteService`): aplica las reglas de negocio (RN-01, RN-02 y RN-03). Si alguna falla, lanza `ApiException` con el código adecuado (400, 404 o 409).
3. **Mapper** (`ReporteMapper`): convierte el JSON (DTO) en la entidad `Reporte` y al revés.
4. **Repositorio** (`ReporteRepository`): guarda en las tablas `reporte` y `foto` con Spring Data JPA, siempre con consultas preparadas.
5. **Manejador de errores** (`ManejadorErrores`): si algo ha fallado en cualquier capa, devuelve `{ "error": "..." }`. Un fallo inesperado da **500** sin detalles internos.

## 2. Qué hace y qué no hace cada capa

| Capa | Paquete / clase | Qué hace | Qué NO hace |
|---|---|---|---|
| Controlador | `report/controller/ReporteController` | Asocia método + URL (`@GetMapping`, `@PostMapping`…), lee `@PathVariable`, `@RequestParam` y `@RequestBody`, y responde con el código HTTP | Reglas de negocio ni SQL |
| DTO | `report/dto/ReporteRequest`, `ReporteUpdateRequest`, `ReporteResponse` | Define el JSON de entrada y salida y sus validaciones de formato (`@NotBlank`, `@DecimalMin`…) | Lógica |
| Servicio | `report/service/ReporteService` | Aplica las reglas de negocio y decide qué se guarda | Conocer la petición HTTP ni escribir SQL |
| Mapper | `report/mapper/ReporteMapper` | Convierte entre DTO y entidad | Decidir nada |
| Repositorio | `report/repository/ReporteRepository` | Habla con PostgreSQL (`JpaRepository` y consultas nativas con parámetros `:lat`, `:id`) | Decidir si algo está permitido |
| Entidad | `report/entity/Reporte`, `Foto`, `EstadoReporte` | Representa las tablas `reporte` y `foto` | Lógica |
| Errores | `common/error/ApiException`, `ErrorRespuesta`, `ManejadorErrores` | Un único formato de error para toda la API | — |
| Configuración | `common/config/SecurityConfig`, `application.properties` | Rutas públicas, CORS y conexión a la base de datos | — |

Equivalencia con la estructura de Node + Express de la guía del sprint:

| Guía (Express) | GeoAdopt (Spring Boot) |
|---|---|
| `routes/` + `controllers/` | `controller/` (en Spring, la ruta va en la anotación del método del controlador) |
| `services/` | `service/` |
| `repositories/` | `repository/` (+ `entity/` para las tablas) |
| `utils/errores.js` + manejador en `app.js` | `common/error/` |
| `db.js` + `dotenv` | `application.properties` + `.env` |

## 3. Estructura de carpetas

```
backend/
├── pom.xml
├── mvnw / mvnw.cmd / .mvn/          ← Maven incluido (no hace falta instalarlo)
└── src/
    ├── main/
    │   ├── java/org/example/geoadopt/
    │   │   ├── GeoAdoptApplication.java
    │   │   ├── report/                  ← entidad principal (Sprint 2)
    │   │   │   ├── controller/  ReporteController
    │   │   │   ├── service/     ReporteService
    │   │   │   ├── repository/  ReporteRepository
    │   │   │   ├── entity/      Reporte, Foto, EstadoReporte
    │   │   │   ├── dto/         ReporteRequest, ReporteUpdateRequest, ReporteResponse
    │   │   │   └── mapper/      ReporteMapper
    │   │   ├── user/  shelter/  animal/  adoptionrequest/   ← misma estructura en el Sprint 3
    │   │   └── common/
    │   │       ├── config/   SecurityConfig
    │   │       ├── error/    ApiException, ErrorRespuesta, ManejadorErrores
    │   │       └── estado/   EstadoController (GET /api/estado)
    │   └── resources/application.properties   ← lee el .env
    └── test/java/org/example/geoadopt/        ← pruebas JUnit
```

## 4. Configuración en `.env`

Las credenciales **nunca** se escriben en el código. `application.properties` las lee del archivo `.env` de la raíz del repositorio:

```properties
spring.config.import=optional:file:../.env[.properties],optional:file:.env[.properties]
spring.datasource.url=jdbc:postgresql://${DB_HOST:localhost}:${DB_PORT:5432}/${DB_NAME:geoadopt}?sslmode=${DB_SSLMODE:prefer}
spring.datasource.username=${DB_USER:postgres}
spring.datasource.password=${DB_PASSWORD:postgres}
```

| Archivo | ¿Se sube a GitHub? | Contenido |
|---|---|---|
| `.env.example` | **Sí** | Nombres de las variables con valores de ejemplo, sin contraseñas reales |
| `.env` | **No** (está en `.gitignore`) | Los valores reales de cada miembro: contraseña de PostgreSQL o Neon, `JWT_SECRET`… |

Para empezar: copiar `.env.example` como `.env` y rellenarlo. Con Neon (PostgreSQL en la nube) hay que poner `DB_SSLMODE=require`.

> Si alguna vez se sube un `.env` con contraseñas por error, hay que **cambiar la contraseña**: borrar el archivo no la quita del historial de Git.
