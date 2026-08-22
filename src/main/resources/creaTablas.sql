-- 1. Creación de la base de datos y usuario
DROP DATABASE IF EXISTS techstore;
CREATE DATABASE techstore
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE techstore;

-- 2. Tabla de categorías
CREATE TABLE categoria (
  id_categoria INT NOT NULL AUTO_INCREMENT,
  descripcion VARCHAR(50) NOT NULL,
  ruta_imagen TEXT,
  activo BOOLEAN,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_categoria),
  UNIQUE (descripcion),
  INDEX ndx_descripcion (descripcion)
) ENGINE = InnoDB;

-- 3. Tabla de productos
CREATE TABLE producto (
  id_producto INT NOT NULL AUTO_INCREMENT,
  id_categoria INT NOT NULL,
  descripcion VARCHAR(50) NOT NULL,  
  detalle TEXT, 
  precio DECIMAL(12,2) CHECK (precio >= 0),
  existencias INT UNSIGNED CHECK (existencias >= 0),
  ruta_imagen TEXT,
  activo BOOLEAN,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_producto),
  UNIQUE (descripcion),
  INDEX ndx_descripcion (descripcion),
  FOREIGN KEY fk_producto_categoria (id_categoria) REFERENCES categoria(id_categoria)
) ENGINE = InnoDB;

-- 4. Tabla de usuarios
CREATE TABLE usuario (
  id_usuario INT NOT NULL AUTO_INCREMENT,
  username VARCHAR(30) NOT NULL UNIQUE,
  password VARCHAR(512) NOT NULL,
  nombre VARCHAR(20) NOT NULL,
  apellidos VARCHAR(30) NOT NULL,
  correo VARCHAR(75) NULL UNIQUE,
  telefono VARCHAR(25) NULL,
  ruta_imagen TEXT,
  activo BOOLEAN,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_usuario),
  CHECK (correo REGEXP '^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$'),
  INDEX ndx_username (username)
) ENGINE = InnoDB;

-- 5. Tabla de facturas
CREATE TABLE factura (
  id_factura INT NOT NULL AUTO_INCREMENT,
  id_usuario INT NOT NULL,
  fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP,  
  total DECIMAL(12,2) CHECK (total > 0),
  estado VARCHAR(30) NOT NULL,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_factura),  
  INDEX ndx_id_usuario (id_usuario),
  FOREIGN KEY fk_factura_usuario (id_usuario) REFERENCES usuario(id_usuario)
) ENGINE = InnoDB;

-- 6. Tabla de ventas
CREATE TABLE venta (
  id_venta INT NOT NULL AUTO_INCREMENT,
  id_factura INT NOT NULL,
  id_producto INT NOT NULL,
  precio_historico DECIMAL(12,2) CHECK (precio_historico >= 0), 
  cantidad INT UNSIGNED CHECK (cantidad > 0),
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_venta),
  INDEX ndx_factura (id_factura),
  INDEX ndx_producto (id_producto),
  UNIQUE (id_factura, id_producto),
  FOREIGN KEY fk_venta_factura (id_factura) REFERENCES factura(id_factura),
  FOREIGN KEY fk_venta_producto (id_producto) REFERENCES producto(id_producto)
) ENGINE = InnoDB;

-- 7. Tabla de roles
CREATE TABLE rol (
  id_rol INT NOT NULL AUTO_INCREMENT,
  rol VARCHAR(20) UNIQUE,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_rol)
) ENGINE = InnoDB;

-- 8. Tabla de relación entre usuarios y roles
CREATE TABLE usuario_rol (
  id_usuario INT NOT NULL,
  id_rol INT NOT NULL,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_usuario, id_rol),
  FOREIGN KEY fk_usuarioRol_usuario (id_usuario) REFERENCES usuario(id_usuario),
  FOREIGN KEY fk_usuarioRol_rol (id_rol) REFERENCES rol(id_rol)
) ENGINE = InnoDB;

