DROP TABLE IF EXISTS solicitud_adopcion CASCADE;
DROP TABLE IF EXISTS foto               CASCADE;
DROP TABLE IF EXISTS animal             CASCADE;
DROP TABLE IF EXISTS reporte            CASCADE;
DROP TABLE IF EXISTS refugio            CASCADE;
DROP TABLE IF EXISTS usuario            CASCADE;


CREATE TABLE usuario (
  id_usuario         INTEGER       GENERATED ALWAYS AS IDENTITY,
  nombre             VARCHAR(100)  NOT NULL,
  email              VARCHAR(150)  NOT NULL,
  password_hash      VARCHAR(255)  NOT NULL,
  telefono           VARCHAR(20),
  rol                VARCHAR(10)   NOT NULL DEFAULT 'USUARIO',
  cuenta_confirmada  BOOLEAN       NOT NULL DEFAULT FALSE,
  fecha_registro     TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT pk_usuario        PRIMARY KEY (id_usuario),
  CONSTRAINT uq_usuario_email  UNIQUE (email),
  CONSTRAINT chk_usuario_rol   CHECK (rol IN ('USUARIO', 'REFUGIO', 'ADMIN'))
);


CREATE TABLE refugio (
  id_refugio     INTEGER        GENERATED ALWAYS AS IDENTITY,
  id_usuario     INTEGER        NOT NULL,
  nombre         VARCHAR(150)   NOT NULL,
  cif            VARCHAR(9)     NOT NULL,
  direccion      VARCHAR(255)   NOT NULL,
  latitud        NUMERIC(9, 6)  NOT NULL,
  longitud       NUMERIC(9, 6)  NOT NULL,
  capacidad_max  INTEGER        NOT NULL,
  verificado     BOOLEAN        NOT NULL DEFAULT FALSE,
  CONSTRAINT pk_refugio             PRIMARY KEY (id_refugio),
  CONSTRAINT uq_refugio_usuario     UNIQUE (id_usuario),
  CONSTRAINT uq_refugio_cif         UNIQUE (cif),
  CONSTRAINT chk_refugio_capacidad  CHECK (capacidad_max > 0),
  CONSTRAINT chk_refugio_latitud    CHECK (latitud  BETWEEN -90  AND 90),
  CONSTRAINT chk_refugio_longitud   CHECK (longitud BETWEEN -180 AND 180),
  CONSTRAINT fk_refugio_usuario FOREIGN KEY (id_usuario)
    REFERENCES usuario (id_usuario)
    ON UPDATE CASCADE ON DELETE RESTRICT
);

CREATE TABLE reporte (
  id_reporte   INTEGER        GENERATED ALWAYS AS IDENTITY,
  id_usuario   INTEGER,
  id_refugio   INTEGER,
  especie      VARCHAR(50)    NOT NULL,
  descripcion  TEXT,
  latitud      NUMERIC(9, 6)  NOT NULL,
  longitud     NUMERIC(9, 6)  NOT NULL,
  estado       VARCHAR(12)    NOT NULL DEFAULT 'ENVIADO',
  fecha        TIMESTAMPTZ    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT pk_reporte           PRIMARY KEY (id_reporte),
  CONSTRAINT chk_reporte_estado   CHECK (estado IN ('ENVIADO', 'ASIGNADO', 'EN_RESCATE', 'RESCATADO', 'CERRADO')),
  CONSTRAINT chk_reporte_latitud  CHECK (latitud  BETWEEN -90  AND 90),
  CONSTRAINT chk_reporte_longitud CHECK (longitud BETWEEN -180 AND 180),
  CONSTRAINT fk_reporte_usuario FOREIGN KEY (id_usuario)
    REFERENCES usuario (id_usuario)
    ON UPDATE CASCADE ON DELETE SET NULL,
  CONSTRAINT fk_reporte_refugio FOREIGN KEY (id_refugio)
    REFERENCES refugio (id_refugio)
    ON UPDATE CASCADE ON DELETE SET NULL
);


