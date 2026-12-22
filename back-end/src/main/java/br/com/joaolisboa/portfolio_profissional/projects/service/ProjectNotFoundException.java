package br.com.joaolisboa.portfolio_profissional.projects.service;

public class ProjectNotFoundException extends RuntimeException {

  public ProjectNotFoundException() {
    super("Project not found");
  }
}