-- 9. Tabla de rutas (Permisos dinámicos)
CREATE TABLE ruta (
  id_ruta INT AUTO_INCREMENT NOT NULL,
  ruta VARCHAR(255) NOT NULL,
  id_rol INT NULL,
  requiere_rol BOOLEAN NOT NULL DEFAULT TRUE,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CHECK (id_rol IS NOT NULL OR requiere_rol = FALSE),
  PRIMARY KEY (id_ruta),
  FOREIGN KEY (id_rol) REFERENCES rol(id_rol)
) ENGINE = InnoDB;

-- 10. Tabla de constantes
CREATE TABLE constante (
  id_constante INT AUTO_INCREMENT NOT NULL,
  atributo VARCHAR(25) NOT NULL,
  valor VARCHAR(150) NOT NULL,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_constante),
  UNIQUE (atributo)
) ENGINE = InnoDB;

-- 11. Tabla de lista de deseos (Wishlist)
CREATE TABLE wishlist (
  id_wishlist BIGINT NOT NULL AUTO_INCREMENT,
  id_usuario INT NOT NULL,
  id_producto INT NOT NULL,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id_wishlist),
  UNIQUE KEY uk_usuario_producto (id_usuario, id_producto),
  FOREIGN KEY fk_wishlist_usuario (id_usuario) REFERENCES usuario(id_usuario) ON DELETE CASCADE,
  FOREIGN KEY fk_wishlist_producto (id_producto) REFERENCES producto(id_producto) ON DELETE CASCADE
) ENGINE = InnoDB;

-- 12. Tabla de Reseñas y Calificaciones
CREATE TABLE resena (
  id_resena INT NOT NULL AUTO_INCREMENT,
  id_usuario INT NOT NULL,
  id_producto INT NOT NULL,
  calificacion INT NOT NULL CHECK (calificacion BETWEEN 1 AND 5),
  comentario VARCHAR(500),
  fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id_resena),
  UNIQUE KEY uk_resena_usuario_producto (id_usuario, id_producto),
  FOREIGN KEY fk_resena_usuario (id_usuario) REFERENCES usuario(id_usuario) ON DELETE CASCADE,
  FOREIGN KEY fk_resena_producto (id_producto) REFERENCES producto(id_producto) ON DELETE CASCADE
) ENGINE = InnoDB;

-- =====================================================
-- INSERCIÓN DE DATOS INICIALES
-- =====================================================

-- Inserción de usuarios con contraseñas encriptadas (Claves: 123, 456, 789)
INSERT INTO usuario (id_usuario, username, password, nombre, apellidos, correo, telefono, ruta_imagen, activo) VALUES 
(1, 'juan', '$2a$10$P1.w58XvnaYQUQgZUCk4aO/RTRl8EValluCqB3S2VMLTbRt.tlre.', 'Juan', 'Castro Mora', 'jcastro@gmail.com', '4556-8978', 'https://img2.rtve.es/i/?w=1600&i=1677587980597.jpg', TRUE),
(2, 'rebeca', '$2a$10$GkEj.ZzmQa/aEfDmtLIh3udIH5fMphx/35d0EYeqZL5uzgCJ0lQRi', 'Rebeca', 'Contreras Mora', 'acontreras@gmail.com', '5456-8789', 'https://media.licdn.com/dms/image/v2/C5603AQGwjJ5ht4bWXQ/profile-displayphoto-shrink_200_200/profile-displayphoto-shrink_200_200/0/1661476259292?e=2147483647&v=beta&t=9_i5zTdqHRMSXlb9H4TuWkWeRGQXmaZLjxkBlWsg2lg', TRUE),
(3, 'pedro', '$2a$10$koGR7eS22Pv5KdaVJKDcge04ZB53iMiw76.UjHPY.XyVYlYqXnPbO', 'Pedro', 'Mena Loria', 'lmena@gmail.com', '7898-8936', 'https://upload.wikimedia.org/wikipedia/commons/thumb/f/fd/Eduardo_de_Pedro_2019.jpg/480px-Eduardo_de_Pedro_2019.jpg?20200109230854', TRUE);

