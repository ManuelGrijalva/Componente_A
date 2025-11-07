-- =====================================================
-- SCRIPT DE INICIALIZACIÓN DE BASE DE DATOS
-- Componente A - Sistema de Clientes y Pedidos
-- =====================================================

-- Crear base de datos
CREATE DATABASE IF NOT EXISTS componente_a_db 
CHARACTER SET utf8mb4 
COLLATE utf8mb4_unicode_ci;

-- Usar la base de datos
USE componente_a_db;

-- Crear usuario para la aplicación
CREATE USER IF NOT EXISTS 'componente_a'@'localhost' IDENTIFIED BY 'password123';
CREATE USER IF NOT EXISTS 'componente_a'@'%' IDENTIFIED BY 'password123';

-- Otorgar permisos
GRANT ALL PRIVILEGES ON componente_a_db.* TO 'componente_a'@'localhost';
GRANT ALL PRIVILEGES ON componente_a_db.* TO 'componente_a'@'%';
FLUSH PRIVILEGES;

-- =====================================================
-- TABLAS (se crean automáticamente con JPA/Hibernate)
-- Esto es solo referencia del esquema esperado
-- =====================================================

-- Tabla: clientes
/*
CREATE TABLE clientes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(50) UNIQUE NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    telefono VARCHAR(15),
    direccion VARCHAR(200),
    ciudad VARCHAR(50),
    pais VARCHAR(50),
    codigo_postal VARCHAR(10),
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_clientes_email (email),
    INDEX idx_clientes_codigo (codigo),
    INDEX idx_clientes_activo (activo)
);
*/

-- Tabla: pedidos
/*
CREATE TABLE pedidos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(50) UNIQUE NOT NULL,
    cliente_id BIGINT NOT NULL,
    descripcion VARCHAR(500) NOT NULL,
    cantidad DECIMAL(10,2) NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    precio_base DECIMAL(12,2),
    descuento DECIMAL(5,2),
    precio_total DECIMAL(12,2) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    observaciones VARCHAR(200),
    fecha_entrega_estimada DATETIME,
    fecha_entrega DATETIME,
    fecha_entrega_real DATETIME,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (cliente_id) REFERENCES clientes(id),
    INDEX idx_pedidos_cliente (cliente_id),
    INDEX idx_pedidos_estado (estado),
    INDEX idx_pedidos_codigo (codigo),
    INDEX idx_pedidos_fecha_creacion (fecha_creacion)
);
*/

-- =====================================================
-- DATOS DE PRUEBA (Opcional)
-- =====================================================

-- Nota: Estos datos se pueden insertar después de que JPA cree las tablas
-- o usar data.sql en Spring Boot

/*
-- Clientes de prueba
INSERT INTO clientes (codigo, nombre, apellido, email, telefono, direccion, ciudad, pais, codigo_postal, activo) VALUES
('CLI-001', 'Juan', 'Pérez', 'juan.perez@email.com', '555-0001', 'Av. Principal 123', 'Madrid', 'España', '28001', TRUE),
('CLI-002', 'María', 'González', 'maria.gonzalez@email.com', '555-0002', 'Calle Segunda 456', 'Barcelona', 'España', '08001', TRUE),
('CLI-003', 'Carlos', 'Rodríguez', 'carlos.rodriguez@email.com', '555-0003', 'Plaza Mayor 789', 'Valencia', 'España', '46001', TRUE);

-- Pedidos de prueba
INSERT INTO pedidos (codigo, cliente_id, descripcion, cantidad, precio_unitario, precio_base, precio_total, estado, observaciones) VALUES
('PED-001', 1, 'Pedido de productos electrónicos', 2.00, 299.99, 599.98, 695.98, 'PENDIENTE', 'Entrega urgente'),
('PED-002', 2, 'Suministros de oficina', 10.00, 15.50, 155.00, 179.80, 'PROCESANDO', 'Pedido regular'),
('PED-003', 1, 'Equipos de computación', 1.00, 1200.00, 1200.00, 1392.00, 'ENVIADO', 'Cliente VIP');
*/

-- =====================================================
-- VERIFICACIÓN
-- =====================================================

-- Verificar que la base de datos se creó correctamente
SHOW DATABASES LIKE 'componente_a_db';

-- Verificar usuarios
SELECT User, Host FROM mysql.user WHERE User = 'componente_a';

-- Verificar permisos
SHOW GRANTS FOR 'componente_a'@'localhost';

-- Mostrar tablas (después de ejecutar la aplicación)
-- SHOW TABLES;

-- =====================================================
-- COMANDOS ÚTILES PARA MANTENIMIENTO
-- =====================================================

-- Reiniciar auto_increment
-- ALTER TABLE clientes AUTO_INCREMENT = 1;
-- ALTER TABLE pedidos AUTO_INCREMENT = 1;

-- Limpiar datos de prueba
-- DELETE FROM pedidos;
-- DELETE FROM clientes;

-- Eliminar base de datos (CUIDADO!)
-- DROP DATABASE componente_a_db;

-- Eliminar usuario
-- DROP USER 'componente_a'@'localhost';
-- DROP USER 'componente_a'@'%';