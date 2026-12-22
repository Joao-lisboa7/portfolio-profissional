package br.com.joaolisboa.portfolio_profissional.projects.dto;

import java.util.List;

import br.com.joaolisboa.portfolio_profissional.projects.enums.ProjectCategory;
import br.com.joaolisboa.portfolio_profissional.projects.enums.ProjectStatus;

// Corpo de POST e PUT. Não tem id de propósito: o projeto alterado é sempre o do caminho.
public record ProjectRequest(
    String titlePt,
    String titleEn,
    String descriptionPt,
    String descriptionEn,
    List<String> technologies,
    ProjectCategory category,
    ProjectStatus status,
    Integer year,
    String imageUrl,
    String repoUrl,
    String demoUrl) {
}
