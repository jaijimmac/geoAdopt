-- =====================================================================
-- GeoAdopt · Datos de prueba (PostgreSQL)
--
-- Ejecutar DESPUÉS de schema.sql, conectado a la base de datos geoadopt:
--   psql -U postgres -d geoadopt -f database/datos_prueba.sql
--
-- Se insertan en el orden de las claves ajenas:
--   usuario -> refugio -> reporte -> animal -> foto -> solicitud_adopcion
-- Las tablas usan IDENTITY, así que los id se generan en el orden de
-- inserción (1, 2, 3...). Los comentarios indican el id resultante.
--
-- Contraseña de todos los usuarios de prueba: Geoadopt123 (hash bcrypt).
-- Los datos respetan las reglas de negocio: todo reporte y todo animal
-- tiene al menos una foto (RN-02), solo los refugios verificados tienen
-- animales publicados (RN-05) y ningún animal tiene más de 2 solicitudes
-- pendientes (RN-07).
-- =====================================================================

BEGIN;

-- ---------------------------------------------------------------------
-- USUARIO (11 filas)
-- ---------------------------------------------------------------------
INSERT INTO usuario (nombre, email, password_hash, telefono, rol, cuenta_confirmada) VALUES
('Carlos García',     'carlos@gmail.com',    '$2a$10$odyu0X.S02MlBifxYf8PP.6g.UcDICsHNW5eXWe/4YqHRaAC6t6eq', '600123456', 'USUARIO', TRUE),   -- 1
('Laura Martínez',    'laura@gmail.com',     '$2a$10$odyu0X.S02MlBifxYf8PP.6g.UcDICsHNW5eXWe/4YqHRaAC6t6eq', '611234567', 'USUARIO', TRUE),   -- 2
('Refugio Patitas',   'patitas@gmail.com',   '$2a$10$odyu0X.S02MlBifxYf8PP.6g.UcDICsHNW5eXWe/4YqHRaAC6t6eq', '622345678', 'REFUGIO', TRUE),   -- 3
('Refugio Huellas',   'huellas@gmail.com',   '$2a$10$odyu0X.S02MlBifxYf8PP.6g.UcDICsHNW5eXWe/4YqHRaAC6t6eq', '633456789', 'REFUGIO', TRUE),   -- 4
('Administrador',     'admin@geoadopt.es',   '$2a$10$odyu0X.S02MlBifxYf8PP.6g.UcDICsHNW5eXWe/4YqHRaAC6t6eq', '644567890', 'ADMIN',   TRUE),   -- 5
('Refugio Amigos',    'amigos@gmail.com',    '$2a$10$odyu0X.S02MlBifxYf8PP.6g.UcDICsHNW5eXWe/4YqHRaAC6t6eq', '655111222', 'REFUGIO', TRUE),   -- 6
('Refugio Esperanza', 'esperanza@gmail.com', '$2a$10$odyu0X.S02MlBifxYf8PP.6g.UcDICsHNW5eXWe/4YqHRaAC6t6eq', '655222333', 'REFUGIO', TRUE),   -- 7
('Refugio Animalia',  'animalia@gmail.com',  '$2a$10$odyu0X.S02MlBifxYf8PP.6g.UcDICsHNW5eXWe/4YqHRaAC6t6eq', '655333444', 'REFUGIO', TRUE),   -- 8
('Pedro Gómez',       'pedro@gmail.com',     '$2a$10$odyu0X.S02MlBifxYf8PP.6g.UcDICsHNW5eXWe/4YqHRaAC6t6eq', '666111222', 'USUARIO', TRUE),   -- 9
('Ana López',         'ana@gmail.com',       '$2a$10$odyu0X.S02MlBifxYf8PP.6g.UcDICsHNW5eXWe/4YqHRaAC6t6eq', '666222333', 'USUARIO', TRUE),   -- 10
('Marta Ruiz',        'marta@gmail.com',     '$2a$10$odyu0X.S02MlBifxYf8PP.6g.UcDICsHNW5eXWe/4YqHRaAC6t6eq', '666333444', 'USUARIO', FALSE);  -- 11 (sin confirmar email)

-- ---------------------------------------------------------------------
-- REFUGIO (5 filas) · el 5 queda pendiente de verificar (HU-04)
-- ---------------------------------------------------------------------
INSERT INTO refugio (id_usuario, nombre, cif, direccion, latitud, longitud, capacidad_max, verificado) VALUES
(3, 'Refugio Patitas',   'B12345678', 'Calle Mayor 12, Sevilla',         37.389092, -5.984459, 50, TRUE),   -- 1
(4, 'Refugio Huellas',   'B23456789', 'Avenida Andalucía 25, Córdoba',   37.888175, -4.779383, 40, TRUE),   -- 2
(6, 'Refugio Amigos',    'B34567890', 'Calle Sol 8, Málaga',             36.721261, -4.421266, 35, TRUE),   -- 3
(7, 'Refugio Esperanza', 'B45678901', 'Calle Luna 15, Granada',          37.177336, -3.598557, 60, TRUE),   -- 4
(8, 'Refugio Animalia',  'B56789012', 'Avenida del Parque 30, Cádiz',    36.527061, -6.288596, 45, FALSE);  -- 5

