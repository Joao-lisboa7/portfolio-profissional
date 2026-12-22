package br.com.joaolisboa.portfolio_profissional.projects.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import br.com.joaolisboa.portfolio_profissional.projects.service.ProjectNotFoundException;

@RestControllerAdvice(assignableTypes = ProjectController.class)
public class ProjectExceptionHandler extends ResponseEntityExceptionHandler {

  @ExceptionHandler(ProjectNotFoundException.class)
  ProblemDetail notFound(ProjectNotFoundException exception) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
  }
}
