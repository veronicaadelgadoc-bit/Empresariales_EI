package com.isil.edu.pe.spedidos.client.revision;

import com.isil.edu.pe.spedidos.client.revision.dto.EstadisticasRevisionResponse;
import com.isil.edu.pe.spedidos.client.revision.dto.RevisionPedidoResponse;
import com.isil.edu.pe.spedidos.client.revision.dto.RevisionResponse;
import java.util.List;

/** Operaciones de supervisión. Todas las llamadas pasan por el API Gateway (18080). */
public interface RevisionClient {

  List<RevisionPedidoResponse> listarRevisiones(String estado);

  EstadisticasRevisionResponse obtenerEstadisticas();

  RevisionResponse revisar(long pedidoId, String observacion);
}
