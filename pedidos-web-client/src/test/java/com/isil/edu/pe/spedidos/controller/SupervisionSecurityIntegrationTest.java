package com.isil.edu.pe.spedidos.controller;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.isil.edu.pe.spedidos.client.revision.RevisionClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/** Roles y CSRF existentes aplicados a la supervisión: se validan antes de llamar al Gateway. */
@SpringBootTest
@ActiveProfiles("test")
class SupervisionSecurityIntegrationTest {

  @MockitoBean
  private RevisionClient revisionClient;

  @Autowired
  private WebApplicationContext context;

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
  }

  @Test
  @DisplayName("Anónimo es redirigido al login")
  void anonimoRedirigeALogin() throws Exception {
    mockMvc.perform(get("/supervision/pedidos")).andExpect(status().is3xxRedirection());
  }

  @Test
  @DisplayName("CONSULTA no puede revisar aunque envíe CSRF válido (403)")
  void consultaNoPuedeRevisar() throws Exception {
    mockMvc.perform(post("/supervision/pedidos/1/revisar")
            .with(user("consulta").roles("CONSULTA")).with(csrf())
            .param("observacion", "Conforme"))
        .andExpect(status().isForbidden());
    verify(revisionClient, never()).revisar(anyLong(), anyString());
  }

  @Test
  @DisplayName("OPERADOR sin token CSRF es rechazado (403)")
  void operadorSinCsrfRechazado() throws Exception {
    mockMvc.perform(post("/supervision/pedidos/1/revisar")
            .with(user("operador").roles("OPERADOR"))
            .param("observacion", "Conforme"))
        .andExpect(status().isForbidden());
    verify(revisionClient, never()).revisar(anyLong(), anyString());
  }
}
