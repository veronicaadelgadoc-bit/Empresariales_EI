package com.isil.pe.revision;

import javax.sql.DataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Contexto mínimo para pruebas de integración de la revisión:
 * base H2 en memoria (base de prueba), JdbcTemplate, gestor de transacciones real
 * y los beans productivos {@link RevisionJdbcRepository} y {@link RevisionServiceImpl}.
 * No levanta Eureka, JPA ni el cliente de Inventario.
 */
@Configuration
@EnableTransactionManagement
class RevisionTestConfig {

  @Bean
  DataSource dataSource() {
    return new EmbeddedDatabaseBuilder()
        .generateUniqueName(true)
        .setType(EmbeddedDatabaseType.H2)
        .addScript("classpath:db/schema-revision-h2.sql")
        .build();
  }

  @Bean
  JdbcTemplate jdbcTemplate(DataSource dataSource) {
    return new JdbcTemplate(dataSource);
  }

  @Bean
  PlatformTransactionManager transactionManager(DataSource dataSource) {
    return new DataSourceTransactionManager(dataSource);
  }

  @Bean
  RevisionJdbcRepository revisionJdbcRepository(JdbcTemplate jdbcTemplate) {
    return new RevisionJdbcRepository(jdbcTemplate);
  }

  @Bean
  RevisionService revisionService(RevisionJdbcRepository repository) {
    return new RevisionServiceImpl(repository);
  }
}
