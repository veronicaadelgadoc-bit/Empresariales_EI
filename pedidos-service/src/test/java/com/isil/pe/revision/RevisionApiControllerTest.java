package com.isil.pe.revision;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.isil.pe.controller.PedidoApiAdvice;
import com.isil.pe.controller.RevisionApiController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/**
 * Contrato HTTP con MockMvc: controlador + advice + reglas reales de {@link RevisionServiceImpl}.
 * Solo el repositorio JDBC se simula con Mockito para fijar los escenarios.
 */
class RevisionApiControllerTest {

  private RevisionJdbcRepository repository;
  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    repository = mock(RevisionJdbcRepository.class);
    RevisionService service = new RevisionServiceImpl(repository);
    mockMvc = MockMvcBuilders.standaloneSetup(new RevisionApiController(service))
        .setControllerAdvice(new PedidoApiAdvice())
        .build();
  }

  @Test
  @DisplayName("POST revisión válida -> 201 con pedidoId, revisado, observacion y fechaRevision")
  void revisionValidaDevuelve201() throws Exception {
    when(repository.marcarRevisado(10L)).thenReturn(1);
    when(repository.insertarRevision(eq(10L), eq("Conforme"), any())).thenReturn(1);

    mockMvc.perform(post("/api/v1/pedidos/10/revisiones")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"observacion\":\"Conforme\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.pedidoId").value(10))
        .andExpect(jsonPath("$.revisado").value(true))
        .andExpect(jsonPath("$.observacion").value("Conforme"))
        .andExpect(jsonPath("$.fechaRevision").exists());
  }

  @Test
  @DisplayName("POST revisión duplicada -> 409 ProblemDetail y sin INSERT")
  void revisionDuplicadaDevuelve409() throws Exception {
    when(repository.marcarRevisado(10L)).thenReturn(0);
    when(repository.existePedido(10L)).thenReturn(true);

    mockMvc.perform(post("/api/v1/pedidos/10/revisiones")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"observacion\":\"Otra vez\"}"))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.status").value(409))
        .andExpect(jsonPath("$.title").value("Revisión duplicada"));

    verify(repository, never()).insertarRevision(anyLong(), any(), any());
  }

  @Test
  @DisplayName("POST observación vacía -> 400 sin tocar la base")
  void observacionVaciaDevuelve400() throws Exception {
    mockMvc.perform(post("/api/v1/pedidos/10/revisiones")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"observacion\":\"   \"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.detail").value("La observación es obligatoria."));

    verify(repository, never()).marcarRevisado(anyLong());
  }

  @Test
  @DisplayName("POST ID inexistente -> 404")
  void idInexistenteDevuelve404() throws Exception {
    when(repository.marcarRevisado(999L)).thenReturn(0);
    when(repository.existePedido(999L)).thenReturn(false);

    mockMvc.perform(post("/api/v1/pedidos/999/revisiones")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"observacion\":\"Conforme\"}"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.status").value(404));
  }

  @Test
  @DisplayName("POST ID no positivo o no numérico -> 400")
  void idInvalidoDevuelve400() throws Exception {
    mockMvc.perform(post("/api/v1/pedidos/-5/revisiones")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"observacion\":\"Conforme\"}"))
        .andExpect(status().isBadRequest());

    mockMvc.perform(post("/api/v1/pedidos/abc/revisiones")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"observacion\":\"Conforme\"}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  @DisplayName("GET revisiones con estado inválido -> 400")
  void estadoInvalidoDevuelve400() throws Exception {
    mockMvc.perform(get("/api/v1/pedidos/revisiones").param("estado", "ANULADO"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value(400));
  }
}
