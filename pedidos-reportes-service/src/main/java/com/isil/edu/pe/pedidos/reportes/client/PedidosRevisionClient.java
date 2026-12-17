package com.isil.edu.pe.pedidos.reportes.client;

import com.isil.edu.pe.pedidos.reportes.client.dto.PedidoRevisionResponse;
import java.util.List;

/** Puerto de integración con la API de revisiones de pedidos-service (propietario de los datos). */
public interface PedidosRevisionClient {

  /**
   * @param estado {@code PENDIENTE}, {@code REVISADO} o {@code null} para todos
   * @throws com.isil.edu.pe.pedidos.reportes.exception.EstadoRevisionInvalidoException si Pedidos responde 400
   * @throws com.isil.edu.pe.pedidos.reportes.exception.PedidosNoDisponibleException si Pedidos no responde o falla
   */
  List<PedidoRevisionResponse> listarRevisiones(String estado);
}
