BEGIN;

INSERT INTO usuario (nombre, email, password_hash, telefono, rol, cuenta_confirmada) VALUES
('Carlos García',     'carlos@gmail.com',    '$2a$10$odyu0X.S02MlBifxYf8PP.6g.UcDICsHNW5eXWe/4YqHRaAC6t6eq', '600123456', 'USUARIO', TRUE),
('Laura Martínez',    'laura@gmail.com',     '$2a$10$odyu0X.S02MlBifxYf8PP.6g.UcDICsHNW5eXWe/4YqHRaAC6t6eq', '611234567', 'USUARIO', TRUE),
('Refugio Patitas',   'patitas@gmail.com',   '$2a$10$odyu0X.S02MlBifxYf8PP.6g.UcDICsHNW5eXWe/4YqHRaAC6t6eq', '622345678', 'REFUGIO', TRUE),
('Refugio Huellas',   'huellas@gmail.com',   '$2a$10$odyu0X.S02MlBifxYf8PP.6g.UcDICsHNW5eXWe/4YqHRaAC6t6eq', '633456789', 'REFUGIO', TRUE),
('Administrador',     'admin@geoadopt.es',   '$2a$10$odyu0X.S02MlBifxYf8PP.6g.UcDICsHNW5eXWe/4YqHRaAC6t6eq', '644567890', 'ADMIN',   TRUE),
('Refugio Amigos',    'amigos@gmail.com',    '$2a$10$odyu0X.S02MlBifxYf8PP.6g.UcDICsHNW5eXWe/4YqHRaAC6t6eq', '655111222', 'REFUGIO', TRUE),
('Refugio Esperanza', 'esperanza@gmail.com', '$2a$10$odyu0X.S02MlBifxYf8PP.6g.UcDICsHNW5eXWe/4YqHRaAC6t6eq', '655222333', 'REFUGIO', TRUE),
('Refugio Animalia',  'animalia@gmail.com',  '$2a$10$odyu0X.S02MlBifxYf8PP.6g.UcDICsHNW5eXWe/4YqHRaAC6t6eq', '655333444', 'REFUGIO', TRUE),
('Pedro Gómez',       'pedro@gmail.com',     '$2a$10$odyu0X.S02MlBifxYf8PP.6g.UcDICsHNW5eXWe/4YqHRaAC6t6eq', '666111222', 'USUARIO', TRUE),
('Ana López',         'ana@gmail.com',       '$2a$10$odyu0X.S02MlBifxYf8PP.6g.UcDICsHNW5eXWe/4YqHRaAC6t6eq', '666222333', 'USUARIO', TRUE),
('Marta Ruiz',        'marta@gmail.com',     '$2a$10$odyu0X.S02MlBifxYf8PP.6g.UcDICsHNW5eXWe/4YqHRaAC6t6eq', '666333444', 'USUARIO', FALSE);

INSERT INTO refugio (id_usuario, nombre, cif, direccion, latitud, longitud, capacidad_max, verificado) VALUES
(3, 'Refugio Patitas',   'B12345678', 'Calle Mayor 12, Sevilla',         37.389092, -5.984459, 50, TRUE),
(4, 'Refugio Huellas',   'B23456789', 'Avenida Andalucía 25, Córdoba',   37.888175, -4.779383, 40, TRUE),
(6, 'Refugio Amigos',    'B34567890', 'Calle Sol 8, Málaga',             36.721261, -4.421266, 35, TRUE),
(7, 'Refugio Esperanza', 'B45678901', 'Calle Luna 15, Granada',          37.177336, -3.598557, 60, TRUE),
(8, 'Refugio Animalia',  'B56789012', 'Avenida del Parque 30, Cádiz',    36.527061, -6.288596, 45, FALSE);

