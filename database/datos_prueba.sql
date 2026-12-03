USE geoadopt;


INSERT INTO usuario (nombre, email, password_hash, telefono, rol) VALUES
('Carlos García', 'carlos@gmail.com', '1221', '600123456', 'USUARIO'),
('Laura Martínez', 'laura@gmail.com', '1221', '611234567', 'USUARIO'),
('Refugio Patitas', 'patitas@gmail.com', '1221', '622345678', 'REFUGIO'),
('Refugio Huellas', 'huellas@gmail.com', '1221', '633456789', 'REFUGIO'),
('Administrador', 'admin@geoadopt.es', '1221', '644567890', 'ADMIN');

INSERT INTO usuario (nombre, email, password_hash, telefono, rol) VALUES
('Refugio Amigos', 'amigos@gmail.com', '1221', '655111222', 'REFUGIO'),
('Refugio Esperanza', 'esperanza@gmail.com', '1221', '655222333', 'REFUGIO'),
('Refugio Animalia', 'animalia@gmail.com', '1221', '655333444', 'REFUGIO');

INSERT INTO refugio (id_usuario, nombre, cif, direccion, ubicacion, capacidad_max, verificado) VALUES
(3, 'Refugio Patitas', 'B12345678', 'Calle Mayor 12', 'Sevilla', 50, TRUE),
(4, 'Refugio Huellas', 'B23456789', 'Avenida Andalucía 25', 'Córdoba', 40, TRUE),
(6, 'Refugio Amigos', 'B34567890', 'Calle Sol 8', 'Málaga', 35, FALSE),
(7, 'Refugio Esperanza', 'B45678901', 'Calle Luna 15', 'Granada', 60, TRUE),
(8, 'Refugio Animalia', 'B56789012', 'Avenida del Parque 30', 'Cádiz', 45, FALSE);


INSERT INTO reporte (id_usuario, id_refugio, especie, descripcion, ubicacion, estado) VALUES
(1, NULL, 'Perro', 'Perro abandonado cerca de un parque.', 'Sevilla', 'PENDIENTE'),
(2, 1, 'Gato', 'Gato encontrado con una pata herida.', 'Córdoba', 'ASIGNADO'),
(1, 2, 'Perro', 'Cachorro encontrado sin collar.', 'Málaga', 'RESCATADO'),
(2, NULL, 'Gato', 'Gato abandonado en una carretera.', 'Granada', 'PENDIENTE'),
(1, 3, 'Conejo', 'Conejo encontrado en una zona rural.', 'Málaga', 'CERRADO');


INSERT INTO animal (id_refugio, id_reporte, nombre, especie, sexo, edad_aprox, tamano, estado_salud, vacunado, estado) VALUES
(1, 2, 'Luna', 'Gato', 'HEMBRA', '2 años', 'PEQUENO', 'Buena salud', TRUE, 'DISPONIBLE'),
(2, 3, 'Rocky', 'Perro', 'MACHO', '1 año', 'MEDIANO', 'Recuperado de una lesión', TRUE, 'DISPONIBLE'),
(3, 5, 'Nube', 'Conejo', 'HEMBRA', '6 meses', 'PEQUENO', 'Buena salud', FALSE, 'DISPONIBLE'),
(1, NULL, 'Max', 'Perro', 'MACHO', '4 años', 'GRANDE', 'Excelente estado de salud', TRUE, 'EN_PROCESO'),
(4, NULL, 'Milo', 'Gato', 'MACHO', '1 año', 'PEQUENO', 'Pendiente de revisión veterinaria', FALSE, 'DISPONIBLE');


INSERT INTO foto (id_reporte, id_animal, url) VALUES
(1, NULL, 'https://geoadopt.es/fotos/reporte1.jpg'),
(2, 1, 'https://geoadopt.es/fotos/luna.jpg'),
(3, 2, 'https://geoadopt.es/fotos/rocky.jpg'),
(NULL, 3, 'https://geoadopt.es/fotos/nube.jpg'),
(NULL, 4, 'https://geoadopt.es/fotos/max.jpg');


INSERT INTO usuario (nombre, email, password_hash, telefono, rol) VALUES
('Pedro Sánchez', 'pedro@gmail.com', 'hash_pedro123', '666111222', 'USUARIO'),
('Ana López', 'ana@gmail.com', 'hash_ana123', '666222333', 'USUARIO'),
('Marta Ruiz', 'marta@gmail.com', 'hash_marta123', '666333444', 'USUARIO');


INSERT INTO solicitud_adopcion (id_usuario, id_animal, vivienda, experiencia, familia, estado) VALUES
(1, 1, 'Piso con terraza', 'He tenido gatos anteriormente.', 'Pareja sin hijos', 'APROBADA'),
(2, 2, 'Casa con jardín', 'Tengo experiencia con perros.', 'Familia con dos niños', 'PENDIENTE'),
(9, 3, 'Piso', 'Nunca he tenido mascotas, pero estoy dispuesto a aprender.', 'Vivo solo', 'PENDIENTE'),
(10, 4, 'Casa con patio', 'He adoptado perros anteriormente.', 'Familia con un niño', 'RECHAZADA'),
(11, 5, 'Piso amplio', 'Tengo experiencia cuidando gatos.', 'Pareja', 'PENDIENTE');