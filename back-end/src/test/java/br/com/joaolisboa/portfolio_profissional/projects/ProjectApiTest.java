package br.com.joaolisboa.portfolio_profissional.projects;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

import br.com.joaolisboa.portfolio_profissional.projects.enums.ProjectCategory;
import br.com.joaolisboa.portfolio_profissional.projects.enums.ProjectStatus;
import br.com.joaolisboa.portfolio_profissional.projects.model.Project;
import br.com.joaolisboa.portfolio_profissional.projects.repository.ProjectRepository;

@SpringBootTest
@AutoConfigureMockMvc
class ProjectApiTest {

  @Autowired
  private MockMvc mvc;

  @Autowired
  private ProjectRepository repository;

  @BeforeEach
  void emptyTable() {
    repository.deleteAll();
  }

  @Test
  @DisplayName("PRJ-02 a project is JSON with exactly the thirteen fields, technologies in saved order")
  void projectShape() throws Exception {
    Project project = stored("Portfólio", 2026);
    mvc.perform(get("/api/projects/{id}", project.getId()))
        .andExpect(content().json("""
            {
              "id": %d,
              "titlePt": "Portfólio",
              "titleEn": "Portfólio (en)",
              "descriptionPt": "Descrição",
              "descriptionEn": "Description",
              "technologies": ["Spring Boot", "Java", "React"],
              "category": "FULLSTACK",
              "status": "IN_DEVELOPMENT",
              "year": 2026,
              "imageUrl": "/projects/portfolio.png",
              "repoUrl": "https://github.com/joao/portfolio",
              "demoUrl": null,
              "videoUrl": "https://youtu.be/dQw4w9WgXcQ"
            }
            """.formatted(project.getId()), JsonCompareMode.STRICT));
  }

  @Test
  @DisplayName("PRJ-04 lists every project by year, then by id, newest first")
  void listOrder() throws Exception {
    stored("A 2024", 2024);
    stored("B 2026", 2026);
    stored("C 2024", 2024);
    stored("D 2025", 2025);
    mvc.perform(get("/api/projects"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[*].titlePt", Matchers.contains("B 2026", "D 2025", "C 2024", "A 2024")));
  }

  @Test
  @DisplayName("PRJ-05 returns 200 and the project with that id")
  void findById() throws Exception {
    stored("Outro", 2026);
    Project project = stored("Portfólio", 2026);
    mvc.perform(get("/api/projects/{id}", project.getId()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(project.getId()))
        .andExpect(jsonPath("$.titlePt").value("Portfólio"));
  }

  private Project stored(String title, int year) {
    Project project = new Project();
    project.setTitlePt(title);
    project.setTitleEn(title + " (en)");
    project.setDescriptionPt("Descrição");
    project.setDescriptionEn("Description");
    project.setTechnologies(List.of("Spring Boot", "Java", "React"));
    project.setCategory(ProjectCategory.FULLSTACK);
    project.setStatus(ProjectStatus.IN_DEVELOPMENT);
    project.setYear(year);
    project.setImageUrl("/projects/portfolio.png");
    project.setVideoUrl("https://youtu.be/dQw4w9WgXcQ");
    project.setRepoUrl("https://github.com/joao/portfolio");
    return repository.save(project);
  }
}
