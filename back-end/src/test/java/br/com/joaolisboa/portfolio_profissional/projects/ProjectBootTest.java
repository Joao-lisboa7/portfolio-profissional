package br.com.joaolisboa.portfolio_profissional.projects;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;

import javax.sql.DataSource;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import br.com.joaolisboa.portfolio_profissional.projects.repository.ProjectRepository;

// Banco próprio: outros testes gravam projetos no banco compartilhado.
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:boot;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE")
class ProjectBootTest {

  @Autowired
  private ProjectRepository repository;

  @Autowired
  private DataSource dataSource;

  @Test
  @DisplayName("PRJ-01 starting the back-end leaves the number of projects unchanged")
  void bootInsertsNothing() throws Exception {
    try (Connection connection = dataSource.getConnection()) {
      assertThat(connection.getMetaData().getURL()).startsWith("jdbc:h2:mem:");
    }
    assertThat(repository.count()).isZero();
  }
}
