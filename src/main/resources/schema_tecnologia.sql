CREATE TABLE IF NOT EXISTS upeu_categoria (
 id_categoria IDENTITY NOT NULL,
nombre VARCHAR(50) NOT NULL,
    CONSTRAINT upeu_categoria_pk PRIMARY KEY (id_categoria)
    );

CREATE TABLE IF NOT EXISTS upeu_marca (
id_marca IDENTITY NOT NULL,
nombre VARCHAR(50) NOT NULL,
    CONSTRAINT upeu_marca_pk PRIMARY KEY (id_marca)
    );

CREATE TABLE IF NOT EXISTS upeu_producto (
id_producto IDENTITY NOT NULL,
nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255),
    precio_venta DOUBLE NOT NULL,
    precio_compra DOUBLE NOT NULL,
    stock DOUBLE NOT NULL,
    id_categoria INTEGER NOT NULL,
    id_marca INTEGER NOT NULL,
    CONSTRAINT upeu_producto_pk PRIMARY KEY (id_producto),
    FOREIGN KEY (id_categoria) REFERENCES upeu_categoria(id_categoria),
    FOREIGN KEY (id_marca) REFERENCES upeu_marca(id_marca)
    );

MERGE INTO upeu_categoria (id_categoria, nombre) KEY(id_categoria)
    VALUES (1, 'Laptops'), (2, 'Celulares'), (3, 'Impresoras'), (4, 'Componentes de PC');

MERGE INTO upeu_marca (id_marca, nombre) KEY(id_marca)
    VALUES (1, 'ASUS'), (2, 'Lenovo'), (3, 'HP'), (4, 'Samsung'), (5, 'Apple');