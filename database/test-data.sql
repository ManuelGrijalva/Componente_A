-- =====================================================
-- DATOS DE PRUEBA PARA TESTING
-- Componente A - Sistema de Clientes y Pedidos
-- =====================================================

-- Usar la base de datos
USE componente_a_db;

-- =====================================================
-- INSERTAR CLIENTES DE PRUEBA
-- =====================================================

INSERT INTO clientes (codigo, nombre, apellido, email, telefono, direccion, ciudad, pais, codigo_postal, activo, fecha_creacion) VALUES
('CLI-001', 'Juan Carlos', 'Pérez García', 'juan.perez@logistica.com', '+34-600-123-456', 'Av. de la Constitución 123, 4º B', 'Madrid', 'España', '28001', TRUE, NOW()),
('CLI-002', 'María Elena', 'González López', 'maria.gonzalez@comercial.es', '+34-610-234-567', 'Calle Gran Vía 456, 2º A', 'Barcelona', 'España', '08001', TRUE, NOW()),
('CLI-003', 'Carlos Antonio', 'Rodríguez Martín', 'carlos.rodriguez@empresa.net', '+34-620-345-678', 'Plaza de España 789, 1º C', 'Valencia', 'España', '46001', TRUE, NOW()),
('CLI-004', 'Ana Isabel', 'Fernández Ruiz', 'ana.fernandez@negocio.org', '+34-630-456-789', 'Paseo de Gracia 321, 3º D', 'Sevilla', 'España', '41001', TRUE, NOW()),
('CLI-005', 'Roberto Miguel', 'Sánchez Torres', 'roberto.sanchez@industria.com', '+34-640-567-890', 'Av. Diagonal 654, 5º A', 'Bilbao', 'España', '48001', FALSE, NOW()),
('CLI-006', 'Laura Patricia', 'Jiménez Moreno', 'laura.jimenez@servicios.es', '+34-650-678-901', 'Calle Alcalá 987, 6º B', 'Zaragoza', 'España', '50001', TRUE, NOW()),
('CLI-007', 'David Fernando', 'Morales Castro', 'david.morales@tecnologia.net', '+34-660-789-012', 'Av. Libertad 147, 2º C', 'Málaga', 'España', '29001', TRUE, NOW()),
('CLI-008', 'Carmen Rosa', 'Herrera Vega', 'carmen.herrera@soluciones.org', '+34-670-890-123', 'Plaza Mayor 258, 4º A', 'Murcia', 'España', '30001', TRUE, NOW()),
('CLI-009', 'Javier Luis', 'Vargas Delgado', 'javier.vargas@desarrollo.com', '+34-680-901-234', 'Calle Serrano 369, 1º D', 'Palma', 'España', '07001', TRUE, NOW()),
('CLI-010', 'Sofía Mercedes', 'Mendoza Aguilar', 'sofia.mendoza@innovacion.es', '+34-690-012-345', 'Av. América 741, 3º B', 'Las Palmas', 'España', '35001', TRUE, NOW());

-- =====================================================
-- INSERTAR PEDIDOS DE PRUEBA
-- =====================================================

INSERT INTO pedidos (codigo, cliente_id, descripcion, cantidad, precio_unitario, precio_base, descuento, precio_total, estado, observaciones, fecha_entrega_estimada, fecha_creacion) VALUES

-- Pedidos para Cliente 1 (Juan Carlos Pérez)
('PED-001', 1, 'Equipos de computación para oficina central', 5.00, 899.99, 4499.95, 10.00, 4049.96, 'PENDIENTE', 'Entrega en horario de oficina', DATE_ADD(NOW(), INTERVAL 7 DAY), NOW()),
('PED-002', 1, 'Suministros de papelería y material de oficina', 50.00, 12.75, 637.50, 5.00, 605.63, 'PROCESANDO', 'Pedido mensual recurrente', DATE_ADD(NOW(), INTERVAL 3 DAY), NOW()),

-- Pedidos para Cliente 2 (María Elena González)
('PED-003', 2, 'Software de gestión empresarial', 3.00, 1500.00, 4500.00, 15.00, 3825.00, 'ENVIADO', 'Licencias corporativas', DATE_ADD(NOW(), INTERVAL 1 DAY), NOW()),
('PED-004', 2, 'Equipos de telecomunicaciones', 2.00, 2250.75, 4501.50, 8.00, 4141.38, 'ENTREGADO', 'Cliente VIP - entrega prioritaria', NOW(), DATE_SUB(NOW(), INTERVAL 2 DAY)),

-- Pedidos para Cliente 3 (Carlos Antonio Rodríguez)
('PED-005', 3, 'Mobiliario de oficina ergonómico', 8.00, 320.50, 2564.00, 12.00, 2256.32, 'PENDIENTE', 'Montaje incluido', DATE_ADD(NOW(), INTERVAL 10 DAY), NOW()),
('PED-006', 3, 'Sistema de seguridad y cámaras', 1.00, 3500.00, 3500.00, 0.00, 3500.00, 'PROCESANDO', 'Instalación programada', DATE_ADD(NOW(), INTERVAL 14 DAY), NOW()),

