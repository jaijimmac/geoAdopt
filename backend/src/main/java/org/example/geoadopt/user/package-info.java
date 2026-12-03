/**
 * Usuarios y autenticación (HU-01, HU-02, HU-15). Tabla usuario.
 *
 * Organización interna de cada módulo (se crea al programar el CRUD):
 * controller/  -> rutas REST (@RestController)
 * service/     -> lógica y reglas de negocio (RN)
 * repository/  -> acceso a PostgreSQL (Spring Data JPA)
 * entity/      -> clases @Entity que mapean las tablas
 * dto/         -> objetos de entrada y salida en JSON
 * mapper/      -> conversión entity <-> dto
 */
package org.example.geoadopt.user;
