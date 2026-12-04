# Calendario y Planificación · Sprint 2 (GeoAdopt)

**Periodo del Sprint:** Del lunes 23 de noviembre al viernes 4 de diciembre de 2026 (2 semanas).  
**Objetivo:** Tener operativo el CRUD completo de reportes en base de datos, las reglas de negocio en servidor, las pruebas automatizadas en verde y toda la documentación de alcance y seguimiento lista para la Sprint Review.

## 1. Planificación diaria (23 nov – 4 dic 2026)

| Semana | Lunes | Martes | Miércoles | Jueves | Viernes |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Semana 1**<br>(23 – 27 nov) | **23 nov**<br>• Sprint Planning<br>• Configuración del tablero Trello y ramas (`develop`) | **24 nov**<br>• Estructura en capas y `.env`<br>• Definición de rutas en `docs/api.md` | **25 nov**<br>• Endpoints `GET` y `POST` de reportes<br>• Borrador inicial de `docs/alcance.md` | **26 nov**<br>• Endpoints `PUT` y `DELETE` contra BBDD<br>• Tabla MoSCoW y objetivos medibles | **27 nov**<br>• Validación de campos obligatorios<br>• Revisión de PRs de la Semana 1 |
| **Semana 2**<br>(30 nov – 4 dic) | **30 nov**<br>• Programación de reglas de negocio (`RN-01`, `RN-02`, `RN-03`)<br>• Estandarización de errores `{ "error" }` | **1 dic**<br>• Configuración de entorno y colección de pruebas<br>• Peticiones de casos válidos (`200`/`201`) | **2 dic**<br>• Peticiones de casos de error (`400`/`404`/`409`)<br>• Actualización de `README` y `docs/api.md` | **3 dic**<br>• Ejecución completa (`Run All`) y captura en verde<br>• Prueba en el equipo del compañero | **4 dic**<br>• Cierre de tarjetas en Trello y captura final<br>• **ENTREGA y Sprint Review (Demo 5 min)** |

## 2. Reparto por bloques y responsables

| Bloque de trabajo | Días de ejecución | Responsable | Entregables principales |
| :--- | :--- | :--- | :--- |
| **Configuración y Arquitectura** | 23 nov – 24 nov | JJ | Estructura en capas, `.env.example`, ramas y base del servidor |
| **CRUD de la entidad principal** | 25 nov – 27 nov | JJ | Rutas `GET`, `GET /:id`, `POST`, `PUT` y `DELETE` conectadas a BBDD |
| **Reglas de negocio y errores** | 30 nov – 1 dic | JJ | Validaciones en servicio y respuestas HTTP estandarizadas |
| **Pruebas de API** | 1 dic – 3 dic | JJ | Colección, entorno local y captura de ejecución completa en `docs/pruebas/` |
| **Documentación y Seguimiento** | 23 nov – 4 dic | G | `docs/alcance.md`, `docs/api.md`, `README`, `docs/trello.md` y `docs/calendario.md` |
| **Revisión cruzada y cierre** | 3 dic – 4 dic | JJ y G | Revisión y aprobación de Pull Requests hacia `develop` y ensayo de la demo |