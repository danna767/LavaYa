DROP DATABASE IF EXISTS lavaya;
CREATE DATABASE lavaya CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE lavaya;

CREATE TABLE tipo_encargo (
    id_tipo INT NOT NULL,
    descripcion VARCHAR(20) NOT NULL,
    CONSTRAINT pk_tipo_encargo PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_encargo_descripcion UNIQUE (descripcion)
);

CREATE TABLE cliente (
    rut VARCHAR(10) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(9) NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (rut),
    CONSTRAINT ck_cliente_rut CHECK (rut REGEXP '^[0-9]{7,8}-[0-9K]$'),
    CONSTRAINT ck_cliente_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
);

CREATE TABLE encargo (
    codigo VARCHAR(8) NOT NULL,
    id_tipo INT NOT NULL,
    descripcion VARCHAR(200) NOT NULL,
    estado VARCHAR(10) NOT NULL DEFAULT 'Recibido',
    rut_cliente VARCHAR(10) NOT NULL,
    peso INT NULL,
    planchado BOOLEAN NULL,
    material VARCHAR(10) NULL,
    pares INT NULL,
    CONSTRAINT pk_encargo PRIMARY KEY (codigo),
    CONSTRAINT fk_encargo_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_encargo (id_tipo),
    CONSTRAINT fk_encargo_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),
    CONSTRAINT ck_encargo_codigo CHECK (codigo REGEXP '^ENC-[0-9]{4}$'),
    CONSTRAINT ck_encargo_estado CHECK (estado IN ('Recibido', 'Listo', 'Retirado')),
    CONSTRAINT ck_encargo_peso CHECK (peso BETWEEN 1 AND 20),
    CONSTRAINT ck_encargo_material CHECK (material IN ('Tela', 'Cuero', 'Gamuza')),
    CONSTRAINT ck_encargo_pares CHECK (pares BETWEEN 1 AND 5),
    CONSTRAINT ck_encargo_datos_tipo CHECK (
        (id_tipo = 1 AND peso IS NOT NULL AND planchado IS NOT NULL AND material IS NULL AND pares IS NULL)
        OR
        (id_tipo = 2 AND material IS NOT NULL AND pares IS NOT NULL AND peso IS NULL AND planchado IS NULL)
    )
);

INSERT INTO tipo_encargo (id_tipo, descripcion) VALUES (1, 'Ropa');
INSERT INTO tipo_encargo (id_tipo, descripcion) VALUES (2, 'Calzado');
