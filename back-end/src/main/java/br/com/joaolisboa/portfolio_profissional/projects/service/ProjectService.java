package br.com.joaolisboa.portfolio_profissional.projects.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.joaolisboa.portfolio_profissional.projects.dto.ProjectRequest;
import br.com.joaolisboa.portfolio_profissional.projects.model.Project;
import br.com.joaolisboa.portfolio_profissional.projects.repository.ProjectRepository;

@Service
public class ProjectService {
  private final ProjectRepository repository;

  public ProjectService(ProjectRepository repository) {
    this.repository = repository;
  }

  public List<Project> findAll() {
    return repository.findAllByOrderByYearDescIdDesc();
  }

  public Project findById(Long id) {
    return repository.findById(id).orElseThrow(ProjectNotFoundException::new);
  }

  public Project create(ProjectRequest request) {
    return repository.save(copy(request, new Project()));
  }

  @Transactional
  public Project update(Long id, ProjectRequest request) {
    return repository.save(copy(request, findById(id)));
  }

  private static Project copy(ProjectRequest request, Project project) {
    project.setTitlePt(request.titlePt());
    project.setTitleEn(request.titleEn());
    project.setDescriptionPt(request.descriptionPt());
    project.setDescriptionEn(request.descriptionEn());
    project.setTechnologies(request.technologies());
    project.setCategory(request.category());
    project.setStatus(request.status());
    project.setYear(request.year());
    project.setImageUrl(request.imageUrl());
    project.setRepoUrl(request.repoUrl());
    project.setDemoUrl(request.demoUrl());
    project.setVideoUrl(request.videoUrl());
    return project;
  }
}
