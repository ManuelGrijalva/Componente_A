-- Script de inicialización para Railway PostgreSQL (Componente A)
-- Crear las tablas si no existen

-- Tabla Proyectos
CREATE TABLE IF NOT EXISTS proyectos (
    id BIGSERIAL PRIMARY KEY,
    codigo_proyecto VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    descripcion TEXT,
    estado VARCHAR(20) NOT NULL DEFAULT 'PLANIFICACION',
    prioridad VARCHAR(20) NOT NULL DEFAULT 'MEDIA',
    fecha_inicio DATE,
    fecha_fin DATE,
    presupuesto_total DECIMAL(12,2) DEFAULT 0.00,
    presupuesto_gastado DECIMAL(12,2) DEFAULT 0.00,
    presupuesto_disponible DECIMAL(12,2) DEFAULT 0.00,
    cliente_responsable VARCHAR(150),
    email_responsable VARCHAR(150),
    telefono_responsable VARCHAR(15),
    ubicacion VARCHAR(200),
    observaciones TEXT,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabla Recursos
CREATE TABLE IF NOT EXISTS recursos (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    descripcion TEXT,
    tipo_recurso VARCHAR(50) NOT NULL,
    cantidad INTEGER NOT NULL DEFAULT 0,
    cantidad_utilizada INTEGER DEFAULT 0,
    cantidad_disponible INTEGER DEFAULT 0,
    unidad_medida VARCHAR(20),
    costo_unitario DECIMAL(10,2) DEFAULT 0.00,
    costo_total DECIMAL(12,2) DEFAULT 0.00,
    proveedor VARCHAR(100),
    estado VARCHAR(20) NOT NULL DEFAULT 'DISPONIBLE',
    proyecto_id BIGINT REFERENCES proyectos(id) ON DELETE SET NULL,
    fecha_asignacion TIMESTAMP,
    observaciones TEXT,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabla Clientes
CREATE TABLE IF NOT EXISTS clientes (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    empresa VARCHAR(100),
    email VARCHAR(150) UNIQUE,
    telefono VARCHAR(15),
    direccion VARCHAR(200),
    ciudad VARCHAR(50),
    codigo_postal VARCHAR(10),
    tipo_cliente VARCHAR(20) DEFAULT 'REGULAR',
    activo BOOLEAN DEFAULT TRUE,
    notas TEXT,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabla Pedidos
CREATE TABLE IF NOT EXISTS pedidos (
    id BIGSERIAL PRIMARY KEY,
    numero_pedido VARCHAR(20) NOT NULL UNIQUE,
    cliente_id BIGINT REFERENCES clientes(id) ON DELETE CASCADE,
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    fecha_pedido TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_entrega_estimada DATE,
    total DECIMAL(12,2) DEFAULT 0.00,
    observaciones TEXT,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Índices para mejorar rendimiento
CREATE INDEX IF NOT EXISTS idx_proyectos_codigo ON proyectos(codigo_proyecto);
CREATE INDEX IF NOT EXISTS idx_proyectos_estado ON proyectos(estado);
CREATE INDEX IF NOT EXISTS idx_recursos_proyecto ON recursos(proyecto_id);
CREATE INDEX IF NOT EXISTS idx_recursos_tipo ON recursos(tipo_recurso);
CREATE INDEX IF NOT EXISTS idx_clientes_email ON clientes(email);
CREATE INDEX IF NOT EXISTS idx_pedidos_numero ON pedidos(numero_pedido);
CREATE INDEX IF NOT EXISTS idx_pedidos_cliente ON pedidos(cliente_id);

-- Insertar datos de prueba si no existen
INSERT INTO proyectos (codigo_proyecto, nombre, descripcion, estado, prioridad, presupuesto_total, cliente_responsable, email_responsable)
SELECT 'PROJ-001', 'Sistema de Gestión Logística', 'Desarrollo de sistema integral de logística', 'EN_CURSO', 'ALTA', 150000.00, 'Juan Pérez', 'juan.perez@empresa.com'
WHERE NOT EXISTS (SELECT 1 FROM proyectos WHERE codigo_proyecto = 'PROJ-001');

INSERT INTO proyectos (codigo_proyecto, nombre, descripcion, estado, prioridad, presupuesto_total, cliente_responsable, email_responsable)
SELECT 'PROJ-002', 'Modernización de Almacén', 'Actualización de sistemas de almacenamiento', 'PLANIFICACION', 'MEDIA', 80000.00, 'María García', 'maria.garcia@empresa.com'
WHERE NOT EXISTS (SELECT 1 FROM proyectos WHERE codigo_proyecto = 'PROJ-002');
