SET NAMES utf8mb4;
DROP DATABASE IF EXISTS luz_de_barrio;
CREATE DATABASE luz_de_barrio CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE luz_de_barrio;

CREATE TABLE cliente (
    id     INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(10) NOT NULL UNIQUE,
    nombre VARCHAR(60) NOT NULL
);

CREATE TABLE tipo_sesion (
    id     INT PRIMARY KEY,
    nombre VARCHAR(20) NOT NULL UNIQUE
);

CREATE TABLE estado_sesion (
    id     INT PRIMARY KEY,
    nombre VARCHAR(20) NOT NULL UNIQUE,
    orden  INT NOT NULL
);

CREATE TABLE sesion (
    codigo         CHAR(8) PRIMARY KEY,
    descripcion    VARCHAR(100) NOT NULL,
    fecha_registro DATE NOT NULL,
    id_cliente     INT NOT NULL,
    id_tipo        INT NOT NULL,
    id_estado      INT NOT NULL DEFAULT 1,
    personas       INT NULL,
    fotos_editadas INT NULL,
    productos      INT NULL,
    fondos         INT NULL,
    CONSTRAINT fk_sesion_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id),
    CONSTRAINT fk_sesion_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_sesion (id),
    CONSTRAINT fk_sesion_estado FOREIGN KEY (id_estado) REFERENCES estado_sesion (id),
    CONSTRAINT chk_sesion_codigo CHECK (codigo REGEXP '^FOT-[0-9]{4}$'),
    CONSTRAINT chk_sesion_personas CHECK (personas BETWEEN 1 AND 8),
    CONSTRAINT chk_sesion_fotos CHECK (fotos_editadas BETWEEN 1 AND 20),
    CONSTRAINT chk_sesion_productos CHECK (productos BETWEEN 1 AND 20),
    CONSTRAINT chk_sesion_fondos CHECK (fondos BETWEEN 1 AND 4)
);

INSERT INTO tipo_sesion (id, nombre) VALUES
    (1, 'Retrato'),
    (2, 'Productos');

INSERT INTO estado_sesion (id, nombre, orden) VALUES
    (1, 'Registrado', 1),
    (2, 'En proceso', 2),
    (3, 'Listo', 3),
    (4, 'Cerrado', 4);

INSERT INTO cliente (codigo, nombre) VALUES
    ('CLI-001', 'Camila Soto Ferrada'),
    ('CLI-002', 'Tienda Mimbre Sur'),
    ('CLI-003', 'Joaquín Pardo Lillo');

INSERT INTO sesion (codigo, descripcion, fecha_registro, id_cliente, id_tipo, id_estado,
                    personas, fotos_editadas, productos, fondos) VALUES
    ('FOT-0001', 'Retrato familiar en estudio', '2026-11-20', 1, 1, 4, 4, 12, NULL, NULL),
    ('FOT-0002', 'Catálogo de canastos de verano', '2026-11-24', 2, 2, 3, NULL, NULL, 15, 3),
    ('FOT-0003', 'Retrato profesional para currículum', '2026-11-28', 3, 1, 2, 1, 5, NULL, NULL),
    ('FOT-0004', 'Fotos de lámparas para tienda online', '2026-12-01', 2, 2, 2, NULL, NULL, 8, 2),
    ('FOT-0005', 'Sesión de pareja en exterior', '2026-12-03', 1, 1, 1, 2, 10, NULL, NULL),
    ('FOT-0006', 'Productos de temporada navideña', '2026-12-05', 2, 2, 1, NULL, NULL, 20, 4),
    ('FOT-0007', 'Retrato grupal de equipo de trabajo', '2026-12-07', 3, 1, 1, 8, 20, NULL, NULL);