-- Pedidos para Cliente 4 (Ana Isabel Fernández)
('PED-007', 4, 'Productos de limpieza industrial', 25.00, 45.80, 1145.00, 20.00, 916.00, 'ENVIADO', 'Productos biodegradables', DATE_ADD(NOW(), INTERVAL 2 DAY), NOW()),
('PED-008', 4, 'Equipos de protección personal', 100.00, 18.90, 1890.00, 7.00, 1757.70, 'CANCELADO', 'Cambio en especificaciones', NULL, DATE_SUB(NOW(), INTERVAL 1 DAY)),

-- Pedidos para Cliente 6 (Laura Patricia Jiménez)
('PED-009', 6, 'Herramientas y equipos de taller', 15.00, 156.25, 2343.75, 6.00, 2203.13, 'ENTREGADO', 'Garantía extendida incluida', NOW(), DATE_SUB(NOW(), INTERVAL 5 DAY)),
('PED-010', 6, 'Material eléctrico y componentes', 200.00, 8.75, 1750.00, 3.00, 1697.50, 'PENDIENTE', 'Entrega en almacén principal', DATE_ADD(NOW(), INTERVAL 5 DAY), NOW()),

-- Pedidos para Cliente 7 (David Fernando Morales)
('PED-011', 7, 'Servidores y equipos de red', 2.00, 4200.00, 8400.00, 18.00, 6888.00, 'PROCESANDO', 'Configuración previa requerida', DATE_ADD(NOW(), INTERVAL 21 DAY), NOW()),
('PED-012', 7, 'Licencias de software especializado', 10.00, 750.00, 7500.00, 25.00, 5625.00, 'PENDIENTE', 'Renovación anual', DATE_ADD(NOW(), INTERVAL 30 DAY), NOW()),

-- Pedidos para Cliente 8 (Carmen Rosa Herrera)
('PED-013', 8, 'Material médico y sanitario', 30.00, 89.90, 2697.00, 15.00, 2292.45, 'ENVIADO', 'Certificación CE requerida', DATE_ADD(NOW(), INTERVAL 4 DAY), NOW()),
('PED-014', 8, 'Equipos de laboratorio', 3.00, 2800.00, 8400.00, 10.00, 7560.00, 'ENTREGADO', 'Calibración incluida', NOW(), DATE_SUB(NOW(), INTERVAL 7 DAY)),

-- Pedidos para Cliente 9 (Javier Luis Vargas)
('PED-015', 9, 'Vehículos de transporte ligero', 1.00, 15500.00, 15500.00, 5.00, 14725.00, 'PROCESANDO', 'Financiación aprobada', DATE_ADD(NOW(), INTERVAL 45 DAY), NOW()),

-- Pedidos para Cliente 10 (Sofía Mercedes Mendoza)
('PED-016', 10, 'Equipos de energía renovable', 4.00, 3250.00, 13000.00, 20.00, 10400.00, 'PENDIENTE', 'Instalación y puesta en marcha', DATE_ADD(NOW(), INTERVAL 60 DAY), NOW()),
('PED-017', 10, 'Sistemas de automatización', 6.00, 1850.50, 11103.00, 12.00, 9770.64, 'PROCESANDO', 'Integración con sistemas existentes', DATE_ADD(NOW(), INTERVAL 28 DAY), NOW());

-- =====================================================
-- VERIFICACIÓN DE DATOS INSERTADOS
-- =====================================================

-- Contar registros insertados
SELECT 'CLIENTES' as TABLA, COUNT(*) as TOTAL FROM clientes
UNION ALL
SELECT 'PEDIDOS' as TABLA, COUNT(*) as TOTAL FROM pedidos;

-- Resumen por estado de pedidos
SELECT estado, COUNT(*) as cantidad, 
       SUM(precio_total) as total_ventas,
       AVG(precio_total) as promedio_venta
FROM pedidos 
GROUP BY estado 
ORDER BY cantidad DESC;

-- Clientes con más pedidos
SELECT c.codigo, c.nombre, c.apellido, COUNT(p.id) as total_pedidos,
       SUM(p.precio_total) as valor_total
FROM clientes c
LEFT JOIN pedidos p ON c.id = p.cliente_id
GROUP BY c.id, c.codigo, c.nombre, c.apellido
ORDER BY total_pedidos DESC;

-- =====================================================
-- COMANDOS DE LIMPIEZA (SI ES NECESARIO)
-- =====================================================

-- Eliminar todos los datos de prueba
-- DELETE FROM pedidos;
-- DELETE FROM clientes;
-- ALTER TABLE clientes AUTO_INCREMENT = 1;
-- ALTER TABLE pedidos AUTO_INCREMENT = 1;