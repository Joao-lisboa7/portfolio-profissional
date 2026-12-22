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

import br.com.joaolisboa.portfolio_profissional.projects.model.Project;
import br.com.joaolisboa.portfolio_profissional.projects.service.ProjectService;

@RestController 
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping("/api/projects")
public class PortfiolioProfisionalController {

  private final ProjectService service;

  public PortfiolioProfisionalController(ProjectService service) {
    this.service = service;
  }

  @GetMapping
  public List<Project> findAll(){
    return service.findAll();
  }

  @GetMapping("/{id}")
  public Project findByID(@PathVariable Integer id){
    return service.findById(id);
  }

  @PostMapping
  public Project save(@RequestBody Project project) {
    return service.save(project);
  }

  @PutMapping("/{id}")
  public Project update(@PathVariable Integer id, @RequestBody Project project){
    return service.update(id, project);
  } 
}
 