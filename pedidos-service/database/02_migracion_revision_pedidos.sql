-- =====================================================================
-- 02_migracion_revision_pedidos.sql  (EI - nucleo PA4)
-- Agrega la bandera pedido.revisado y la tabla pedido_revision.
--  * revisado inicia en FALSE para todos los pedidos (existentes y nuevos).
--  * pedido_revision.pedido_id es UNICO y tiene FK hacia pedido(id):
--    un pedido solo puede revisarse una vez (segunda barrera ante
--    solicitudes concurrentes, ademas del UPDATE condicional).
-- Reproducible e idempotente en MySQL 8.x (MySQL no soporta
-- "ADD COLUMN IF NOT EXISTS", por eso se consulta information_schema).
-- =====================================================================
USE pedidosdb;

SET @existe_columna := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'pedido'
    AND COLUMN_NAME = 'revisado');

SET @ddl := IF(@existe_columna = 0,
  'ALTER TABLE pedido ADD COLUMN revisado BOOLEAN NOT NULL DEFAULT FALSE',
  'SELECT ''pedido.revisado ya existe'' AS info');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS pedido_revision (
  id              BIGINT       NOT NULL AUTO_INCREMENT,
  pedido_id       BIGINT       NOT NULL,
  observacion     VARCHAR(500) NOT NULL,
  fecha_revision  DATETIME     NOT NULL,
  CONSTRAINT pk_pedido_revision PRIMARY KEY (id),
  CONSTRAINT uk_pedido_revision_pedido UNIQUE (pedido_id),
  CONSTRAINT fk_pedido_revision_pedido FOREIGN KEY (pedido_id)
    REFERENCES pedido (id)
) ENGINE = InnoDB;

-- Verificacion
SELECT COLUMN_NAME, COLUMN_TYPE, IS_NULLABLE, COLUMN_DEFAULT
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'pedido' AND COLUMN_NAME = 'revisado';

SHOW CREATE TABLE pedido_revision;
