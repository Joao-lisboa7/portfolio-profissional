package br.com.joaolisboa.portfolio_profissional.projects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import br.com.joaolisboa.portfolio_profissional.projects.model.Project;
import br.com.joaolisboa.portfolio_profissional.projects.repository.ProjectRepository;

@SpringBootTest
@AutoConfigureMockMvc
class ProjectValidationTest {

  // Campo -> valor JSON de um cadastro válido, sem os campos opcionais.
  private static final Map<String, String> VALID = Map.of(
      "titlePt", "\"Válido\"",
      "titleEn", "\"Valid\"",
      "descriptionPt", "\"Descrição\"",
      "descriptionEn", "\"Description\"",
      "technologies", "[\"Java\"]",
      "category", "\"BACKEND\"",
      "status", "\"ARCHIVED\"",
      "year", "2026");

  @Autowired
  private MockMvc mvc;

  @Autowired
  private ProjectRepository repository;

  private Long existingId;

  @BeforeEach
  void oneProject() throws Exception {
    repository.deleteAll();
    mvc.perform(send(post("/api/projects"), body("titlePt", "\"Existente\""))).andExpect(status().isOk());
    existingId = repository.findAll().getFirst().getId();
  }

  @Test
  @DisplayName("PRJ-10 refuses a blank or missing required field, naming it, and saves nothing")
  void requiredFields() throws Exception {
    for (String field : List.of("titlePt", "titleEn", "descriptionPt", "descriptionEn")) {
      refuses(field, "\"  \"", field);
      refuses(field, "null", field);
    }
    refuses("technologies", "null", "technologies");
    refuses("technologies", "[]", "technologies");
    refuses("technologies", "[\"Java\", \" \"]", "technologies[1]");
    for (String field : List.of("category", "status", "year")) {
      refuses(field, "null", field);
    }
  }

  @Test
  @DisplayName("PRJ-11 refuses values over the limits, naming the field, and accepts the limits themselves")
  void limits() throws Exception {
    for (String field : List.of("titlePt", "titleEn")) {
      refuses(field, text(121), field);
      accepts(field, text(120));
    }
    for (String field : List.of("descriptionPt", "descriptionEn")) {
      refuses(field, text(601), field);
      accepts(field, text(600));
    }
    refuses("year", "1999", "year");
    refuses("year", "2101", "year");
    accepts("year", "2000");
    accepts("year", "2100");
  }

  @Test
  @DisplayName("PRJ-12 refuses a link that is not http or https, naming the field, and accepts valid ones")
  void links() throws Exception {
    for (String field : List.of("repoUrl", "demoUrl")) {
      for (String url : List.of("javascript:alert(1)", "ftp://example.com", "github.com/joao", "/local", "https://", "")) {
        refuses(field, '"' + url + '"', field);
      }
      accepts(field, "\"http://example.com\"");
      accepts(field, "\"https://github.com/joao\"");
    }
    for (String url : List.of("javascript:alert(1)", "//example.com/a.png", "a.png", "")) {
      refuses("imageUrl", '"' + url + '"', "imageUrl");
    }
    accepts("imageUrl", "\"/projects/a.png\"");
    accepts("imageUrl", "\"https://example.com/a.png\"");
  }

  @Test
  @DisplayName("PRJ-33 refuses a video that is not on YouTube, naming the field, and accepts YouTube links")
  void video() throws Exception {
    for (String url : List.of("https://vimeo.com/123456789", "https://example.com/a.mp4", "javascript:alert(1)",
        "https://www.youtube.com/@canal", "https://youtu.be/curto", "https://youtube.com.evil.com/watch?v=dQw4w9WgXcQ", "")) {
      refuses("videoUrl", '"' + url + '"', "videoUrl");
    }
    for (String url : List.of("https://www.youtube.com/watch?v=dQw4w9WgXcQ", "https://youtu.be/dQw4w9WgXcQ?si=abc",
        "https://www.youtube.com/watch?list=PL1&v=dQw4w9WgXcQ&t=5s", "https://youtube.com/shorts/dQw4w9WgXcQ")) {
      accepts("videoUrl", '"' + url + '"');
    }
  }

  private void refuses(String field, String value, String namedField) throws Exception {
    String body = body(field, value);
    for (MockHttpServletRequestBuilder request : List.of(post("/api/projects"), put("/api/projects/{id}", existingId))) {
      mvc.perform(send(request, body))
          .andExpect(status().isBadRequest())
          .andExpect(jsonPath("$.errors['" + namedField + "']").isNotEmpty());
    }
    assertThat(repository.findAll()).extracting(Project::getTitlePt).containsExactly("Existente");
  }

  private void accepts(String field, String value) throws Exception {
    mvc.perform(send(post("/api/projects"), body(field, value))).andExpect(status().isOk());
    repository.deleteAll(repository.findAll().stream().filter(p -> !p.getId().equals(existingId)).toList());
  }

  private static MockHttpServletRequestBuilder send(MockHttpServletRequestBuilder request, String body) {
    return request.contentType(MediaType.APPLICATION_JSON).content(body);
  }

  private static String text(int length) {
    return '"' + "a".repeat(length) + '"';
  }

  private static String body(String field, String value) {
    Map<String, String> fields = new java.util.HashMap<>(VALID);
    fields.put(field, value);
    return fields.entrySet().stream()
        .map(e -> '"' + e.getKey() + "\": " + e.getValue())
        .collect(java.util.stream.Collectors.joining(", ", "{", "}"));
  }
}
