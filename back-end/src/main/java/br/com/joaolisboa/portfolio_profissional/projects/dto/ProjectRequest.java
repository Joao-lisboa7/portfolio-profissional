package br.com.joaolisboa.portfolio_profissional.projects.dto;

import java.util.List;

import br.com.joaolisboa.portfolio_profissional.projects.enums.ProjectCategory;
import br.com.joaolisboa.portfolio_profissional.projects.enums.ProjectStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Corpo de POST e PUT. Não tem id de propósito: o projeto alterado é sempre o do caminho.
public record ProjectRequest(
    @NotBlank @Size(max = 120) String titlePt,
    @NotBlank @Size(max = 120) String titleEn,
    @NotBlank @Size(max = 600) String descriptionPt,
    @NotBlank @Size(max = 600) String descriptionEn,
    @NotEmpty List<@NotBlank @Size(max = 255) String> technologies,
    @NotNull ProjectCategory category,
    @NotNull ProjectStatus status,
    @NotNull @Min(2000) @Max(2100) Integer year,
    @Size(max = 2048) @Pattern(regexp = IMAGE, message = IMAGE_MESSAGE) String imageUrl,
    @Size(max = 2048) @Pattern(regexp = LINK, message = LINK_MESSAGE) String repoUrl,
    @Size(max = 2048) @Pattern(regexp = LINK, message = LINK_MESSAGE) String demoUrl,
    @Size(max = 2048) @Pattern(regexp = VIDEO, message = VIDEO_MESSAGE) String videoUrl) {

  private static final String LINK = "(?i)^https?://\\S+$";
  private static final String LINK_MESSAGE = "must be an http or https URL";
  private static final String IMAGE = "(?i)^(https?://\\S+|/(?!/)\\S*)$";
  private static final String IMAGE_MESSAGE = "must be an http or https URL, or a path starting with a single /";
  // Os mesmos formatos que o front reconhece em components/projects/youtube.ts
  private static final String VIDEO = "^https?://((www\\.|m\\.)?youtube\\.com/(watch\\?(\\S*&)?v=|shorts/|embed/)|youtu\\.be/)[\\w-]{11}([?&#/]\\S*)?$";
  private static final String VIDEO_MESSAGE = "must be a YouTube video URL";
}
