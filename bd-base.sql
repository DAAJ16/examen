-- =====================================================================
-- PROYECTO BASE: usuarios para el login (no es parte de las 2 tablas del tema)
-- Las claves se guardan como hash BCrypt, nunca en texto plano.
-- =====================================================================
SET client_encoding = 'UTF8';
SET client_min_messages = warning;

DROP TABLE IF EXISTS usuario;

CREATE TABLE usuario (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    usuario    VARCHAR(40)  NOT NULL CONSTRAINT uq_usuario_usuario UNIQUE,
    nombre     VARCHAR(100) NOT NULL,
    clave_hash VARCHAR(100) NOT NULL,
    rol        VARCHAR(20)  NOT NULL,
    CONSTRAINT ck_usuario_rol CHECK (rol IN ('ADMINISTRADOR', 'OPERADOR'))
);

INSERT INTO usuario (usuario, nombre, clave_hash, rol) VALUES
    ('admin',    'Administrador del local', '$2a$10$CbiiVmTl0G2GO086QXoJ3eDJHdXDbSMX0dr6VmdAFlNXObQMqYD9.', 'ADMINISTRADOR'),
    ('operador', 'Operador de mostrador',   '$2a$10$3hZTd.lzaRrmlGRDHrurQu4DfMPLtK9mnhfIevxp9nITEkNl8QTB6', 'OPERADOR');