CREATE TABLE animal (
  id_animal     INTEGER       GENERATED ALWAYS AS IDENTITY,
  id_refugio    INTEGER       NOT NULL,
  id_reporte    INTEGER,
  nombre        VARCHAR(100),
  especie       VARCHAR(50)   NOT NULL,
  sexo          VARCHAR(11)   NOT NULL DEFAULT 'DESCONOCIDO',
  edad_aprox    VARCHAR(30),
  tamano        VARCHAR(7),
  estado_salud  VARCHAR(255),
  vacunado      BOOLEAN       NOT NULL DEFAULT FALSE,
  estado        VARCHAR(10)   NOT NULL DEFAULT 'DISPONIBLE',
  CONSTRAINT pk_animal          PRIMARY KEY (id_animal),
  CONSTRAINT uq_animal_reporte  UNIQUE (id_reporte),
  CONSTRAINT chk_animal_sexo    CHECK (sexo IN ('MACHO', 'HEMBRA', 'DESCONOCIDO')),
  CONSTRAINT chk_animal_tamano  CHECK (tamano IN ('PEQUENO', 'MEDIANO', 'GRANDE')),
  CONSTRAINT chk_animal_estado  CHECK (estado IN ('DISPONIBLE', 'EN_TRAMITE', 'ADOPTADO')),
  CONSTRAINT fk_animal_refugio FOREIGN KEY (id_refugio)
    REFERENCES refugio (id_refugio)
    ON UPDATE CASCADE ON DELETE RESTRICT,
  CONSTRAINT fk_animal_reporte FOREIGN KEY (id_reporte)
    REFERENCES reporte (id_reporte)
    ON UPDATE CASCADE ON DELETE SET NULL
);

CREATE TABLE foto (
  id_foto     INTEGER       GENERATED ALWAYS AS IDENTITY,
  id_reporte  INTEGER,
  id_animal   INTEGER,
  url         VARCHAR(500)  NOT NULL,
  CONSTRAINT pk_foto             PRIMARY KEY (id_foto),
  -- En MySQL este CHECK daba error con ON DELETE CASCADE; en PostgreSQL es válido.
  CONSTRAINT chk_foto_pertenece  CHECK (id_reporte IS NOT NULL OR id_animal IS NOT NULL),
  CONSTRAINT fk_foto_reporte FOREIGN KEY (id_reporte)
    REFERENCES reporte (id_reporte)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_foto_animal FOREIGN KEY (id_animal)
    REFERENCES animal (id_animal)
    ON UPDATE CASCADE ON DELETE CASCADE
);


CREATE TABLE solicitud_adopcion (
  id_solicitud  INTEGER       GENERATED ALWAYS AS IDENTITY,
  id_usuario    INTEGER       NOT NULL,
  id_animal     INTEGER       NOT NULL,
  vivienda      VARCHAR(100)  NOT NULL,
  experiencia   TEXT,
  familia       VARCHAR(255),
  estado        VARCHAR(9)    NOT NULL DEFAULT 'PENDIENTE',
  fecha         TIMESTAMPTZ   NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT pk_solicitud                  PRIMARY KEY (id_solicitud),
  CONSTRAINT uq_solicitud_usuario_animal   UNIQUE (id_usuario, id_animal),
  CONSTRAINT chk_solicitud_estado          CHECK (estado IN ('PENDIENTE', 'ACEPTADA', 'RECHAZADA')),
  CONSTRAINT fk_solicitud_usuario FOREIGN KEY (id_usuario)
    REFERENCES usuario (id_usuario)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_solicitud_animal FOREIGN KEY (id_animal)
    REFERENCES animal (id_animal)
    ON UPDATE CASCADE ON DELETE CASCADE
);

CREATE INDEX idx_reporte_usuario   ON reporte (id_usuario);
CREATE INDEX idx_reporte_refugio   ON reporte (id_refugio);
CREATE INDEX idx_reporte_estado    ON reporte (estado);
CREATE INDEX idx_animal_refugio    ON animal (id_refugio);
CREATE INDEX idx_animal_estado     ON animal (estado);
CREATE INDEX idx_foto_reporte      ON foto (id_reporte);
CREATE INDEX idx_foto_animal       ON foto (id_animal);
CREATE INDEX idx_solicitud_animal  ON solicitud_adopcion (id_animal);
