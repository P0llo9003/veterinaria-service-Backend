-- liquibase formatted sql

-- changeset veterinaria:1
CREATE TABLE usuario (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario VARCHAR(30) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    rol VARCHAR(10) NOT NULL
);

-- changeset veterinaria:2
CREATE TABLE producto (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    precio INT NOT NULL,
    img VARCHAR(200) NOT NULL
);

-- changeset veterinaria:3
INSERT INTO usuario(usuario, password, rol) VALUES
('admin', '$2b$10$gfS0M4nqlwEllNLKOSsgHOBxe7nm3cJQdngmrzwhTL.XpGyCKuUf6', 'ADMIN');

-- changeset veterinaria:4
INSERT INTO producto(nombre, precio, img) VALUES
('Alimento para Perros', 25000, '/IMG/comidaperro.png'),
('Churu', 14990, '/IMG/churu.png'),
('Juguete Mordedor para Perros', 8990, '/IMG/mordedor-real.png'),
('Cuerda Mordedora para Perros', 6990, '/IMG/cuerda-mordedora-real.png');

-- changeset veterinaria:5
CREATE TABLE categoria (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(60) NOT NULL UNIQUE
);

-- changeset veterinaria:6
INSERT INTO categoria(nombre) VALUES ('Alimentos'), ('Juguetes'), ('Snacks');

-- changeset veterinaria:7
ALTER TABLE producto ADD COLUMN categoria_id BIGINT NULL;

-- changeset veterinaria:8
UPDATE producto SET categoria_id = (SELECT id FROM categoria WHERE nombre = 'Alimentos') WHERE nombre = 'Alimento para Perros';
UPDATE producto SET categoria_id = (SELECT id FROM categoria WHERE nombre = 'Snacks') WHERE nombre = 'Churu';
UPDATE producto SET categoria_id = (SELECT id FROM categoria WHERE nombre = 'Juguetes') WHERE nombre IN ('Juguete Mordedor para Perros', 'Cuerda Mordedora para Perros');
UPDATE producto SET categoria_id = (SELECT id FROM categoria WHERE nombre = 'Alimentos') WHERE categoria_id IS NULL;

-- changeset veterinaria:9
ALTER TABLE producto MODIFY categoria_id BIGINT NOT NULL;
ALTER TABLE producto ADD CONSTRAINT fk_producto_categoria FOREIGN KEY (categoria_id) REFERENCES categoria(id);

-- changeset veterinaria:10
CREATE TABLE boleta (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    fecha DATETIME NOT NULL,
    total INT NOT NULL,
    CONSTRAINT fk_boleta_usuario FOREIGN KEY (usuario_id) REFERENCES usuario(id)
);

-- changeset veterinaria:11
CREATE TABLE detalle_boleta (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    boleta_id BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario INT NOT NULL,
    subtotal INT NOT NULL,
    CONSTRAINT fk_detalle_boleta FOREIGN KEY (boleta_id) REFERENCES boleta(id),
    CONSTRAINT fk_detalle_producto FOREIGN KEY (producto_id) REFERENCES producto(id)
);

-- changeset veterinaria:12
INSERT INTO usuario(usuario, password, rol) VALUES ('vendedor', '$2b$10$abcdefghijklmnopqrstuuWtYKKa21hcGPsGzfYnwIPDfZvRVBFeu', 'VENDEDOR');
