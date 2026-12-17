package com.isil.edu.pe.pedidos.reportes.service.revision;

import com.isil.edu.pe.pedidos.reportes.client.PedidosRevisionClient;
import com.isil.edu.pe.pedidos.reportes.client.dto.PedidoRevisionResponse;
import com.isil.edu.pe.pedidos.reportes.exception.EstadoRevisionInvalidoException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
 * Lógica de reportes de revisión. Valida el filtro antes de llamar a Pedidos
 * (falla rápido con 400) y calcula las estadísticas a partir de la lista SIN filtro.
 */
@Service
public class RevisionReporteServiceImpl implements RevisionReporteService {

  private static final Set<String> ESTADOS = Set.of("PENDIENTE", "REVISADO");
  private static final BigDecimal CIEN = BigDecimal.valueOf(100);

  private final PedidosRevisionClient pedidosClient;

  public RevisionReporteServiceImpl(PedidosRevisionClient pedidosClient) {
    this.pedidosClient = pedidosClient;
  }

  @Override
  public List<PedidoRevisionResponse> listarRevisiones(String estado) {
    return pedidosClient.listarRevisiones(normalizar(estado));
  }

  @Override
  public EstadisticasRevision obtenerEstadisticas() {
    List<PedidoRevisionResponse> todos = pedidosClient.listarRevisiones(null);
    long total = todos.size();
    long revisados = todos.stream().filter(PedidoRevisionResponse::revisado).count();
    long pendientes = total - revisados;
    BigDecimal porcentaje = total == 0
        ? BigDecimal.ZERO
        : BigDecimal.valueOf(revisados).multiply(CIEN)
            .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
    return new EstadisticasRevision(total, revisados, pendientes, porcentaje);
  }

  private static String normalizar(String estado) {
    if (estado == null || estado.isBlank()) {
      return null;
    }
    String valor = estado.trim().toUpperCase(Locale.ROOT);
    if (!ESTADOS.contains(valor)) {
      throw new EstadoRevisionInvalidoException(
          "Estado inválido: use PENDIENTE, REVISADO o no envíe el parámetro estado.");
    }
    return valor;
  }
}
