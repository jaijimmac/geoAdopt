/**
 * Refugios y su verificación (HU-03, HU-04). Tabla refugio.
 *
 * Organización interna de cada módulo (se crea al programar el CRUD):
 * controller/  -> rutas REST (@RestController)
 * service/     -> lógica y reglas de negocio (RN)
 * repository/  -> acceso a PostgreSQL (Spring Data JPA)
 * entity/      -> clases @Entity que mapean las tablas
 * dto/         -> objetos de entrada y salida en JSON
 * mapper/      -> conversión entity <-> dto
 */
package org.example.geoadopt.shelter;
