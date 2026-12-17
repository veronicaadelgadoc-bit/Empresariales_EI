package com.isil.edu.pe.spedidos.client.revision.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Fila de supervisión recibida de {@code GET /api/v1/reportes/revisiones} (Gateway).
 * JavaBean con getters (Lombok) para su uso desde JSP/EL.
 */
@Getter
@Setter
@NoArgsConstructor
public class RevisionPedidoResponse {
  private Long pedidoId;
  private String cliente;
  private String productoCodigo;
  private BigDecimal total;
  private boolean revisado;
  private String observacion;
  private LocalDateTime fechaRevision;
}
