package com.isil.edu.pe.pedidos.reportes.revision;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withBadRequest;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.isil.edu.pe.pedidos.reportes.client.PedidosRevisionRestClient;
import com.isil.edu.pe.pedidos.reportes.client.PedidosUriResolver;
import com.isil.edu.pe.pedidos.reportes.client.dto.PedidoRevisionResponse;
import com.isil.edu.pe.pedidos.reportes.exception.EstadoRevisionInvalidoException;
import com.isil.edu.pe.pedidos.reportes.exception.PedidosNoDisponibleException;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.cloud.client.DefaultServiceInstance;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

/** Integración HTTP del cliente RestClient con la API de Pedidos (servidor simulado). */
class PedidosRevisionRestClientTest {

  private static final String JSON = """
      [{"pedidoId":7,"cliente":"Ana","productoCodigo":"TEC-001","total":240.00,
        "revisado":true,"observacion":"Conforme","fechaRevision":"2026-12-15T10:30:00"}]
      """;

  @SuppressWarnings("unchecked")
  private static PedidosUriResolver resolverFijo() {
    return new PedidosUriResolver(mock(ObjectProvider.class), false, "pedidos-service",
        "http://localhost:8085/");
  }

  @Test
  @DisplayName("Deserializa el contrato JSON de Pedidos en DTO locales")
  void deserializaContrato() {
    RestClient.Builder builder = RestClient.builder();
    MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    server.expect(requestTo("http://localhost:8085/api/v1/pedidos/revisiones?estado=REVISADO"))
        .andExpect(method(HttpMethod.GET))
        .andRespond(withSuccess(JSON, MediaType.APPLICATION_JSON));

    List<PedidoRevisionResponse> lista =
        new PedidosRevisionRestClient(builder.build(), resolverFijo()).listarRevisiones("REVISADO");

    assertThat(lista).hasSize(1);
    assertThat(lista.get(0).pedidoId()).isEqualTo(7L);
    assertThat(lista.get(0).revisado()).isTrue();
    assertThat(lista.get(0).fechaRevision()).isEqualTo(LocalDateTime.of(2026, 12, 15, 10, 30));
    server.verify();
  }

  @Test
  @DisplayName("HTTP 500 de Pedidos -> PedidosNoDisponibleException (503)")
  void errorServidorEsNoDisponible() {
    RestClient.Builder builder = RestClient.builder();
    MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    server.expect(requestTo("http://localhost:8085/api/v1/pedidos/revisiones"))
        .andRespond(withServerError());

    PedidosRevisionRestClient client = new PedidosRevisionRestClient(builder.build(), resolverFijo());
    assertThatThrownBy(() -> client.listarRevisiones(null))
        .isInstanceOf(PedidosNoDisponibleException.class);
  }

  @Test
  @DisplayName("HTTP 400 de Pedidos -> EstadoRevisionInvalidoException (400)")
  void badRequestEsEstadoInvalido() {
    RestClient.Builder builder = RestClient.builder();
    MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    server.expect(requestTo("http://localhost:8085/api/v1/pedidos/revisiones?estado=X"))
        .andRespond(withBadRequest());

    PedidosRevisionRestClient client = new PedidosRevisionRestClient(builder.build(), resolverFijo());
    assertThatThrownBy(() -> client.listarRevisiones("X"))
        .isInstanceOf(EstadoRevisionInvalidoException.class);
  }

  @Test
  @DisplayName("LoadBalancer: usa la instancia elegida y responde 503 si no hay instancias UP")
  @SuppressWarnings("unchecked")
  void resolucionPorLoadBalancer() {
    LoadBalancerClient lb = mock(LoadBalancerClient.class);
    ObjectProvider<LoadBalancerClient> provider = mock(ObjectProvider.class);
    when(provider.getIfAvailable()).thenReturn(lb);
    PedidosUriResolver resolver = new PedidosUriResolver(provider, true, "pedidos-service", "unused");

    when(lb.choose("pedidos-service")).thenReturn(
        new DefaultServiceInstance("pedidos-1", "pedidos-service", "127.0.0.1", 8085, false));
    assertThat(resolver.baseUrl()).isEqualTo("http://127.0.0.1:8085");

    when(lb.choose("pedidos-service")).thenReturn(null);
    assertThatThrownBy(resolver::baseUrl).isInstanceOf(PedidosNoDisponibleException.class);
  }
}
