CREATE TABLE productos (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    precio NUMERIC(10, 2) NOT NULL,
    stock INTEGER NOT NULL
);

INSERT INTO productos (nombre, precio, stock)
VALUES
    ('Teclado', 50.00, 10),
    ('Monitor', 200.00, 5),
    ('Raton', 25.00, 20),
    ('Auriculares', 79.99, 15),
    ('Webcam', 45.00, 8);
