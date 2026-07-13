/*
  Script de creación de base de datos para TechStore
*/

DROP DATABASE IF EXISTS techstore;
CREATE DATABASE techstore DEFAULT CHARACTER SET utf8mb4 DEFAULT COLLATE utf8mb4_unicode_ci;
USE techstore;

-- 1. Eliminación de tablas preexistentes en orden inverso de jerarquía por llaves foráneas
DROP TABLE IF EXISTS producto;
DROP TABLE IF EXISTS categoria;

-- 2. Creación de la Tabla de Categorías (Laptops, Smartphones, Componentes, etc.)
CREATE TABLE categoria (
  id_categoria INT NOT NULL AUTO_INCREMENT,
  descripcion VARCHAR(50) NOT NULL,
  ruta_imagen VARCHAR(1024),
  activo BOOLEAN DEFAULT TRUE,
  PRIMARY KEY (id_categoria),
  UNIQUE KEY uk_categoria_descripcion (descripcion)
) ENGINE = InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. Creación de la Tabla de Productos (Artículos tecnológicos vinculados a una categoría)
CREATE TABLE producto (
  id_producto INT NOT NULL AUTO_INCREMENT,
  id_categoria INT NOT NULL,
  descripcion VARCHAR(50) NOT NULL,
  detalle TEXT,
  precio DECIMAL(12,2) NOT NULL,
  existencias INT NOT NULL DEFAULT 0,
  ruta_imagen VARCHAR(1024),
  activo BOOLEAN DEFAULT TRUE,
  PRIMARY KEY (id_producto),
  CONSTRAINT fk_producto_categoria FOREIGN KEY (id_categoria) REFERENCES categoria (id_categoria) ON DELETE RESTRICT
) ENGINE = InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. Inserción de Datos de Prueba Iniciales (Categorías) - Actualizado con tu bucket real
INSERT INTO categoria (id_categoria, descripcion, ruta_imagen, activo) VALUES 
(1, 'Laptops y Computadoras', 'https://techstore-28d14.firebasestorage.app/techstore/categoria/img00000000000001.png', true),
(2, 'Smartphones y Tablets', 'https://techstore-28d14.firebasestorage.app/techstore/categoria/img00000000000002.png', true),
(3, 'Componentes y Hardware', 'https://techstore-28d14.firebasestorage.app/techstore/categoria/img00000000000003.png', true),
(4, 'Accesorios y Periféricos', 'https://techstore-28d14.firebasestorage.app/techstore/categoria/img00000000000004.png', false);

-- 5. Inserción de Datos de Prueba Iniciales (Productos) - Actualizado con tu bucket real
INSERT INTO producto (id_producto, id_categoria, descripcion, detalle, precio, existencias, ruta_imagen, activo) VALUES
(1, 1, 'Laptop ASUS ROG Strix', 'Procesador AMD Ryzen 9, 32GB RAM, 1TB SSD, RTX 4070.', 895000.00, 15, 'https://techstore-28d14.firebasestorage.app/techstore/producto/img00000000000001.png', true),
(2, 1, 'MacBook Air M3', 'Chip M3 de Apple, 16GB memoria unificada, 512GB SSD.', 720000.00, 8, 'https://techstore-28d14.firebasestorage.app/techstore/producto/img00000000000002.png', true),
(3, 2, 'iPhone 15 Pro Max', 'Pantalla Super Retina XDR, Titanio Negro, 256GB.', 680000.00, 22, 'https://techstore-28d14.firebasestorage.app/techstore/producto/img00000000000003.png', true),
(4, 3, 'Tarjeta Gráfica NVIDIA RTX 4080', '16GB GDDR6X, Edición Overclocked de fábrica.', 595000.00, 5, 'https://techstore-28d14.firebasestorage.app/techstore/producto/img00000000000004.png', true),
(5, 4, 'Teclado Mecánico Corsair K70', 'Switches Cherry MX Red, Retroiluminación RGB integrada.', 75000.00, 40, 'https://techstore-28d14.firebasestorage.app/techstore/producto/img00000000000005.png', true);