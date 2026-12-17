package com.isil.edu.pe.pedidos.reportes.config;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * {@link RestClient} dedicado a la API de revisiones de pedidos-service, con
 * timeouts configurables. La resolución de la instancia (Eureka + LoadBalancer o
 * URL fija) la realiza {@link com.isil.edu.pe.pedidos.reportes.client.PedidosUriResolver}.
 *
 * <p>Se construye con {@code RestClient.builder()} local (no se publica un
 * {@code RestClient.Builder} como bean) para no alterar el cliente HTTP que usa
 * internamente Eureka.</p>
 */
@Configuration
public class PedidosHttpConfig {

  @Bean("pedidosHttpClient")
  RestClient pedidosHttpClient(
      @Value("${pedidos.api.connect-timeout-ms:2000}") long connectTimeout,
      @Value("${pedidos.api.read-timeout-ms:3000}") long readTimeout) {

    SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
    factory.setConnectTimeout(Duration.ofMillis(connectTimeout));
    factory.setReadTimeout(Duration.ofMillis(readTimeout));

    return RestClient.builder()
        .requestFactory(factory)
        .build();
  }
}
