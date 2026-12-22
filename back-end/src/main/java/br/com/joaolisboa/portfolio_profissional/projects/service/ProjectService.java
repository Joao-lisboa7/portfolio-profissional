package br.com.joaolisboa.portfolio_profissional.projects.service;

import java.util.List;

import org.springframework.stereotype.Service;

import br.com.joaolisboa.portfolio_profissional.projects.model.Project;
import br.com.joaolisboa.portfolio_profissional.projects.repository.ProjectRepository;

@Service
public class ProjectService {
  private final ProjectRepository repository;

  public ProjectService(ProjectRepository repository) {
    this.repository = repository;
  }

  public List<Project> findAll() {
    return repository.findAll();
  }

  public Project save(Project project) {
    return repository.save(project);
  }

  public Project findById(Integer id) {
    return repository.findById(id).orElseThrow(() ->
      new RuntimeException("Experience not found")
    );
  }

  public Project update(Integer id, Project updatedProject){
    Project project = this.findById(id);
    
    project.setId(updatedProject.getId());
    project.setTitulo(updatedProject.getTitulo());
    project.setTecnologias(updatedProject.getTecnologias());
    project.setDescricao(updatedProject.getDescricao());

    return repository.save(project);
    
  }
  
}
