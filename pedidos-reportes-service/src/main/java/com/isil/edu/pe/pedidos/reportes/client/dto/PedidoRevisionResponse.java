package com.isil.edu.pe.pedidos.reportes.client.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO local del contrato {@code GET /api/v1/pedidos/revisiones} de pedidos-service.
 * Es una copia del contrato JSON, no una entidad compartida entre proyectos.
 */
public record PedidoRevisionResponse(
    Long pedidoId,
    String cliente,
    String productoCodigo,
    BigDecimal total,
    boolean revisado,
    String observacion,
    LocalDateTime fechaRevision
) { }
