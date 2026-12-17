package com.isil.edu.pe.spedidos.controller;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.isil.edu.pe.spedidos.client.revision.RevisionClient;
import com.isil.edu.pe.spedidos.client.revision.RevisionNoDisponibleException;
import com.isil.edu.pe.spedidos.client.revision.RevisionRechazadaException;
import com.isil.edu.pe.spedidos.client.revision.dto.EstadisticasRevisionResponse;
import com.isil.edu.pe.spedidos.client.revision.dto.RevisionResponse;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/** Comportamiento MVC de la supervisión (PRG, errores comprensibles, permisos en la vista). */
class SupervisionPedidoControllerTest {

  private static final Authentication OPERADOR = new UsernamePasswordAuthenticationToken(
      "operador", "n/a", List.of(new SimpleGrantedAuthority("ROLE_OPERADOR")));
  private static final Authentication CONSULTA = new UsernamePasswordAuthenticationToken(
      "consulta", "n/a", List.of(new SimpleGrantedAuthority("ROLE_CONSULTA")));

  private RevisionClient client;
  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    client = mock(RevisionClient.class);
    when(client.listarRevisiones(anyString())).thenReturn(List.of());
    when(client.obtenerEstadisticas()).thenReturn(new EstadisticasRevisionResponse());
    mockMvc = MockMvcBuilders.standaloneSetup(new SupervisionPedidoController(client)).build();
  }

  @Test
  @DisplayName("GET muestra la vista; solo OPERADOR ve la acción de revisar")
  void listarMuestraVista() throws Exception {
    mockMvc.perform(get("/supervision/pedidos").principal(OPERADOR))
        .andExpect(status().isOk())
        .andExpect(view().name("supervision-pedidos"))
        .andExpect(model().attribute("puedeRevisar", true));

    mockMvc.perform(get("/supervision/pedidos").principal(CONSULTA))
        .andExpect(status().isOk())
        .andExpect(model().attribute("puedeRevisar", false));
  }

  @Test
  @DisplayName("POST exitoso aplica PRG: redirect a la lista con mensaje flash")
  void revisarExitosoRedirige() throws Exception {
    RevisionResponse ok = new RevisionResponse();
    ok.setPedidoId(5L);
    ok.setRevisado(true);
    when(client.revisar(5L, "Conforme")).thenReturn(ok);

    mockMvc.perform(post("/supervision/pedidos/5/revisar").principal(OPERADOR)
            .param("observacion", "Conforme"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/supervision/pedidos"))
        .andExpect(flash().attribute("exito", "Pedido #5 revisado correctamente."));
  }

  @Test
  @DisplayName("POST duplicado: 409 con mensaje comprensible en la misma vista")
  void revisarDuplicadoMuestraError() throws Exception {
    when(client.revisar(5L, "Otra")).thenThrow(
        new RevisionRechazadaException(409, "El pedido #5 ya fue revisado; no se registró otra revisión."));

    mockMvc.perform(post("/supervision/pedidos/5/revisar").principal(OPERADOR)
            .param("observacion", "Otra"))
        .andExpect(status().isConflict())
        .andExpect(view().name("supervision-pedidos"))
        .andExpect(model().attribute("error",
            "El pedido #5 ya fue revisado; no se registró otra revisión."));
  }

  @Test
  @DisplayName("POST con ID no numérico: 400 sin llamar al Gateway")
  void idInvalidoNoLlamaGateway() throws Exception {
    mockMvc.perform(post("/supervision/pedidos/abc/revisar").principal(OPERADOR)
            .param("observacion", "Conforme"))
        .andExpect(status().isBadRequest())
        .andExpect(model().attribute("error", "El identificador del pedido es inválido."));

    verify(client, never()).revisar(anyLong(), anyString());
  }

  @Test
  @DisplayName("Servicios no disponibles: 503 y vista de error sin trazas")
  void noDisponibleMuestraError() throws Exception {
    when(client.listarRevisiones(anyString())).thenThrow(
        new RevisionNoDisponibleException("La supervisión de pedidos no está disponible en este momento.", null));

    mockMvc.perform(get("/supervision/pedidos").principal(OPERADOR))
        .andExpect(status().isServiceUnavailable())
        .andExpect(view().name("error"));
  }
}
