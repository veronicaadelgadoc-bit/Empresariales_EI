package com.isil.edu.pe.pedidos.reportes.controller.dto;

import com.isil.edu.pe.pedidos.reportes.client.dto.PedidoRevisionResponse;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Misma estructura que el contrato de Pedidos, publicada por Reportes mediante Gateway. */
public record RevisionReporteDto(
    Long pedidoId,
    String cliente,
    String productoCodigo,
    BigDecimal total,
    boolean revisado,
    String observacion,
    LocalDateTime fechaRevision
) {
  public static RevisionReporteDto from(PedidoRevisionResponse r) {
    return new RevisionReporteDto(r.pedidoId(), r.cliente(), r.productoCodigo(), r.total(),
        r.revisado(), r.observacion(), r.fechaRevision());
  }
}
