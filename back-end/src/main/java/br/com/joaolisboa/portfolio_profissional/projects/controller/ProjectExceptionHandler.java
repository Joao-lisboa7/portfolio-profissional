package br.com.joaolisboa.portfolio_profissional.projects.controller;

import java.util.Map;
import java.util.TreeMap;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import br.com.joaolisboa.portfolio_profissional.projects.service.ProjectNotFoundException;

@RestControllerAdvice(assignableTypes = ProjectController.class)
public class ProjectExceptionHandler extends ResponseEntityExceptionHandler {

  @ExceptionHandler(ProjectNotFoundException.class)
  ProblemDetail notFound(ProjectNotFoundException exception) {
    return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
  }

  // Acrescenta ao 400 padrão os campos inválidos: { "errors": { "titlePt": "..." } }
  @Override
  protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException exception,
      HttpHeaders headers, HttpStatusCode status, WebRequest request) {
    Map<String, String> errors = new TreeMap<>();
    exception.getFieldErrors().forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
    exception.getBody().setProperty("errors", errors);
    return super.handleMethodArgumentNotValid(exception, headers, status, request);
  }
}
