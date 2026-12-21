-- MiniMarket Amatista: base de datos de la tienda
-- Para dejar los datos como al inicio, vuelva a importar este archivo (borra la base y la crea de nuevo)
DROP DATABASE IF EXISTS minimarket;
CREATE DATABASE minimarket CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE minimarket;

CREATE TABLE clientes (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    usuario   VARCHAR(30) NOT NULL UNIQUE,
    clave     VARCHAR(50) NOT NULL,
    nombre    VARCHAR(80) NOT NULL,
    bloqueado TINYINT(1)  NOT NULL DEFAULT 0
);

CREATE TABLE productos (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    nombre    VARCHAR(80)   NOT NULL,
    categoria VARCHAR(30)   NOT NULL,
    precio    DECIMAL(10,2) NOT NULL,
    stock     INT           NOT NULL
);

CREATE TABLE ventas (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    cliente_id  INT           NOT NULL,
    producto_id INT           NOT NULL,
    cantidad    INT           NOT NULL,
    subtotal    DECIMAL(10,2) NOT NULL,
    descuento   DECIMAL(10,2) NOT NULL,
    igv         DECIMAL(10,2) NOT NULL,
    total       DECIMAL(10,2) NOT NULL,
    fecha       TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (cliente_id)  REFERENCES clientes (id),
    FOREIGN KEY (producto_id) REFERENCES productos (id)
);

-- Clientes: carla, diego y elena están activos; mario está bloqueado
INSERT INTO clientes (usuario, clave, nombre, bloqueado) VALUES
    ('carla', '1234',  'Carla Mamani',  0),
    ('diego', 'abcd',  'Diego Condori', 0),
    ('elena', 'e2026', 'Elena Quispe',  0),
    ('mario', '0000',  'Mario Huanca',  1);

-- Productos: el 10 tiene stock bajo (3) y el 11 está agotado (0)
INSERT INTO productos (nombre, categoria, precio, stock) VALUES
    ('Arroz extra 1 kg',          'Abarrotes', 4.50, 50),
    ('Aceite vegetal 1 L',        'Abarrotes', 9.90, 30),
    ('Fideos tallarín 250 g',     'Abarrotes', 2.50, 45),
    ('Leche evaporada 400 g',     'Lácteos',   4.20, 40),
    ('Yogur natural 1 L',         'Lácteos',   7.80, 20),
    ('Gaseosa cola 1.5 L',        'Bebidas',   7.50, 25),
    ('Agua mineral 625 ml',       'Bebidas',   1.50, 100),
    ('Galletas de vainilla',      'Snacks',    1.20, 60),
    ('Chocolate de leche 90 g',   'Snacks',    3.90, 35),
    ('Detergente en polvo 500 g', 'Limpieza',  6.80, 3),
    ('Papel higiénico x4',        'Limpieza',  5.50, 0);

-- Una venta inicial: Diego compró 2 leches
INSERT INTO ventas (cliente_id, producto_id, cantidad, subtotal, descuento, igv, total) VALUES
    (2, 4, 2, 8.40, 0.00, 1.51, 9.91);
