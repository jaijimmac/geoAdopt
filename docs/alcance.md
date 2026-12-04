# Alcance del producto mínimo viable (PMV) · GeoAdopt

Qué vamos a entregar al final del proyecto y qué no. Las historias de usuario (HU) y las reglas de negocio (RN) son las del documento de la primera entrega.

## 1. Objetivos medibles

| # | Objetivo | Cómo se mide | Fecha |
|---|---|---|---|
| O1 | Un ciudadano puede reportar un animal abandonado con foto y ubicación desde el móvil | Prueba con 5 personas que no conocen la app: completan un reporte en **menos de 2 minutos** y sin ayuda | Final del proyecto (Sprint 4) |
| O2 | La API cumple todas las reglas de negocio programadas | **100 %** de los tests de la colección de Postman en verde en el *Run* completo | Al cerrar cada sprint, desde el Sprint 2 |
| O3 | Cada reporte llega a un refugio sin que nadie tenga que asignarlo a mano | En los datos de prueba, el **100 %** de los reportes creados cerca de un refugio verificado con plazas queda `asignado` al más cercano en el momento de crearse (RN-03) | Sprint 2 (API) y Sprint 3 (pantalla) |

## 2. Qué entra y qué no (MoSCoW)

| Debe tener (Must) | Debería tener (Should) | Podría tener (Could) | No tendrá en este proyecto (Won't) |
|---|---|---|---|
| Registro e inicio de sesión (HU-01, HU-02) | Confirmación de cuenta por email (HU-01) | Mapa de reportes cercanos para el refugio, con filtros (HU-07) | App nativa para Android o iOS (será web adaptada al móvil) |
| Reportar un animal con foto y ubicación (HU-05, RN-01, RN-02) | Reasignar al siguiente refugio si no responde en 24 h (RN-04) | Vincular reportes duplicados a menos de 100 m (HU-05) | Pagos o donaciones online a los refugios |
| Asignación automática al refugio más cercano con plazas (RN-03) | Descargar y borrar los datos personales (HU-15) | Notificaciones push al cambiar el estado del reporte | Chat en tiempo real entre adoptante y refugio |
| Consultar el estado del reporte (HU-06) | Aceptar o rechazar rescates (HU-08) | Modo oscuro | Historial veterinario completo del animal |
| Alta y verificación de refugios (HU-03, HU-04, RN-05) | Gestión de la capacidad del refugio (RN-06) | Estadísticas para los refugios | Varios idiomas (solo español) |
| Fichas de animales en adopción y buscador (HU-09, HU-10, HU-11) | | | |
| Solicitudes de adopción y su respuesta (HU-12, HU-13, RN-07) | | | |

## 3. Definition of Done (DoD) del equipo

Una tarea solo está **terminada** cuando cumple todo esto:

- [ ] El código está en `develop` mediante una **Pull Request revisada y aprobada por el otro miembro**, que deja al menos un comentario. Nunca la fusiona quien la abre.
- [ ] Los commits usan prefijo (`feat:`, `fix:`, `test:`, `docs:`, `refactor:`…).
- [ ] El código respeta las capas: controlador, servicio, repositorio (`docs/arquitectura.md`), y las credenciales están solo en el `.env`.
- [ ] Las rutas nuevas devuelven el código correcto (200/201/400/404/409) y los errores con el formato `{ "error": "..." }`.
- [ ] Las peticiones de la tarea están en la colección de Postman (`docs/pruebas/`), con al menos un caso de error por ruta, y **todos sus tests pasan** en el *Run* completo.
- [ ] Las pruebas JUnit pasan (`mvnw test`).
- [ ] `docs/api.md` y los README están actualizados si cambia una ruta, una regla o la forma de arrancar.
- [ ] Funciona en el ordenador del otro compañero siguiendo solo el README.
- [ ] La tarjeta de Trello está en **Hecho**, con responsable y checklist completa.

## 4. Estado al cerrar el Sprint 2

| Elemento | Estado |
|---|---|
| CRUD de reportes (entidad principal) | Hecho: `GET`, `GET /:id`, `POST`, `PUT` y `DELETE` contra PostgreSQL |
| Reglas de negocio en el servidor | Hecho: RN-01, RN-02 y RN-03 |
| Errores 400/404/409/500 con formato `{ error }` | Hecho |
| Capas y `.env` | Hecho |
| Colección de Postman | Hecha (16 peticiones con tests); capturas pendientes de conectar la base de datos de Neon |
| Inicio de sesión, entidades relacionadas y conexión con el frontend | Sprint 3 |
