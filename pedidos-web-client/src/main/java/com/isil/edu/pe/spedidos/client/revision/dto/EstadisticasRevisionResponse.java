package com.isil.edu.pe.spedidos.client.revision.dto;

import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Resumen de {@code GET /api/v1/reportes/estadisticas/revisiones} (Gateway). */
@Getter
@Setter
@NoArgsConstructor
public class EstadisticasRevisionResponse {
  private long totalPedidos;
  private long totalRevisados;
  private long totalPendientes;
  private BigDecimal porcentajeRevisado;
}
