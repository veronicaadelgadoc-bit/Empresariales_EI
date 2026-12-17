package com.isil.pe.controller.dto;

import com.isil.pe.revision.PedidoRevision;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Elemento de {@code GET /api/v1/pedidos/revisiones}. Contrato consumido por pedidos-reportes-service. */
public record PedidoRevisionDto(long pedidoId, String cliente, String productoCodigo, BigDecimal total,
                                boolean revisado, String observacion, LocalDateTime fechaRevision) {

  public static PedidoRevisionDto from(PedidoRevision p) {
    return new PedidoRevisionDto(p.pedidoId(), p.cliente(), p.productoCodigo(), p.total(),
        p.revisado(), p.observacion(), p.fechaRevision());
  }
}
