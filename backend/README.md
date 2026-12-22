# Backend · GeoAdopt

API REST de GeoAdopt hecha con **Spring Boot 4 (Java 21)** y **PostgreSQL**.
Las rutas están diseñadas en [`docs/api.md`](../docs/api.md).

## Qué contiene

```
backend/
├── pom.xml                      ← dependencias (Maven)
├── mvnw / mvnw.cmd / .mvn/       ← Maven incluido, no hace falta instalarlo
└── src/
    ├── main/
    │   ├── java/org/example/geoadopt/
    │   │   ├── GeoAdoptApplication.java   ← punto de entrada
    │   │   ├── user/              ← usuarios y autenticación (HU-01, 02, 15)
    │   │   ├── shelter/           ← refugios (HU-03, 04)
    │   │   ├── report/            ← reportes y fotos (HU-05 a 08) · CRUD hecho en el Sprint 2
    │   │   │   ├── controller/ReporteController.java   rutas /api/reportes
    │   │   │   ├── service/ReporteService.java         lógica
    │   │   │   ├── repository/ReporteRepository.java   acceso a PostgreSQL
    │   │   │   ├── entity/Reporte.java, Foto.java      tablas reporte y foto
    │   │   │   ├── dto/                                JSON de entrada y salida
    │   │   │   └── mapper/ReporteMapper.java           entidad <-> JSON
    │   │   ├── animal/            ← animales en adopción (HU-09 a 11)
    │   │   ├── adoptionrequest/   ← solicitudes de adopción (HU-12, 13)
    │   │   └── common/
    │   │       ├── config/SecurityConfig.java  ← rutas públicas, CORS, bcrypt
    │   │       ├── error/ManejadorErrores.java ← todos los errores como { "error": "..." }
    │   │       └── estado/EstadoController.java ← GET /api/estado
    │   └── resources/
    │       └── application.properties   ← lee las variables del .env
    └── test/java/org/example/geoadopt/  ← pruebas
```

La explicación de cada capa está en [`docs/arquitectura.md`](../docs/arquitectura.md).

Cada módulo se divide en `controller/`, `service/`, `repository/`, `entity/`, `dto/` y `mapper/` a medida que se programe su CRUD (lo explica el `package-info.java` de cada paquete).

## Cómo arrancarlo

Requisitos: **JDK 21 o superior** (`java -version`) y **PostgreSQL** con la base de datos creada (ver `database/README.md`).

1. En la raíz del repositorio, copia `.env.example` como `.env` y pon tu usuario y contraseña de PostgreSQL.
2. Arranca:

```bash
cd backend
./mvnw spring-boot:run        # Linux / Mac / Git Bash
mvnw.cmd spring-boot:run      # Windows (CMD o PowerShell)
```

3. Comprueba que funciona:

```bash
curl http://localhost:8080/api/estado
```

```json
{ "ok": true, "servicio": "geoadopt-api", "baseDatos": "conectada", "fecha": "2026-12-03T14:00:00+01:00" }
```

Prueba rápida del CRUD de reportes:

```bash
# 1. Iniciar sesión y copiar el token de la respuesta
curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d '{"email":"carlos@gmail.com","password":"Geoadopt123"}'
# 2. Usarlo en las rutas protegidas
curl http://localhost:8080/api/reportes -H "Authorization: Bearer <token>"
```

Si PostgreSQL no está encendido, el servidor arranca igualmente y `/api/estado` devuelve `"baseDatos": "sin conexión"`.

En IntelliJ: abre la carpeta `backend/` (o el `pom.xml`) y ejecuta `GeoAdoptApplication`.

## Pruebas

```bash
./mvnw test
```

- `GeoAdoptApplicationTests` comprueba que la aplicación arranca.
- `SeguridadTest` comprueba el registro, el login y los 401 y 403.
- `ReporteServiceTest` y `RefugioServiceTest` comprueban las reglas de negocio y los permisos.
- `ApiIntegracionTest` recorre la API con los scripts de `database/` en una base de datos en memoria (H2). Las pruebas no usan la base de datos del `.env`.
- `EstadoControllerTest` comprueba que `GET /api/estado` responde 200 con `"ok": true`.

## Variables de entorno

| Variable | Por defecto | Para qué |
|---|---|---|
| `DB_HOST` | `localhost` | Servidor de PostgreSQL |
| `DB_PORT` | `5432` | Puerto de PostgreSQL |
| `DB_NAME` | `geoadopt` | Nombre de la base de datos |
| `DB_USER` | `postgres` | Usuario |
| `DB_PASSWORD` | `postgres` | Contraseña |
| `DB_SSLMODE` | `prefer` | `require` para Neon (PostgreSQL en la nube) |
| `BACKEND_PORT` | `8080` | Puerto de la API |
| `FRONTEND_URL` | `http://localhost:5173` | Origen permitido por CORS |
| `JWT_SECRET` | — | Clave para firmar los tokens (HU-02). Obligatoria, mínimo 32 caracteres: sin ella la API no arranca |
