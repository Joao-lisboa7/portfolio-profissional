package br.com.joaolisboa.portfolio_profissional.projects.controller;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.joaolisboa.portfolio_profissional.projects.dto.ProjectRequest;
import br.com.joaolisboa.portfolio_profissional.projects.model.Project;
import br.com.joaolisboa.portfolio_profissional.projects.service.ProjectService;
import jakarta.validation.Valid;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping("/api/projects")
public class ProjectController {

  private final ProjectService service;

  public ProjectController(ProjectService service) {
    this.service = service;
  }

  @GetMapping
  public List<Project> findAll() {
    return service.findAll();
  }

  @GetMapping("/{id}")
  public Project findById(@PathVariable Long id) {
    return service.findById(id);
  }

  @PostMapping
  public Project create(@Valid @RequestBody ProjectRequest request) {
    return service.create(request);
  }

  @PutMapping("/{id}")
  public Project update(@PathVariable Long id, @Valid @RequestBody ProjectRequest request) {
    return service.update(id, request);
  }
}