-- Inserción de roles (1=ADMIN, 2=VENDEDOR, 3=USER)
INSERT INTO rol (id_rol, rol) VALUES 
(1, 'ADMIN'), 
(2, 'VENDEDOR'), 
(3, 'USER');

-- Asignación de roles a usuarios
INSERT INTO usuario_rol (id_usuario, id_rol) VALUES
(1, 1), (1, 2), (1, 3), -- Juan -> ADMIN, VENDEDOR, USER
(2, 2), (2, 3),         -- Rebeca -> VENDEDOR, USER
(3, 3);                 -- Pedro -> USER

-- Inserción de categorías de prueba
INSERT INTO categoria (id_categoria, descripcion, ruta_imagen, activo) VALUES 
(1, 'Monitores', 'https://image.benq.com/is/image/benqco/monitor-all-series-kv-m?$ResponsivePreset$&fmt=png-alpha', TRUE), 
(2, 'Teclados', 'https://cnnespanol.cnn.com/wp-content/uploads/2022/04/teclado-mecanico.jpg', TRUE),
(3, 'Tarjeta Madre', 'https://static-geektopia.com/storage/thumbs/784x311/788/7884251b/98c0f4a5.webp', TRUE),
(4, 'Celulares', 'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSyVjIkJkEs1CqujaBs6G0PUxGJJ4vlCTFxsQ&s', FALSE);

-- Inserción de productos
INSERT INTO producto (id_categoria, descripcion, detalle, precio, existencias, ruta_imagen, activo) VALUES
(1, 'Monitor AOC 19', 'Monitor LCD HD 19 pulgadas AOC', 23000, 5, 'https://c.pxhere.com/images/ec/fd/d67b367ed6467eb826842ac81d3b-1453591.jpg!d', TRUE),
(1, 'Monitor MAC', 'Monitor Retina Mac Apple', 27000, 2, 'https://c.pxhere.com/photos/17/77/Art_Calendar_Cc0_Creative_Design_High_Resolution_Mac_Stock-1622403.jpg!d', TRUE),
(2, 'Teclado español everex', 'Teclado Everex idioma español', 45000, 5, 'https://http2.mlstatic.com/D_NQ_NP_984317-MLA43206062255_082020-O.webp', TRUE),
(2, 'Teclado fisico gamer', 'Teclado mecánico retroiluminado', 57000, 2, 'https://cyberteamcr.com/wp-content/uploads/2024/02/16064_11399.webp', TRUE),
(3, 'CPU Intel 7i', 'Procesador Intel Core i7 12va gen', 15780, 5, 'https://live.staticflickr.com/7391/9662276651_f4aa27d5ca_b.jpg', TRUE);

-- Inserción de rutas que requieren rol
INSERT INTO ruta (ruta, id_rol, requiere_rol) VALUES 
('/producto/nuevo', 1, TRUE),
('/producto/guardar', 1, TRUE),
('/producto/modificar/**', 1, TRUE),
('/producto/eliminar/**', 1, TRUE),
('/categoria/nuevo', 1, TRUE),
('/categoria/guardar', 1, TRUE),
('/categoria/modificar/**', 1, TRUE),
('/categoria/eliminar/**', 1, TRUE),
('/usuario/**', 1, TRUE),
('/constante/**', 1, TRUE),
('/role/**', 1, TRUE),
('/usuario_role/**', 1, TRUE),
('/ruta/**', 1, TRUE),
('/producto/listado', 2, TRUE),
('/categoria/listado', 2, TRUE),
('/reportes/**', 2, TRUE),
('/paypal/**', 3, TRUE),
('/facturar/carrito', 3, TRUE),
('/wishlist/**', 3, TRUE);

-- Inserción de rutas públicas (Sin requerir rol)
INSERT INTO ruta (ruta, requiere_rol) VALUES 
('/', FALSE),
('/index', FALSE),
('/pruebas/**', FALSE),
('/errores/**', FALSE),
('/carrito/**', FALSE),
('/registro/**', FALSE),
('/403', FALSE),
('/fav/**', FALSE),
('/js/**', FALSE),
('/css/**', FALSE),
('/webjars/**', FALSE);