INSERT INTO reporte (id_usuario, id_refugio, especie, descripcion, latitud, longitud, estado) VALUES
(1, NULL, 'Perro',  'Perro abandonado cerca de un parque.',      37.384510, -5.991210, 'ENVIADO'),
(2, 1,    'Gato',   'Gato encontrado con una pata herida.',      37.392000, -5.975000, 'RESCATADO'),
(1, 2,    'Perro',  'Cachorro encontrado sin collar.',           37.880100, -4.790200, 'RESCATADO'),
(2, 4,    'Gato',   'Gato abandonado junto a una carretera.',    37.170500, -3.605000, 'EN_RESCATE'),
(1, 3,    'Conejo', 'Conejo encontrado en una zona rural.',      36.730000, -4.430000, 'CERRADO'),
(9, 2,    'Perro',  'Perro atado a una farola desde ayer.',      37.885000, -4.770000, 'ASIGNADO'),
(10, NULL, 'Gato',  'Gata con crías en un solar.',               37.380000, -5.990000, 'ENVIADO'),
(10, 1,    'Perro', 'Perro desorientado en la rotonda.',         37.395000, -5.980000, 'ASIGNADO'),
(10, 1,    'Perro', 'Perra con collar sin chapa.',               37.400000, -5.970000, 'EN_RESCATE');

INSERT INTO animal (id_refugio, id_reporte, nombre, especie, sexo, edad_aprox, tamano, estado_salud, vacunado, estado) VALUES
(1, 2,    'Luna',  'Gato',   'HEMBRA', '2 años',  'PEQUENO', 'Buena salud',                       TRUE,  'DISPONIBLE'),
(2, 3,    'Rocky', 'Perro',  'MACHO',  '1 año',   'MEDIANO', 'Recuperado de una lesión',          TRUE,  'DISPONIBLE'),
(3, 5,    'Nube',  'Conejo', 'HEMBRA', '6 meses', 'PEQUENO', 'Buena salud',                       FALSE, 'DISPONIBLE'),
(1, NULL, 'Max',   'Perro',  'MACHO',  '4 años',  'GRANDE',  'Excelente estado de salud',         TRUE,  'EN_TRAMITE'),
(4, NULL, 'Milo',  'Gato',   'MACHO',  '1 año',   'PEQUENO', 'Pendiente de revisión veterinaria', FALSE, 'DISPONIBLE'),
(4, NULL, 'Toby',  'Perro',  'MACHO',  '3 años',  'MEDIANO', 'Buena salud',                       TRUE,  'ADOPTADO');

INSERT INTO foto (id_reporte, id_animal, url) VALUES
(1,    NULL, 'https://geoadopt.es/fotos/reporte1.jpg'),
(2,    1,    'https://geoadopt.es/fotos/luna.jpg'),
(3,    2,    'https://geoadopt.es/fotos/rocky.jpg'),
(4,    NULL, 'https://geoadopt.es/fotos/reporte4.jpg'),
(5,    3,    'https://geoadopt.es/fotos/nube.jpg'),
(6,    NULL, 'https://geoadopt.es/fotos/reporte6.jpg'),
(7,    NULL, 'https://geoadopt.es/fotos/reporte7.jpg'),
(8,    NULL, 'https://geoadopt.es/fotos/reporte8.jpg'),
(9,    NULL, 'https://geoadopt.es/fotos/reporte9.jpg'),
(NULL, 1,    'https://geoadopt.es/fotos/luna2.jpg'),
(NULL, 2,    'https://geoadopt.es/fotos/rocky2.jpg'),
(NULL, 3,    'https://geoadopt.es/fotos/nube2.jpg'),
(NULL, 4,    'https://geoadopt.es/fotos/max.jpg'),
(NULL, 5,    'https://geoadopt.es/fotos/milo.jpg'),
(NULL, 6,    'https://geoadopt.es/fotos/toby.jpg');

INSERT INTO solicitud_adopcion (id_usuario, id_animal, vivienda, experiencia, familia, estado) VALUES
(1,  1, 'Piso con terraza', 'He tenido gatos anteriormente.',                              'Pareja sin hijos',      'PENDIENTE'),
(2,  2, 'Casa con jardín',  'Tengo experiencia con perros.',                               'Familia con dos niños', 'PENDIENTE'),
(9,  2, 'Piso',             'Nunca he tenido mascotas, pero estoy dispuesto a aprender.', 'Vivo solo',             'PENDIENTE'),
(9,  3, 'Piso',             'Nunca he tenido mascotas, pero estoy dispuesto a aprender.', 'Vivo solo',             'PENDIENTE'),
(10, 4, 'Casa con patio',   'He adoptado perros anteriormente.',                           'Familia con un niño',   'ACEPTADA'),
(11, 5, 'Piso amplio',      'Tengo experiencia cuidando gatos.',                           'Pareja',                'RECHAZADA'),
(2,  6, 'Casa con jardín',  'Tengo experiencia con perros.',                               'Familia con dos niños', 'ACEPTADA');

COMMIT;
