-- =====================================================================
-- Servicio Técnico PrintFix - Base de datos (MySQL 8 / MariaDB de XAMPP)
--
-- Crea DESDE CERO la base de datos printfix, sus tablas y datos de
-- ejemplo. Puedes ejecutarlo las veces que quieras: siempre deja todo
-- limpio y listo.
--
-- XAMPP / phpMyAdmin: pestaña "Importar" (sin seleccionar ninguna base)
--                     -> elegir este archivo -> Importar.
-- MySQL Workbench:    File > Open SQL Script -> rayo (Execute).
-- =====================================================================

SET NAMES utf8mb4;

DROP DATABASE IF EXISTS printfix;
CREATE DATABASE printfix CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE printfix;

-- Catálogo de tipos de servicio
CREATE TABLE tipo_servicio (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_servicio PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_servicio_descripcion UNIQUE (descripcion)
) ENGINE = InnoDB;

-- Órdenes de servicio.
-- tipo_impresora y limpieza_cabezal se usan solo para Mantención;
-- repuesto_original se usa solo para Reparación.
CREATE TABLE orden (
    id                 INT           NOT NULL AUTO_INCREMENT,
    id_tipo            INT           NOT NULL,
    nombre_cliente     VARCHAR(80)   NOT NULL,
    descripcion_falla  VARCHAR(200)  NOT NULL,
    dias_entrega       INT           NOT NULL,
    tipo_impresora     VARCHAR(30)   NULL,
    limpieza_cabezal   BOOLEAN       NULL,
    repuesto_original  BOOLEAN       NULL,
    CONSTRAINT pk_orden PRIMARY KEY (id),
    CONSTRAINT fk_orden_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_servicio (id_tipo),
    CONSTRAINT ck_orden_dias_entrega CHECK (dias_entrega > 0)
) ENGINE = InnoDB;

-- Tipos (obligatorios: sin estas dos filas no se puede registrar nada)
INSERT INTO tipo_servicio (id_tipo, descripcion) VALUES (1, 'Mantención');
INSERT INTO tipo_servicio (id_tipo, descripcion) VALUES (2, 'Reparación');

-- Datos de ejemplo
INSERT INTO orden (id_tipo, nombre_cliente, descripcion_falla, dias_entrega, tipo_impresora, limpieza_cabezal)
VALUES (1, 'Daniela Rojas', 'Imprime con manchas y rayas', 3, 'Tinta', TRUE);

INSERT INTO orden (id_tipo, nombre_cliente, descripcion_falla, dias_entrega, tipo_impresora, limpieza_cabezal)
VALUES (1, 'Pedro Soto', 'Mantención preventiva anual', 5, 'Láser', FALSE);

INSERT INTO orden (id_tipo, nombre_cliente, descripcion_falla, dias_entrega, tipo_impresora, limpieza_cabezal)
VALUES (1, 'Comercial Andes Ltda.', 'Atasco frecuente de papel', 7, 'Multifuncional', TRUE);

INSERT INTO orden (id_tipo, nombre_cliente, descripcion_falla, dias_entrega, repuesto_original)
VALUES (2, 'Camila Muñoz', 'No enciende, posible fuente quemada', 10, TRUE);

INSERT INTO orden (id_tipo, nombre_cliente, descripcion_falla, dias_entrega, repuesto_original)
VALUES (2, 'Jorge Fernández', 'Rodillo de arrastre roto', 4, FALSE);

-- Verificación: debe mostrar 5 órdenes
SELECT o.id, t.descripcion AS tipo_servicio, o.nombre_cliente, o.descripcion_falla, o.dias_entrega
FROM orden o JOIN tipo_servicio t ON t.id_tipo = o.id_tipo
ORDER BY o.id;
