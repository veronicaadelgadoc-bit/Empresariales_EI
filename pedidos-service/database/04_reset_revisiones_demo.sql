-- =====================================================================
-- 04_reset_revisiones_demo.sql
-- Deja todos los pedidos como PENDIENTES para repetir la demostracion
-- (datos de prueba, nunca usar con datos de produccion).
-- No modifica stock: el stock pertenece a Inventario (SQL Server).
-- =====================================================================
USE pedidosdb;

START TRANSACTION;
DELETE FROM pedido_revision;
UPDATE pedido SET revisado = FALSE;
COMMIT;

SELECT p.id, p.cliente, p.producto_codigo, p.total, p.revisado,
       r.observacion, r.fecha_revision
FROM pedido p
LEFT JOIN pedido_revision r ON r.pedido_id = p.id
ORDER BY p.id DESC;
