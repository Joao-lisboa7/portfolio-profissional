export type ProjectCategory = 'FULLSTACK' | 'BACKEND' | 'FRONTEND' | 'DATA_AI';

export type ProjectStatus = 'IN_DEVELOPMENT' | 'COMPLETED' | 'ARCHIVED';

export interface Project {
  id: number;
  titlePt: string;
  titleEn: string;
  descriptionPt: string;
  descriptionEn: string;
  technologies: string[];
  category: ProjectCategory;
  status: ProjectStatus;
  year: number;
  imageUrl: string | null;
  repoUrl: string | null;
  demoUrl: string | null;
  videoUrl: string | null;
}
