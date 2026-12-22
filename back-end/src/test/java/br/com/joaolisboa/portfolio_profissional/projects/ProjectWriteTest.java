package br.com.joaolisboa.portfolio_profissional.projects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

import br.com.joaolisboa.portfolio_profissional.projects.enums.ProjectCategory;
import br.com.joaolisboa.portfolio_profissional.projects.enums.ProjectStatus;
import br.com.joaolisboa.portfolio_profissional.projects.model.Project;
import br.com.joaolisboa.portfolio_profissional.projects.repository.ProjectRepository;

@SpringBootTest
@AutoConfigureMockMvc
class ProjectWriteTest {

  // Todos os campos diferem de stored(), para o teste notar qualquer um que não seja copiado.
  private static final String BODY = """
      {
        %s
        "titlePt": "Novo título",
        "titleEn": "New title",
        "descriptionPt": "Nova descrição",
        "descriptionEn": "New description",
        "technologies": ["Python", "FastAPI"],
        "category": "DATA_AI",
        "status": "COMPLETED",
        "year": 2025,
        "imageUrl": "/projects/new.png",
        "repoUrl": "https://github.com/joao/new",
        "demoUrl": "https://new.example.com",
        "videoUrl": "https://www.youtube.com/watch?v=dQw4w9WgXcQ"
      }
      """;

  @Autowired
  private MockMvc mvc;

  @Autowired
  private ProjectRepository repository;

  @BeforeEach
  void emptyTable() {
    repository.deleteAll();
  }

  @Test
  @DisplayName("PRJ-06 GET on an unknown id returns 404 with 'Project not found'")
  void getUnknown() throws Exception {
    mvc.perform(get("/api/projects/999999"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.detail").value("Project not found"));
  }

  @Test
  @DisplayName("PRJ-06 PUT on an unknown id returns 404 with 'Project not found' and saves nothing")
  void putUnknown() throws Exception {
    mvc.perform(put("/api/projects/999999").contentType(MediaType.APPLICATION_JSON).content(BODY.formatted("")))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.detail").value("Project not found"));
    assertThat(repository.count()).isZero();
  }

  @Test
  @DisplayName("PRJ-07 PUT replaces every field but the id and returns the saved project")
  void putReplacesEverything() throws Exception {
    Long id = stored("Antigo").getId();
    String expected = BODY.formatted("\"id\": " + id + ",");
    mvc.perform(put("/api/projects/{id}", id).contentType(MediaType.APPLICATION_JSON).content(BODY.formatted("")))
        .andExpect(status().isOk())
        .andExpect(content().json(expected, JsonCompareMode.STRICT));
    mvc.perform(get("/api/projects/{id}", id))
        .andExpect(content().json(expected, JsonCompareMode.STRICT));
  }

  @Test
  @DisplayName("PRJ-08 a PUT whose body carries another id changes only the project in the path")
  void putIgnoresBodyId() throws Exception {
    Long target = stored("Alvo").getId();
    Long other = stored("Outro").getId();
    for (Long bodyId : List.of(other, 999999L)) {
      mvc.perform(put("/api/projects/{id}", target).contentType(MediaType.APPLICATION_JSON)
          .content(BODY.formatted("\"id\": " + bodyId + ",")))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.id").value(target));
    }
    assertThat(repository.count()).isEqualTo(2);
    assertThat(repository.findById(target).orElseThrow().getTitlePt()).isEqualTo("Novo título");
    assertThat(repository.findById(other).orElseThrow())
        .usingRecursiveComparison().ignoringFields("id").isEqualTo(project("Outro"));
  }

  @Test
  @DisplayName("PRJ-09 POST creates a project with a generated id, ignoring the id in the body")
  void postIgnoresBodyId() throws Exception {
    Long existing = stored("Existente").getId();
    mvc.perform(post("/api/projects").contentType(MediaType.APPLICATION_JSON)
        .content(BODY.formatted("\"id\": " + existing + ",")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.titlePt").value("Novo título"));
    assertThat(repository.findAll()).extracting(Project::getTitlePt)
        .containsExactlyInAnyOrder("Existente", "Novo título");
  }

  private Project stored(String title) {
    return repository.save(project(title));
  }

  private static Project project(String title) {
    Project project = new Project();
    project.setTitlePt(title);
    project.setTitleEn(title + " (en)");
    project.setDescriptionPt("Descrição");
    project.setDescriptionEn("Description");
    project.setTechnologies(List.of("Java"));
    project.setCategory(ProjectCategory.FULLSTACK);
    project.setStatus(ProjectStatus.ARCHIVED);
    project.setYear(2020);
    return project;
  }
}
