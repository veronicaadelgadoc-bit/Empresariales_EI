package com.isil.edu.pe.pedidos.reportes.revision;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.isil.edu.pe.pedidos.reportes.client.PedidosRevisionClient;
import com.isil.edu.pe.pedidos.reportes.client.dto.PedidoRevisionResponse;
import com.isil.edu.pe.pedidos.reportes.controller.RevisionReporteController;
import com.isil.edu.pe.pedidos.reportes.exception.ApiExceptionHandler;
import com.isil.edu.pe.pedidos.reportes.exception.PedidosNoDisponibleException;
import com.isil.edu.pe.pedidos.reportes.service.revision.RevisionReporteServiceImpl;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/** Contrato HTTP de Reportes: controlador + servicio real; el cliente hacia Pedidos se simula. */
class RevisionReporteControllerTest {

  private PedidosRevisionClient client;
  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    client = mock(PedidosRevisionClient.class);
    mockMvc = MockMvcBuilders
        .standaloneSetup(new RevisionReporteController(new RevisionReporteServiceImpl(client)))
        .setControllerAdvice(new ApiExceptionHandler())
        .build();
  }

  @Test
  @DisplayName("Estadísticas: totales y porcentaje calculados desde la lista sin filtro")
  void estadisticasCalculadas() throws Exception {
    when(client.listarRevisiones(null)).thenReturn(List.of(
        pedido(3, true), pedido(2, false), pedido(1, false)));

    mockMvc.perform(get("/api/v1/pedidos/estadisticas/revisiones"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalPedidos").value(3))
        .andExpect(jsonPath("$.totalRevisados").value(1))
        .andExpect(jsonPath("$.totalPendientes").value(2))
        .andExpect(jsonPath("$.porcentajeRevisado").value(33.33));
  }

  @Test
  @DisplayName("Estadísticas sin pedidos: porcentaje 0")
  void estadisticasSinPedidos() throws Exception {
    when(client.listarRevisiones(null)).thenReturn(List.of());

    mockMvc.perform(get("/api/v1/pedidos/estadisticas/revisiones"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalPedidos").value(0))
        .andExpect(jsonPath("$.porcentajeRevisado").value(0));
  }

  @Test
  @DisplayName("Listado filtrado conserva la estructura del contrato de Pedidos")
  void listadoFiltrado() throws Exception {
    when(client.listarRevisiones("REVISADO")).thenReturn(List.of(pedido(3, true)));

    mockMvc.perform(get("/api/v1/pedidos/revisiones").param("estado", "revisado"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].pedidoId").value(3))
        .andExpect(jsonPath("$[0].cliente").value("Cliente 3"))
        .andExpect(jsonPath("$[0].productoCodigo").value("TEC-001"))
        .andExpect(jsonPath("$[0].revisado").value(true))
        .andExpect(jsonPath("$[0].observacion").value("Conforme"));
  }

  @Test
  @DisplayName("Estado inválido -> 400 sin llamar a Pedidos")
  void estadoInvalido400() throws Exception {
    mockMvc.perform(get("/api/v1/pedidos/revisiones").param("estado", "ANULADO"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400));

    verify(client, never()).listarRevisiones(any());
  }

  @Test
  @DisplayName("Pedidos no disponible -> 503 en listado y estadísticas")
  void dependenciaNoDisponible503() throws Exception {
    when(client.listarRevisiones(any())).thenThrow(
        new PedidosNoDisponibleException("El servicio de pedidos no está disponible.", null));

    mockMvc.perform(get("/api/v1/pedidos/revisiones"))
        .andExpect(status().isServiceUnavailable());
    mockMvc.perform(get("/api/v1/pedidos/estadisticas/revisiones"))
        .andExpect(status().isServiceUnavailable())
        .andExpect(jsonPath("$.title").value("Dependencia no disponible"));
  }

  private static PedidoRevisionResponse pedido(long id, boolean revisado) {
    return new PedidoRevisionResponse(id, "Cliente " + id, "TEC-001", new BigDecimal("240.00"),
        revisado, revisado ? "Conforme" : null,
        revisado ? LocalDateTime.of(2026, 12, 15, 10, 30) : null);
  }
}
