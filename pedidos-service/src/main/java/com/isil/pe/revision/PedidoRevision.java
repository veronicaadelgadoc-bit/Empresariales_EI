package com.isil.pe.revision;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Proyección de lectura: pedido + su revisión (si existe).
 * {@code observacion} y {@code fechaRevision} son {@code null} cuando el pedido está pendiente.
 */
public record PedidoRevision(long pedidoId, String cliente, String productoCodigo, BigDecimal total,
                             boolean revisado, String observacion, LocalDateTime fechaRevision) {
}
