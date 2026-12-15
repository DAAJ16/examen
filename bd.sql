-- =====================================================================
-- EXAMEN FINAL LP2 - TEMA 4: CENTRO DE COPIADO, PEDIDOS DE IMPRESIÓN
-- Crea desde cero las 2 tablas del tema, sus restricciones y la semilla.
-- Se puede ejecutar las veces que haga falta: borra y vuelve a crear.
-- =====================================================================
SET client_encoding = 'UTF8';
SET client_min_messages = warning;

BEGIN;

-- Primero se borra la tabla que tiene la FK y luego la tabla relacionada
DROP TABLE IF EXISTS pedido;
DROP TABLE IF EXISTS tipo_trabajo;

-- ---------- Tabla relacionada ----------
CREATE TABLE tipo_trabajo (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre          VARCHAR(80)   NOT NULL,
    precio_unitario NUMERIC(10,2) NOT NULL,
    CONSTRAINT uq_tipo_trabajo_nombre UNIQUE (nombre),
    CONSTRAINT ck_tipo_trabajo_precio CHECK (precio_unitario > 0)
);

-- ---------- Tabla principal ----------
CREATE TABLE pedido (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    codigo          VARCHAR(8)    NOT NULL,
    cliente_nombre  VARCHAR(100)  NOT NULL,
    cantidad        INTEGER       NOT NULL,
    fecha_pedido    DATE          NOT NULL,
    total           NUMERIC(10,2) NOT NULL,
    estado          VARCHAR(10)   NOT NULL DEFAULT 'PENDIENTE',
    tipo_trabajo_id BIGINT        NOT NULL,
    CONSTRAINT uq_pedido_codigo   UNIQUE (codigo),
    CONSTRAINT ck_pedido_codigo   CHECK (codigo ~ '^IMP-[0-9]{4}$'),
    CONSTRAINT ck_pedido_cantidad CHECK (cantidad BETWEEN 1 AND 5000),
    CONSTRAINT ck_pedido_total    CHECK (total >= 0),
    CONSTRAINT ck_pedido_estado   CHECK (estado IN ('PENDIENTE', 'LISTO', 'ENTREGADO')),
    CONSTRAINT fk_pedido_tipo_trabajo
        FOREIGN KEY (tipo_trabajo_id) REFERENCES tipo_trabajo (id)
);

-- PostgreSQL no crea índices para las FK: este acelera el JOIN del listado
CREATE INDEX ix_pedido_tipo_trabajo ON pedido (tipo_trabajo_id);

-- ---------- Semilla: 5 registros por tabla ----------
INSERT INTO tipo_trabajo (nombre, precio_unitario) VALUES
    ('Impresión blanco y negro A4', 0.05),
    ('Impresión a color A4',        0.25),
    ('Anillado plástico',           1.50),
    ('Empastado de tesis',         12.00),
    ('Plano A1',                    3.75);

-- total = cantidad x precio_unitario del tipo de trabajo
INSERT INTO pedido (codigo, cliente_nombre, cantidad, fecha_pedido, total, estado, tipo_trabajo_id) VALUES
    ('IMP-0001', 'María Fernanda Cando',   120, DATE '2026-12-01',  6.00, 'ENTREGADO', 1),
    ('IMP-0002', 'Librería El Estudiante', 300, DATE '2026-12-03', 75.00, 'LISTO',     2),
    ('IMP-0003', 'José Luis Iza',            4, DATE '2026-12-07',  6.00, 'PENDIENTE', 3),
    ('IMP-0004', 'Andrea Paredes',           2, DATE '2026-12-09', 24.00, 'PENDIENTE', 4),
    ('IMP-0005', 'Constructora Pichincha',  10, DATE '2026-12-10', 37.50, 'LISTO',     5);

COMMIT;
