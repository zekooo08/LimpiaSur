CREATE DATABASE IF NOT EXISTS limpiasur
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE limpiasur;

DROP TABLE IF EXISTS prenda;
DROP TABLE IF EXISTS cliente;
DROP TABLE IF EXISTS tipo_prenda;

CREATE TABLE tipo_prenda (
                             id INT PRIMARY KEY,
                             nombre VARCHAR(50) NOT NULL UNIQUE
);

INSERT INTO tipo_prenda (id, nombre) VALUES
                                         (1, 'Prenda cotidiana'),
                                         (2, 'Ropa de cama y hogar'),
                                         (3, 'Prenda delicada o formal');

CREATE TABLE cliente (
                         id INT AUTO_INCREMENT PRIMARY KEY,
                         rut VARCHAR(15) NOT NULL UNIQUE,
                         nombre_completo VARCHAR(120) NOT NULL,
                         telefono CHAR(9) NOT NULL
);

CREATE TABLE prenda (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        codigo_ticket CHAR(6) NOT NULL UNIQUE,
                        id_cliente INT NOT NULL,
                        id_tipo INT NOT NULL,
                        descripcion VARCHAR(150) NOT NULL,
                        color_principal VARCHAR(50) NOT NULL,
                        peso DECIMAL(5,2) NOT NULL,
                        urgencia_dias INT NOT NULL,
                        estado VARCHAR(30) NOT NULL DEFAULT 'Recepcionada',

    -- Tipo 1: Prenda cotidiana
                        tipo_tela VARCHAR(20) NULL,
                        cantidad_manchas INT NULL,

    -- Tipo 2: Ropa de cama y hogar
                        tamano VARCHAR(20) NULL,
                        desmanchado_profundo BOOLEAN NULL,

    -- Tipo 3: Prenda delicada o formal
                        tipo_cuidado VARCHAR(25) NULL,
                        nivel_fragilidad VARCHAR(15) NULL,

                        CONSTRAINT fk_prenda_cliente FOREIGN KEY (id_cliente) REFERENCES cliente(id),
                        CONSTRAINT fk_prenda_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_prenda(id),
                        CONSTRAINT chk_peso CHECK (peso > 0 AND peso <= 30),
                        CONSTRAINT chk_urgencia CHECK (urgencia_dias BETWEEN 1 AND 15),
                        CONSTRAINT chk_estado CHECK (estado IN ('Recepcionada', 'En proceso', 'Lista para retiro', 'Entregada'))
);