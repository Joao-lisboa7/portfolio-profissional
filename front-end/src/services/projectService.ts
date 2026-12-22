import type { Project } from "@/types/Project";

const API_URL = 'http://localhost:8080/api/projects';

export async function getProjects(): Promise<Project[]> {
  const response = await fetch(API_URL);

  if (!response.ok) {
    throw new Error('Erro ao buscar experiências profissionais');
  }

  return response.json() as Promise<Project[]>;
}