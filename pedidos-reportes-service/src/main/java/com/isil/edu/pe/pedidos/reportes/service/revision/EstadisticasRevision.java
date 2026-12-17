package com.isil.edu.pe.pedidos.reportes.service.revision;

import java.math.BigDecimal;

/** Resumen de revisiones calculado a partir de la API de Pedidos. */
public record EstadisticasRevision(long totalPedidos, long totalRevisados, long totalPendientes,
                                   BigDecimal porcentajeRevisado) {
}
