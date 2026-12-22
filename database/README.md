# Base de datos · GeoAdopt

Base de datos **PostgreSQL** (versión 15 o superior).

| Archivo | Contenido |
|---|---|
| `schema.sql` | Crea las 6 tablas (`usuario`, `refugio`, `reporte`, `animal`, `foto`, `solicitud_adopcion`) con sus claves, restricciones e índices |
| `datos_prueba.sql` | Datos de ejemplo: al menos 5 filas por tabla, en el orden de las claves ajenas |
| `diagrama.png` | Diagrama generado con la herramienta ERD de pgAdmin a partir de la base de datos real |

## Crear la base de datos

Desde la raíz del repositorio:

```bash
psql -U postgres -c "DROP DATABASE IF EXISTS geoadopt;"
psql -U postgres -c "CREATE DATABASE geoadopt ENCODING 'UTF8' TEMPLATE template0;"
psql -U postgres -d geoadopt -f database/schema.sql
psql -U postgres -d geoadopt -f database/datos_prueba.sql
```

Con pgAdmin: crea la base de datos `geoadopt`, abre **Query Tool**, carga `schema.sql`, ejecútalo (F5) y repite con `datos_prueba.sql`.

`schema.sql` borra y vuelve a crear las tablas, así que se puede ejecutar varias veces.

Sin `psql`, el backend puede hacer lo mismo en la base de datos del `.env` (**borra todo lo que haya en ella**):

```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=seed
```

Usuarios de prueba: todos tienen la contraseña `Geoadopt123` (guardada con bcrypt). Por ejemplo `admin@geoadopt.es` (ADMIN), `patitas@gmail.com` (REFUGIO) o `carlos@gmail.com` (USUARIO).

## Generar el diagrama

1. En pgAdmin, clic derecho sobre la base de datos `geoadopt` → **ERD For Database**.
2. Coloca las tablas para que se lean bien y comprueba que coincide con el Modelo E/R del apartado 5.2.
3. Botón **Download image** → guárdalo como `database/diagrama.png`.

(Alternativa: DBeaver → clic derecho en el esquema `public` → **View Diagram** → exportar como PNG.)

## Decisiones de diseño

- **CHECK de `foto`.** Una foto debe pertenecer a un reporte, a un animal o a ambos (`chk_foto_pertenece`). En MySQL este CHECK daba error porque `id_reporte` e `id_animal` tienen `ON DELETE CASCADE`; PostgreSQL sí lo permite, así que la regla se mantiene en la base de datos.
- **Valores fijos con `VARCHAR` + `CHECK`** en lugar de tipos `ENUM`: es más fácil añadir un valor y encaja con `@Enumerated(EnumType.STRING)` de JPA.
- **Ubicación como `latitud` / `longitud`** (`NUMERIC(9,6)`), igual que en la API. La distancia al refugio más cercano (RN-03) se calcula con la fórmula de Haversine en la consulta.
- **Baja de usuario (HU-15).** Al borrar un usuario, sus reportes no se borran: `reporte.id_usuario` pasa a `NULL` (anonimizado). Sus solicitudes de adopción sí se borran.
- **Refugio.** No se puede borrar un usuario que gestiona un refugio ni un refugio con animales (`ON DELETE RESTRICT`).
