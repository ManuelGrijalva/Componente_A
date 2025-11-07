-- =========================================
-- COMPONENTE A - POSTGRESQL
-- TABLAS: proyectos, recursos
-- =========================================

-- Eliminar tablas existentes si existen
DROP TABLE IF EXISTS recursos;
DROP TABLE IF EXISTS proyectos;

-- TABLA: proyectos
CREATE TABLE proyectos (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    codigo_proyecto VARCHAR(50) UNIQUE NOT NULL,
    descripcion TEXT,
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE,
    presupuesto_total DECIMAL(15,2) NOT NULL,
    presupuesto_gastado DECIMAL(15,2) DEFAULT 0.00,
    presupuesto_disponible DECIMAL(15,2),
    estado VARCHAR(20) DEFAULT 'PLANIFICACION' CHECK (estado IN ('PLANIFICACION', 'EN_CURSO', 'EN_PAUSA', 'COMPLETADO', 'CANCELADO', 'REVISION')),
    prioridad VARCHAR(20) DEFAULT 'MEDIA' CHECK (prioridad IN ('BAJA', 'MEDIA', 'ALTA', 'CRITICA')),
    cliente_responsable VARCHAR(255) NOT NULL,
    email_responsable VARCHAR(100),
    telefono_responsable VARCHAR(20),
    ubicacion VARCHAR(255),
    observaciones TEXT,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- TABLA: recursos
CREATE TABLE recursos (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    descripcion TEXT,
    tipo_recurso VARCHAR(20) DEFAULT 'MATERIAL' CHECK (tipo_recurso IN ('MATERIAL', 'EQUIPO', 'HERRAMIENTA', 'PERSONAL', 'SERVICIO', 'SOFTWARE', 'OTRO')),
    costo_unitario DECIMAL(10,2) NOT NULL,
    cantidad INTEGER NOT NULL,
    cantidad_utilizada INTEGER DEFAULT 0,
    cantidad_disponible INTEGER,
    costo_total DECIMAL(15,2),
    proyecto_id BIGINT NOT NULL,
    fecha_asignacion TIMESTAMP NOT NULL,
    estado VARCHAR(20) DEFAULT 'DISPONIBLE' CHECK (estado IN ('DISPONIBLE', 'EN_USO', 'MANTENIMIENTO', 'AGOTADO', 'INACTIVO')),
    proveedor VARCHAR(255),
    unidad_medida VARCHAR(50),
    observaciones TEXT,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (proyecto_id) REFERENCES proyectos(id) ON DELETE CASCADE
);

-- Triggers para actualizar fecha_actualizacion
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.fecha_actualizacion = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_proyectos_updated_at BEFORE UPDATE ON proyectos FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_recursos_updated_at BEFORE UPDATE ON recursos FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Trigger para calcular presupuesto_disponible
CREATE OR REPLACE FUNCTION calculate_presupuesto_disponible()
RETURNS TRIGGER AS $$
BEGIN
    NEW.presupuesto_disponible = NEW.presupuesto_total - COALESCE(NEW.presupuesto_gastado, 0);
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER calculate_proyecto_presupuesto BEFORE INSERT OR UPDATE ON proyectos FOR EACH ROW EXECUTE FUNCTION calculate_presupuesto_disponible();

-- Trigger para calcular cantidad_disponible y costo_total en recursos
CREATE OR REPLACE FUNCTION calculate_recurso_values()
RETURNS TRIGGER AS $$
BEGIN
    NEW.cantidad_disponible = NEW.cantidad - COALESCE(NEW.cantidad_utilizada, 0);
    NEW.costo_total = NEW.cantidad * NEW.costo_unitario;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER calculate_recurso_values_trigger BEFORE INSERT OR UPDATE ON recursos FOR EACH ROW EXECUTE FUNCTION calculate_recurso_values();

-- DATOS DE PRUEBA
INSERT INTO proyectos (nombre, codigo_proyecto, descripcion, fecha_inicio, fecha_fin, presupuesto_total, cliente_responsable, email_responsable, prioridad, ubicacion) VALUES
('Sistema ERP Empresarial 2024', 'ERP-001234', 'Implementación completa de sistema ERP para gestión empresarial integral', '2024-01-15', '2024-12-31', 75000.00, 'Ana García Martínez', 'ana.garcia@empresa.com', 'ALTA', 'Oficina Central - Torre A'),
('Plataforma de Gestión Logística', 'LOG-005678', 'Desarrollo de plataforma para optimización de procesos logísticos', '2024-02-01', '2024-08-30', 45000.00, 'Carlos Mendoza Silva', 'carlos.mendoza@empresa.com', 'MEDIA', 'Centro de Distribución Norte'),
('Portal de Servicios Corporativos', 'PSC-009876', 'Creación de portal web para servicios internos corporativos', '2024-03-10', '2024-09-15', 32000.00, 'María López Rodríguez', 'maria.lopez@empresa.com', 'CRITICA', 'Sede Principal'),
('Sistema de Monitoreo IoT', 'IOT-112233', 'Implementación de sensores y dashboard para monitoreo en tiempo real', '2024-01-20', '2024-07-20', 58000.00, 'Jorge Ramírez Cruz', 'jorge.ramirez@empresa.com', 'ALTA', 'Planta Industrial'),
('Migración a la Nube AWS', 'AWS-445566', 'Migración completa de infraestructura on-premise a AWS Cloud', '2024-04-01', '2024-11-30', 85000.00, 'Patricia Fernández Luna', 'patricia.fernandez@empresa.com', 'CRITICA', 'Data Center Virtual');

INSERT INTO recursos (nombre, descripcion, tipo_recurso, costo_unitario, cantidad, proyecto_id, fecha_asignacion, estado, proveedor, unidad_medida, observaciones) VALUES
('Desarrollador Senior Java/Spring', 'Especialista en desarrollo backend con Spring Boot y microservicios', 'PERSONAL', 120.00, 160, 1, '2024-01-15 09:00:00', 'EN_USO', 'TechCorp Solutions', 'horas', 'Experiencia mínima 5 años'),
('Servidor Dell PowerEdge R740', 'Servidor de producción para base de datos y aplicaciones críticas', 'EQUIPO', 8500.00, 2, 1, '2024-01-20 10:00:00', 'DISPONIBLE', 'Dell Technologies', 'unidades', 'Incluye garantía extendida 3 años'),
('Licencia Oracle Database Enterprise', 'Base de datos empresarial para aplicaciones críticas', 'SOFTWARE', 15000.00, 1, 1, '2024-02-01 14:00:00', 'DISPONIBLE', 'Oracle Corporation', 'licencias', 'Renovación anual requerida'),
('Analista de Sistemas Senior', 'Especialista en análisis y diseño de sistemas empresariales', 'PERSONAL', 95.00, 200, 2, '2024-02-01 08:00:00', 'EN_USO', 'Consultora Sistemas Pro', 'horas', 'Certificación en metodologías ágiles'),
('Equipos de Networking Cisco', 'Switches y routers para infraestructura de red empresarial', 'EQUIPO', 3200.00, 5, 2, '2024-02-15 11:00:00', 'EN_USO', 'Cisco Systems', 'unidades', 'Configuración avanzada incluida'),
('Arquitecto de Software', 'Líder técnico para diseño de arquitectura de aplicaciones', 'PERSONAL', 150.00, 120, 3, '2024-03-10 09:00:00', 'DISPONIBLE', 'Architecture Experts Ltd', 'horas', 'Experiencia en microservicios y cloud'),
('Sensores IoT Industriales', 'Sensores de temperatura, humedad y presión para monitoreo', 'EQUIPO', 450.00, 25, 4, '2024-01-25 13:00:00', 'EN_USO', 'IoT Solutions Inc', 'unidades', 'Protocolo LoRaWAN compatible'),
('Licencias Microsoft Azure', 'Servicios de nube para desarrollo y producción', 'SOFTWARE', 2500.00, 12, 5, '2024-04-01 10:00:00', 'DISPONIBLE', 'Microsoft Corporation', 'meses', 'Plan Premium con soporte 24/7'),
('Especialista DevOps', 'Ingeniero para automatización y despliegue continuo', 'PERSONAL', 110.00, 180, 5, '2024-04-05 08:30:00', 'EN_USO', 'DevOps Masters', 'horas', 'Certificación AWS y Docker'),
('Cables de Fibra Óptica', 'Cableado de alta velocidad para conectividad empresarial', 'MATERIAL', 25.00, 500, 2, '2024-02-20 15:00:00', 'DISPONIBLE', 'FiberTech Solutions', 'metros', 'Cat 6A certificado para 10Gbps');

-- Índices para optimización
CREATE INDEX idx_proyectos_estado ON proyectos(estado);
CREATE INDEX idx_proyectos_prioridad ON proyectos(prioridad);
CREATE INDEX idx_proyectos_fecha_inicio ON proyectos(fecha_inicio);
CREATE INDEX idx_recursos_proyecto_id ON recursos(proyecto_id);
CREATE INDEX idx_recursos_estado ON recursos(estado);
CREATE INDEX idx_recursos_tipo ON recursos(tipo_recurso);

-- Comentarios para documentación
COMMENT ON TABLE proyectos IS 'Tabla principal de proyectos empresariales del sistema';
COMMENT ON TABLE recursos IS 'Tabla de recursos asignados a proyectos (personal, equipos, materiales, etc.)';
COMMENT ON COLUMN proyectos.presupuesto_disponible IS 'Calculado automáticamente: presupuesto_total - presupuesto_gastado';
COMMENT ON COLUMN recursos.cantidad_disponible IS 'Calculado automáticamente: cantidad - cantidad_utilizada';
COMMENT ON COLUMN recursos.costo_total IS 'Calculado automáticamente: cantidad * costo_unitario';
