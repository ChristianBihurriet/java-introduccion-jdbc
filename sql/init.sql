CREATE TABLE categorias (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE productos (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    precio NUMERIC(10, 2) NOT NULL,
    stock INTEGER NOT NULL,
    categoria_id BIGINT NOT NULL REFERENCES categorias (id)
);

INSERT INTO categorias (nombre)
VALUES
    ('Perifericos'),
    ('Pantallas'),
    ('Audio');

INSERT INTO productos (nombre, precio, stock, categoria_id)
VALUES
    ('Teclado', 50.00, 10, 1),
    ('Monitor', 200.00, 5, 2),
    ('Raton', 25.00, 20, 1),
    ('Auriculares', 79.99, 15, 3),
    ('Webcam', 45.00, 8, 1);
