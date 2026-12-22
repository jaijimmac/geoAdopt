# GeoAdopt

Aplicación web para la búsqueda, rescate y adopción de animales abandonados, pensada sobre todo para refugios. Los ciudadanos reportan animales con foto y ubicación, el refugio más cercano con plazas se hace cargo del rescate y los animales rescatados se publican para su adopción.

Proyecto de 2º DAM · Equipo: Jesús (Product Owner), Diego y Jaime (Scrum Masters y desarrollo).

## Tecnologías

| Capa | Tecnología |
|---|---|
| Frontend | React 19 + Vite + Tailwind CSS 4 |
| Backend | Spring Boot 4 (Java 21) |
| Base de datos | PostgreSQL 15+ |
| Autenticación | JWT + bcrypt (Spring Security) |

## Estructura

```
geoAdopt/
├── backend/      API REST con Spring Boot          → backend/README.md
├── frontend/     Interfaz con React y Tailwind     → frontend/README.md
├── database/     schema.sql, datos de prueba y diagrama → database/README.md
├── docs/         api.md, framework.md, cambios, normas de Git → docs/README.md
├── .env.example  Variables de entorno de ejemplo
└── README.md
```

## Puesta en marcha rápida

Requisitos: JDK 21+, Node.js 20.19+ y PostgreSQL 15+.

```bash
# 1. Variables de entorno: copia el ejemplo y rellena DB_PASSWORD y JWT_SECRET (mínimo 32 caracteres)
cp .env.example .env

# 2. Base de datos
psql -U postgres -c "CREATE DATABASE geoadopt ENCODING 'UTF8' TEMPLATE template0;"
psql -U postgres -d geoadopt -f database/schema.sql
psql -U postgres -d geoadopt -f database/datos_prueba.sql

# 3. Backend (http://localhost:8080)
cd backend
./mvnw spring-boot:run            # Windows: mvnw.cmd spring-boot:run

# 4. Frontend (http://localhost:5173), en otra terminal
cd frontend
npm install
npm run dev
```

Comprobación: <http://localhost:8080/api/estado> devuelve `{"ok":true, ...}` y el frontend muestra "API y BD activas" arriba a la derecha.

## Usuarios de prueba

Todos tienen la contraseña `Geoadopt123`:

| Email | Rol | Qué ve en el listado |
|---|---|---|
| `carlos@gmail.com` | Usuario | Sus reportes |
| `patitas@gmail.com` | Refugio | Los reportes asignados a Refugio Patitas |
| `admin@geoadopt.es` | Administrador | Todos los reportes |

Para vaciar la base de datos del `.env` y volver a cargar los datos de prueba, sin necesidad de `psql`:

```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=seed
```

**Borra todo lo que haya en esa base de datos.** En PowerShell: `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=seed"`.

## Forma de trabajo

Ramas `main` / `develop` / `feature/*`, commits con prefijo (`feat:`, `fix:`, `docs:`…) y Pull Requests revisadas y fusionadas por el compañero. Detalles en [`docs/git-y-trello.md`](docs/git-y-trello.md).
