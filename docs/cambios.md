# Tabla de cambios · Sprint 2

Esta tabla va **al principio de `GeoAdopt_corregido.pdf`**. Recoge qué se ha corregido respecto a la primera entrega y al Sprint 1, y dónde se puede comprobar.

| # | Qué estaba mal | Qué se ha cambiado | Dónde se ve |
|---|---|---|---|
| 1 | La carpeta `frontend/` no existía en ninguna rama | Proyecto React + Vite con Tailwind configurado en `src/index.css` y catálogo de componentes reutilizables (Button con 3 estados, Input y Select con error, AnimalCard) | `frontend/` |
| 2 | El backend no arrancaba: clase principal sin paquete, sin dependencia web, plugin de Asciidoctor mal configurado y sin datos de conexión | Clase `GeoAdoptApplication` en `org.example.geoadopt`, dependencia `spring-boot-starter-webmvc`, `pom.xml` limpio, `application.properties` que lee el `.env` | `backend/` |
| 3 | No existía `GET /api/estado` | Implementado: devuelve `ok`, estado de la base de datos y fecha. Tiene prueba automática | `backend/.../common/estado/` |
| 4 | Tecnologías contradictorias: Node.js en `api.md`, Spring Boot en la tabla 5.1, MySQL en el repositorio, PostgreSQL en el diagrama | Stack único: **React + Tailwind · Spring Boot (Java 21) · PostgreSQL** en código y documentación | `README.md`, `docs/api.md`, `docs/framework.md`, apartado 5.1 |
| 5 | El CHECK de `foto` fallaba (MySQL no admite CHECK sobre columnas con FK `ON DELETE CASCADE`) | Base de datos migrada a PostgreSQL, que sí lo admite; el CHECK se mantiene y se ha probado | `database/schema.sql` |
| 6 | Faltaban datos de prueba coherentes | `datos_prueba.sql` con 5–12 filas por tabla, en orden de FK y respetando las reglas de negocio (RN-02, RN-05, RN-07) | `database/datos_prueba.sql` |
| 7 | El diagrama no salía del gestor de la base de datos | Diagrama generado con el ERD de pgAdmin desde la base de datos real y comparado con el Modelo E/R del apartado 5.2 | `database/diagrama.png`, apartado 5.2 |
| 8 | Base de datos y API no coincidían | Estados (`ENVIADO`, `EN_RESCATE`, `EN_TRAMITE`, `ACEPTADA`…) y ubicación (`latitud`/`longitud`) iguales en la BD y en `api.md` | `database/schema.sql`, `docs/api.md` |
| 9 | Al dar de baja a un usuario se borraban sus reportes (contradecía HU-15: "anonimiza los reportes") | `reporte.id_usuario` pasa a `NULL` (`ON DELETE SET NULL`) | `database/schema.sql` |
| 10 | Estructura de carpetas desordenada (`api/`, paquetes `other`, `solicitude`, archivos `prueba.txt`, `schema.sql.sql`) | Estructura `backend/ frontend/ database/ docs/`, paquetes en inglés coherentes (`adoptionrequest`, `common`), README en cada carpeta | Raíz del repositorio |
| 11 | `framework.md` no coincidía con lo instalado | Documentada la instalación real de Tailwind 4, los colores de Figma y los colores añadidos para estados | `docs/framework.md` |
| 12 | PR fusionadas por quien las abría y commits sin prefijo | Reglas de protección en `main` y `develop`, revisión obligatoria del compañero y commits con prefijo | `docs/git-y-trello.md` |
| 13 | *(Completar con el feedback de la primera entrega)* | *(Qué se cambió en el documento o en los esquemas)* | *(Apartado)* |

> **Fila 13:** revisad el feedback de la primera entrega punto por punto y añadid una fila por cada corrección. En el Sprint 1 se perdió casi toda la puntuación de este apartado por poner "No se ha modificado la base de datos ni los esquemas"; ahora sí hay cambios reales (filas 5 a 9) y cada uno debe aparecer aquí.

---

## Texto nuevo para el apartado 5.1 (Tecnologías) del documento principal

Sustituye la tabla actual por esta:

| Capa | Tecnología | Versión | Motivo |
|---|---|---|---|
| Frontend | React + Vite | React 19, Vite 8 | Componentes reutilizables y arranque rápido en desarrollo |
| Estilos | Tailwind CSS | 4 | Configurado con los colores y tipografías de Figma (ver `docs/framework.md`) |
| Backend | Spring Boot (Java) | Spring Boot 4, Java 21 | Lenguaje que domina el equipo; seguridad, validación y acceso a datos integrados (ver `docs/api.md`) |
| Base de datos | PostgreSQL | 15 o superior | Relacional, admite el CHECK de `foto` con claves en cascada y cálculos de distancia en SQL |
| Autenticación | JWT + bcrypt (Spring Security) | — | Sesiones sin estado y contraseñas cifradas |
| Control de versiones | Git + GitHub | — | Ramas `main` / `develop` / `feature/*` con Pull Requests revisadas |
| Gestión | Trello | — | Tablero Scrum por sprints |

Y actualiza el diagrama de arquitectura para que muestre: **Navegador (React) → API REST Spring Boot → PostgreSQL** (quitar Node.js/Express, MySQL y PostGIS).
