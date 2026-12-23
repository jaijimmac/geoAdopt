# Plan de despliegue · GeoAdopt

La aplicación todavía no está publicada. Este documento explica cómo se hará.

## 1. Dónde
| Parte | Servicio |
|---|---|
| API (Spring Boot) | Render, Web Service con Docker |
| Frontend (React + Vite) | Render, Static Site |
| Base de datos (PostgreSQL) | Neon, plan gratuito, región de la UE |

## 2. Requisitos
- JDK 21, Node.js 20.19 o superior y cliente de PostgreSQL (`psql`, `pg_dump`).
- Cuenta de Render conectada a GitHub y proyecto en Neon.
- Un `Dockerfile` en `backend/` (**pendiente de añadir**):

```dockerfile
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY . .
RUN chmod +x mvnw && ./mvnw -q -DskipTests package

FROM eclipse-temurin:21-jre
COPY --from=build /app/target/*.jar /app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

## 3. Variables de entorno
Se ponen en **Environment** de Render, nunca en el repositorio.

| Servicio | Variables |
|---|---|
| API | `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`, `DB_SSLMODE` (`require`), `JWT_SECRET`, `FRONTEND_URL`, `BACKEND_PORT` (`10000`) |
| Frontend | `VITE_API_URL` |

## 4. Pasos
1. Crear la base de datos en Neon y copiar los datos de conexión.
2. Cargar las tablas y los datos iniciales (apartado 5).
3. En Render, **New → Web Service** desde el repositorio: rama `main`, Root Directory `backend`, entorno Docker.
4. Añadir las variables de la API y configurar `/api/estado` como Health Check.
5. **New → Static Site**: Root Directory `frontend`, Build `npm install && npm run build`, Publish `dist`.
6. Poner en `VITE_API_URL` la dirección de la API y en `FRONTEND_URL` la del frontend (sin `/` final), y volver a desplegar los dos.

## 5. Base de datos
- **Creación y datos iniciales:** desde un PC, con el `.env` apuntando a Neon, en `backend/`:
  `./mvnw spring-boot:run -Dspring-boot.run.profiles=seed`.
  **Borra las tablas**, así que solo se usa la primera vez.
- Los usuarios de prueba tienen una contraseña pública: antes de abrir la app a usuarios reales hay que cambiarla o eliminarlos.
- **Copia de seguridad:** semanal y antes de cada despliegue, con
  `pg_dump "<cadena de conexión>" -Fc -f geoadopt.dump`. Se guarda fuera del repositorio.

## 6. Comprobación
1. `GET /api/estado` devuelve `"baseDatos": "conectada"`.
2. Iniciar sesión desde el frontend y ver el listado.
3. Ejecutar la colección de Postman con un entorno `produccion` (`baseUrl` = dirección de la API), solo mientras la base de datos tenga datos de prueba.

## 7. Vuelta atrás
1. En Render, **Rollback** al despliegue anterior (o desplegar la etiqueta anterior de `main`).
2. Si se han dañado los datos: `pg_restore --clean --if-exists -d "<cadena de conexión>" geoadopt.dump`.
3. Repetir las comprobaciones del apartado 6.
