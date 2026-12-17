package com.isil.edu.pe.pedidos.reportes.controller;

import com.isil.edu.pe.pedidos.reportes.controller.dto.EstadisticasRevisionDto;
import com.isil.edu.pe.pedidos.reportes.controller.dto.RevisionReporteDto;
import com.isil.edu.pe.pedidos.reportes.service.revision.RevisionReporteService;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Consultas de supervisión de revisiones.
 *
 * <p>Rutas internas (context path {@code /pedidos-reportes-service}):</p>
 * <ul>
 *   <li>{@code GET /api/v1/pedidos/revisiones?estado=}</li>
 *   <li>{@code GET /api/v1/pedidos/estadisticas/revisiones}</li>
 * </ul>
 * <p>Rutas públicas por Gateway (rewrite {@code /api/v1/reportes/**}):
 * {@code /api/v1/reportes/revisiones} y {@code /api/v1/reportes/estadisticas/revisiones}.
 * Las rutas previas de {@code PedidoReporteController} no cambian.</p>
 */
@RestController
@RequestMapping("/api/v1/pedidos")
public class RevisionReporteController {

  private final RevisionReporteService revisionReporteService;

  public RevisionReporteController(RevisionReporteService revisionReporteService) {
    this.revisionReporteService = revisionReporteService;
  }

  @GetMapping(value = "/revisiones", produces = MediaType.APPLICATION_JSON_VALUE)
  public List<RevisionReporteDto> listarRevisiones(
      @RequestParam(name = "estado", required = false) String estado) {
    return revisionReporteService.listarRevisiones(estado).stream()
        .map(RevisionReporteDto::from)
        .toList();
  }

  @GetMapping(value = "/estadisticas/revisiones", produces = MediaType.APPLICATION_JSON_VALUE)
  public EstadisticasRevisionDto obtenerEstadisticas() {
    return EstadisticasRevisionDto.from(revisionReporteService.obtenerEstadisticas());
  }
}