-- ---------------------------------------------------------------------
-- REPORTE (6 filas, uno por cada estado)
-- ---------------------------------------------------------------------
INSERT INTO reporte (id_usuario, id_refugio, especie, descripcion, latitud, longitud, estado) VALUES
(1, NULL, 'Perro',  'Perro abandonado cerca de un parque.',      37.384510, -5.991210, 'ENVIADO'),     -- 1
(2, 1,    'Gato',   'Gato encontrado con una pata herida.',      37.392000, -5.975000, 'RESCATADO'),   -- 2
(1, 2,    'Perro',  'Cachorro encontrado sin collar.',           37.880100, -4.790200, 'RESCATADO'),   -- 3
(2, 4,    'Gato',   'Gato abandonado junto a una carretera.',    37.170500, -3.605000, 'EN_RESCATE'),  -- 4
(1, 3,    'Conejo', 'Conejo encontrado en una zona rural.',      36.730000, -4.430000, 'CERRADO'),     -- 5
(9, 2,    'Perro',  'Perro atado a una farola desde ayer.',      37.885000, -4.770000, 'ASIGNADO');    -- 6

-- ---------------------------------------------------------------------
-- ANIMAL (6 filas) · solo en refugios verificados (RN-05)
-- ---------------------------------------------------------------------
INSERT INTO animal (id_refugio, id_reporte, nombre, especie, sexo, edad_aprox, tamano, estado_salud, vacunado, estado) VALUES
(1, 2,    'Luna',  'Gato',   'HEMBRA', '2 años',  'PEQUENO', 'Buena salud',                       TRUE,  'DISPONIBLE'),  -- 1
(2, 3,    'Rocky', 'Perro',  'MACHO',  '1 año',   'MEDIANO', 'Recuperado de una lesión',          TRUE,  'DISPONIBLE'),  -- 2
(3, 5,    'Nube',  'Conejo', 'HEMBRA', '6 meses', 'PEQUENO', 'Buena salud',                       FALSE, 'DISPONIBLE'),  -- 3
(1, NULL, 'Max',   'Perro',  'MACHO',  '4 años',  'GRANDE',  'Excelente estado de salud',         TRUE,  'EN_TRAMITE'),  -- 4
(4, NULL, 'Milo',  'Gato',   'MACHO',  '1 año',   'PEQUENO', 'Pendiente de revisión veterinaria', FALSE, 'DISPONIBLE'),  -- 5
(4, NULL, 'Toby',  'Perro',  'MACHO',  '3 años',  'MEDIANO', 'Buena salud',                       TRUE,  'ADOPTADO');    -- 6

-- ---------------------------------------------------------------------
-- FOTO (12 filas) · cada reporte y cada animal tiene al menos una (RN-02)
-- ---------------------------------------------------------------------
INSERT INTO foto (id_reporte, id_animal, url) VALUES
(1,    NULL, 'https://geoadopt.es/fotos/reporte1.jpg'),
(2,    1,    'https://geoadopt.es/fotos/luna.jpg'),          -- foto del reporte que pasa a la ficha del animal
(3,    2,    'https://geoadopt.es/fotos/rocky.jpg'),
(4,    NULL, 'https://geoadopt.es/fotos/reporte4.jpg'),
(5,    3,    'https://geoadopt.es/fotos/nube.jpg'),
(6,    NULL, 'https://geoadopt.es/fotos/reporte6.jpg'),
(NULL, 1,    'https://geoadopt.es/fotos/luna2.jpg'),
(NULL, 2,    'https://geoadopt.es/fotos/rocky2.jpg'),
(NULL, 3,    'https://geoadopt.es/fotos/nube2.jpg'),
(NULL, 4,    'https://geoadopt.es/fotos/max.jpg'),
(NULL, 5,    'https://geoadopt.es/fotos/milo.jpg'),
(NULL, 6,    'https://geoadopt.es/fotos/toby.jpg');

-- ---------------------------------------------------------------------
-- SOLICITUD_ADOPCION (7 filas)
-- ---------------------------------------------------------------------
INSERT INTO solicitud_adopcion (id_usuario, id_animal, vivienda, experiencia, familia, estado) VALUES
(1,  1, 'Piso con terraza', 'He tenido gatos anteriormente.',                              'Pareja sin hijos',      'PENDIENTE'),
(2,  2, 'Casa con jardín',  'Tengo experiencia con perros.',                               'Familia con dos niños', 'PENDIENTE'),
(9,  2, 'Piso',             'Nunca he tenido mascotas, pero estoy dispuesto a aprender.', 'Vivo solo',             'PENDIENTE'),
(9,  3, 'Piso',             'Nunca he tenido mascotas, pero estoy dispuesto a aprender.', 'Vivo solo',             'PENDIENTE'),
(10, 4, 'Casa con patio',   'He adoptado perros anteriormente.',                           'Familia con un niño',   'ACEPTADA'),
(11, 5, 'Piso amplio',      'Tengo experiencia cuidando gatos.',                           'Pareja',                'RECHAZADA'),
(2,  6, 'Casa con jardín',  'Tengo experiencia con perros.',                               'Familia con dos niños', 'ACEPTADA');

COMMIT;