-- Inserción de constantes
INSERT INTO constante (atributo, valor) VALUES 
('dominio', 'localhost'),
('dolar', '520.75'),
('servidor.http', 'http://localhost');

-- Inserción de Facturas y Ventas de prueba (para compras verificadas)
INSERT INTO factura (id_factura, id_usuario, fecha, total, estado) VALUES
(1, 3, NOW() - INTERVAL 5 DAY, 167780.00, 'Entregado'),
(2, 2, NOW() - INTERVAL 3 DAY, 167780.00, 'Entregado'),
(3, 1, NOW() - INTERVAL 2 DAY, 167780.00, 'Entregado');

INSERT INTO venta (id_factura, id_producto, precio_historico, cantidad) VALUES
(1, 1, 23000.00, 1), (1, 2, 27000.00, 1), (1, 3, 45000.00, 1), (1, 4, 57000.00, 1), (1, 5, 15780.00, 1),
(2, 1, 23000.00, 1), (2, 2, 27000.00, 1), (2, 3, 45000.00, 1), (2, 4, 57000.00, 1), (2, 5, 15780.00, 1),
(3, 1, 23000.00, 1), (3, 2, 27000.00, 1), (3, 3, 45000.00, 1), (3, 4, 57000.00, 1), (3, 5, 15780.00, 1);

-- Inserción de Reseñas iniciales para todos los productos
INSERT INTO resena (id_usuario, id_producto, calificacion, comentario, fecha) VALUES
-- Producto 1: Monitor AOC 19
(3, 1, 5, 'Excelente calidad de imagen para trabajo diario y oficina. Muy satisfecho con la compra.', NOW() - INTERVAL 4 DAY),
(2, 1, 4, 'Buen monitor, los colores son nítidos y llegó rápido. Buena relación calidad-precio.', NOW() - INTERVAL 3 DAY),
(1, 1, 5, 'Cumple perfectamente con lo esperado, fácil instalación y bajo consumo.', NOW() - INTERVAL 1 DAY),

-- Producto 2: Monitor MAC
(1, 2, 5, 'Una pantalla impresionante con colores súper vivos. Perfecta para diseño gráfico y edición.', NOW() - INTERVAL 2 DAY),
(2, 2, 5, 'Calidad Apple inigualable, resolución retina impecable. Recomendado al 100%.', NOW() - INTERVAL 3 DAY),
(3, 2, 5, 'Claridad visual increíble, vale cada colón invertido.', NOW() - INTERVAL 4 DAY),

-- Producto 3: Teclado español everex
(3, 3, 4, 'Teclas suaves y distribución en español correcta. Muy cómodo para jornadas largas de escritura.', NOW() - INTERVAL 4 DAY),
(2, 3, 5, 'Excelente teclado de oficina, silencioso y con muy buen tacto.', NOW() - INTERVAL 2 DAY),
(1, 3, 4, 'Buena relación calidad-precio para trabajar desde casa.', NOW() - INTERVAL 1 DAY),

-- Producto 4: Teclado fisico gamer
(1, 4, 5, 'Los switches mecánicos responden de maravilla y las luces RGB están geniales. Excelente construcción.', NOW() - INTERVAL 1 DAY),
(3, 4, 5, 'Excelente para gaming, respuesta instantánea y materiales de gran durabilidad.', NOW() - INTERVAL 3 DAY),
(2, 4, 4, 'Muy buen teclado mecánico, excelente feedback táctil y estética.', NOW() - INTERVAL 2 DAY),

-- Producto 5: CPU Intel 7i
(2, 5, 5, 'Potencia increíble para multitarea y renderizado pesado. Rendimiento top.', NOW() - INTERVAL 3 DAY),
(1, 5, 4, 'Muy rápido y estable para juegos y trabajo pesado. Temperaturas bajo control.', NOW() - INTERVAL 2 DAY),
(3, 5, 5, 'Excelente procesador, velocidades de procesamiento inmejorables.', NOW() - INTERVAL 4 DAY);