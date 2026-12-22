package br.com.joaolisboa.portfolio_profissional.projects.model;

import java.util.List;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import br.com.joaolisboa.portfolio_profissional.projects.enums.ProjectCategory;
import br.com.joaolisboa.portfolio_profissional.projects.enums.ProjectStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "projects")
public class Project {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 120)
  private String titlePt;

  @Column(nullable = false, length = 120)
  private String titleEn;

  @Column(nullable = false, length = 600)
  private String descriptionPt;

  @Column(nullable = false, length = 600)
  private String descriptionEn;

  @JdbcTypeCode(SqlTypes.ARRAY)
  @Column(nullable = false)
  private List<String> technologies;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private ProjectCategory category;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private ProjectStatus status;

  // YEAR é palavra reservada no H2 dos testes
  @Column(name = "project_year", nullable = false)
  private Integer year;

  @Column(length = 2048)
  private String imageUrl;

  @Column(length = 2048)
  private String repoUrl;

  @Column(length = 2048)
  private String demoUrl;

  @Column(length = 2048)
  private String videoUrl;

  // Construtor vazio obrigatório para o JPA
  public Project() {}

  public Long getId() { return id; }

  public String getTitlePt() { return titlePt; }
  public void setTitlePt(String titlePt) { this.titlePt = titlePt; }

  public String getTitleEn() { return titleEn; }
  public void setTitleEn(String titleEn) { this.titleEn = titleEn; }

  public String getDescriptionPt() { return descriptionPt; }
  public void setDescriptionPt(String descriptionPt) { this.descriptionPt = descriptionPt; }

  public String getDescriptionEn() { return descriptionEn; }
  public void setDescriptionEn(String descriptionEn) { this.descriptionEn = descriptionEn; }

  public List<String> getTechnologies() { return technologies; }
  public void setTechnologies(List<String> technologies) { this.technologies = technologies; }

  public ProjectCategory getCategory() { return category; }
  public void setCategory(ProjectCategory category) { this.category = category; }

  public ProjectStatus getStatus() { return status; }
  public void setStatus(ProjectStatus status) { this.status = status; }

  public Integer getYear() { return year; }
  public void setYear(Integer year) { this.year = year; }

  public String getImageUrl() { return imageUrl; }
  public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

  public String getRepoUrl() { return repoUrl; }
  public void setRepoUrl(String repoUrl) { this.repoUrl = repoUrl; }

  public String getDemoUrl() { return demoUrl; }
  public void setDemoUrl(String demoUrl) { this.demoUrl = demoUrl; }

  public String getVideoUrl() { return videoUrl; }
  public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }
}
