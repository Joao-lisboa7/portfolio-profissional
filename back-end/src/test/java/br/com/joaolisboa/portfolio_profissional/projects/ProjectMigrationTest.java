package br.com.joaolisboa.portfolio_profissional.projects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Connection;
import java.util.List;

import javax.sql.DataSource;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ScriptUtils;

import br.com.joaolisboa.portfolio_profissional.projects.enums.ProjectCategory;
import br.com.joaolisboa.portfolio_profissional.projects.enums.ProjectStatus;
import br.com.joaolisboa.portfolio_profissional.projects.model.Project;
import br.com.joaolisboa.portfolio_profissional.projects.repository.ProjectRepository;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:migration;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=none",
    "spring.sql.init.mode=always",
    "spring.sql.init.encoding=UTF-8",
    "spring.sql.init.schema-locations=classpath:db/legacy-projects.sql,file:db/2026-12-22-projects.sql,file:db/2026-12-22-projects-video.sql"
})
class ProjectMigrationTest {

  @Autowired
  private ProjectRepository repository;

  @Autowired
  private JdbcTemplate jdbc;

  @Autowired
  private DataSource dataSource;

  @Test
  @DisplayName("PRJ-03 the migration empties the old table, fits the new model and cannot wipe it twice")
  void migratesOnce() throws Exception {
    assertThat(repository.count()).isZero();

    List<String> columns = jdbc.query("""
        SELECT column_name, is_nullable, character_maximum_length AS size
        FROM information_schema.columns WHERE table_name = 'projects'
        """, (row, n) -> row.getString("column_name") + " " + row.getString("is_nullable")
            + " " + row.getString("size"));
    assertThat(columns).containsExactlyInAnyOrder(
        "id NO null",
        "title_pt NO 120", "title_en NO 120",
        "description_pt NO 600", "description_en NO 600",
        "technologies NO null",
        "category NO 20", "status NO 20", "project_year NO null",
        "image_url YES 2048", "repo_url YES 2048", "demo_url YES 2048",
        "video_url YES 2048");

    Project saved = repository.save(project());
    assertThat(repository.findById(saved.getId()).orElseThrow().getTechnologies())
        .containsExactly("Java", "React");

    try (Connection connection = dataSource.getConnection()) {
      assertThatThrownBy(() -> ScriptUtils.executeSqlScript(connection,
          new FileSystemResource("db/2026-12-22-projects.sql")))
          .hasStackTraceContaining("projects_migrated_20261222");
    }
    assertThat(repository.count()).isEqualTo(1);
  }

  @Test
  @DisplayName("PRJ-39 the video script keeps every project and can run again")
  void videoScriptKeepsProjects() throws Exception {
    repository.deleteAll();
    jdbc.execute("ALTER TABLE projects DROP COLUMN video_url");
    jdbc.update("""
        INSERT INTO projects (title_pt, title_en, description_pt, description_en, technologies, category, status, project_year)
        VALUES ('Existente', 'Existing', 'd', 'd', ARRAY['Java'], 'BACKEND', 'COMPLETED', 2026)
        """);
    try (Connection connection = dataSource.getConnection()) {
      FileSystemResource script = new FileSystemResource("db/2026-12-22-projects-video.sql");
      ScriptUtils.executeSqlScript(connection, script);
      ScriptUtils.executeSqlScript(connection, script);
    }
    assertThat(repository.findAll()).singleElement().satisfies(project -> {
      assertThat(project.getTitlePt()).isEqualTo("Existente");
      assertThat(project.getVideoUrl()).isNull();
    });
    repository.deleteAll();
  }

  private static Project project() {
    Project project = new Project();
    project.setTitlePt("Portfólio");
    project.setTitleEn("Portfolio");
    project.setDescriptionPt("Descrição");
    project.setDescriptionEn("Description");
    project.setTechnologies(List.of("Java", "React"));
    project.setCategory(ProjectCategory.FULLSTACK);
    project.setStatus(ProjectStatus.IN_DEVELOPMENT);
    project.setYear(2026);
    return project;
  }
}
