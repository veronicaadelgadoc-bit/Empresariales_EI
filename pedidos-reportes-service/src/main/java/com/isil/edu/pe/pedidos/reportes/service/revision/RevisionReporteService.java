package com.isil.edu.pe.pedidos.reportes.service.revision;

import com.isil.edu.pe.pedidos.reportes.client.dto.PedidoRevisionResponse;
import java.util.List;

/** Consultas de supervisión de revisiones (sin acceso directo a las tablas de revisión). */
public interface RevisionReporteService {

  List<PedidoRevisionResponse> listarRevisiones(String estado);

  EstadisticasRevision obtenerEstadisticas();
}
