DROP DATABASE IF EXISTS luz_de_barrio;
CREATE DATABASE luz_de_barrio;
USE luz_de_barrio;

CREATE TABLE cliente (
    id     INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(10) NOT NULL UNIQUE,
    nombre VARCHAR(60) NOT NULL
);

CREATE TABLE tipo_sesion (
    id     INT PRIMARY KEY,
    nombre VARCHAR(20) NOT NULL
);

CREATE TABLE estado_sesion (
    id     INT PRIMARY KEY,
    nombre VARCHAR(20) NOT NULL
);

CREATE TABLE sesion (
    codigo         VARCHAR(8) PRIMARY KEY,
    descripcion    VARCHAR(100) NOT NULL,
    fecha_registro DATE NOT NULL,
    id_cliente     INT NOT NULL,
    id_tipo        INT NOT NULL,
    id_estado      INT NOT NULL,
    personas       INT,
    fotos_editadas INT,
    productos      INT,
    fondos         INT,
    FOREIGN KEY (id_cliente) REFERENCES cliente (id),
    FOREIGN KEY (id_tipo) REFERENCES tipo_sesion (id),
    FOREIGN KEY (id_estado) REFERENCES estado_sesion (id),
    CHECK (codigo REGEXP '^FOT-[0-9]{4}$'),
    CHECK (personas BETWEEN 1 AND 8),
    CHECK (fotos_editadas BETWEEN 1 AND 20),
    CHECK (productos BETWEEN 1 AND 20),
    CHECK (fondos BETWEEN 1 AND 4)
);

INSERT INTO tipo_sesion (id, nombre) VALUES
    (1, 'Retrato'),
    (2, 'Productos');

INSERT INTO estado_sesion (id, nombre) VALUES
    (1, 'Registrado'),
    (2, 'En proceso'),
    (3, 'Listo'),
    (4, 'Cerrado');

INSERT INTO cliente (codigo, nombre) VALUES
    ('CLI-001', 'Camila Soto Ferrada'),
    ('CLI-002', 'Tienda Mimbre Sur'),
    ('CLI-003', 'Joaquin Pardo Lillo');

INSERT INTO sesion (codigo, descripcion, fecha_registro, id_cliente, id_tipo, id_estado,
                    personas, fotos_editadas, productos, fondos) VALUES
    ('FOT-0001', 'Retrato familiar en estudio', '2026-11-20', 1, 1, 4, 4, 12, NULL, NULL),
    ('FOT-0002', 'Catalogo de canastos de verano', '2026-11-24', 2, 2, 3, NULL, NULL, 15, 3),
    ('FOT-0003', 'Retrato profesional para curriculum', '2026-11-28', 3, 1, 2, 1, 5, NULL, NULL),
    ('FOT-0004', 'Fotos de lamparas para tienda online', '2026-12-01', 2, 2, 2, NULL, NULL, 8, 2),
    ('FOT-0005', 'Sesion de pareja en exterior', '2026-12-03', 1, 1, 1, 2, 10, NULL, NULL),
    ('FOT-0006', 'Productos de temporada navidena', '2026-12-05', 2, 2, 1, NULL, NULL, 20, 4),
    ('FOT-0007', 'Retrato grupal de equipo de trabajo', '2026-12-07', 3, 1, 1, 8, 20, NULL, NULL);
