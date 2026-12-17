package com.isil.edu.pe.pedidos.reportes.controller.dto;

import com.isil.edu.pe.pedidos.reportes.service.revision.EstadisticasRevision;
import java.math.BigDecimal;

public record EstadisticasRevisionDto(long totalPedidos, long totalRevisados, long totalPendientes,
                                      BigDecimal porcentajeRevisado) {

  public static EstadisticasRevisionDto from(EstadisticasRevision e) {
    return new EstadisticasRevisionDto(e.totalPedidos(), e.totalRevisados(), e.totalPendientes(),
        e.porcentajeRevisado());
  }
}
