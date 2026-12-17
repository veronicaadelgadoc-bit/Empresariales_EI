-- =====================================================================
-- 05_consultas_verificacion.sql  (evidencias C1, C2, C3, C6)
-- Reemplazar :id por el ID del pedido evaluado.
-- =====================================================================
USE pedidosdb;

-- C1: pedido persistido (ID y total)
SELECT id, cliente, producto_codigo, cantidad, precio_unitario, total, revisado, fecha
FROM pedido WHERE id = :id;

-- C2 / C3: bandera y fila unica de revision
SELECT p.id, p.revisado, COUNT(r.id) AS filas_revision, MAX(r.observacion) AS observacion
FROM pedido p LEFT JOIN pedido_revision r ON r.pedido_id = p.id
WHERE p.id = :id
GROUP BY p.id, p.revisado;

-- Consistencia global: bandera = existencia de fila de revision
SELECT p.id, p.revisado, r.id AS revision_id
FROM pedido p LEFT JOIN pedido_revision r ON r.pedido_id = p.id
WHERE (p.revisado = TRUE AND r.id IS NULL) OR (p.revisado = FALSE AND r.id IS NOT NULL);
