# Projects API Specification

**Status**: as-built, atualizado em 2026-12-22 (8fb51da) pela entrega `projetos`. Contrato completo e testes: `.specs/features/projetos/spec.md`. Pendente: `orq-auth` (proteção da escrita).

## Problem Statement

A página `/projects` consome esta API. Esta spec resume o contrato atual; os critérios detalhados e os testes são os PRJ-01 a PRJ-12.

## Goals

- [x] Persistir e listar projetos no PostgreSQL.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Página `/projects` | `.specs/features/projetos/spec.md` |
| DELETE | Não existe hoje |

## Must never

| # | Must never | Criterion |
| --- | --- | --- |
| N1 | Um PUT alterar outro projeto | PROJ-05 |

## External behavior

| Behavior relied on | Verified by | Evidence |
| --- | --- | --- |
| PostgreSQL (Supabase) persiste a tabela `projects` com `ddl-auto=update` | production | `application.properties`; observado pela leitura da config em 2026-12-22, sem chamada |

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Spec descreve o código de `main` em 22073c8 | comportamento atual, inclusive defeitos | pedido do usuário (Q1) | y - Q1 delegated |

**Open questions:** none - all resolved or logged above.

## Answers

- Q1 escopo do baseline: "Use a skill /tlc-spec-driven para criar as specs atuais do projeto use todos os códigos e artefatos atuais do projeto." - Assumptions

## User Stories

### P1: CRUD de projetos ⭐ MVP

**User Story**: As a front-end, I want uma API de projetos so that a futura página liste os trabalhos.

**Acceptance Criteria**:

1. **PROJ-01** WHEN a client calls `GET /api/projects` THEN the API SHALL return every project, newest year first, with the fields of PRJ-02.
2. **PROJ-02** WHEN a client calls `GET /api/projects/{id}` for an existing id THEN the API SHALL return that project.
3. **PROJ-03** IF the id does not exist THEN the API SHALL return status 404 with `detail` "Project not found".
4. **PROJ-04** WHEN a client calls `POST /api/projects` with a valid body THEN the API SHALL create a project with a generated id, with no authentication, and refuse an invalid body with status 400.
5. **PROJ-05** WHEN a client calls `PUT /api/projects/{id}` with a valid body THEN the API SHALL replace every field but `id` of that project and of no other.
6. **PROJ-06** WHEN the back-end starts THEN it SHALL insert no project.
7. **PROJ-07** The front-end service `getProjects()` SHALL call `GET http://localhost:8080/api/projects` and throw on a non-2xx status.

**Independent Test**: `Project*Test` no back-end e `Projects.test.tsx` no front.

## Known gaps

| Gap | Evidence | Owner |
| --- | --- | --- |
| ~~Every boot inserts a duplicate project~~ | closed by PRJ-01, 7ee4c60 | - |
| ~~Repository and controller use `Integer` for a `Long` id~~ | closed by PRJ-05, 618cb77 | - |
| ~~`update` copies `id` from the body~~ | closed by PRJ-08, 618cb77 (test in e26fd1d) | - |
| ~~"Experience not found" and 500 instead of 404~~ | closed by PRJ-06, e26fd1d | - |
| ~~Controller class name misspelled~~ | closed by 618cb77 (`ProjectController`) | - |
| ~~Model lacks what the capture draws; fields in Portuguese~~ | closed by PRJ-02, 618cb77 | - |
| ~~Front-end error message says "experiências"~~ | closed by eb7f202 | - |
| POST/PUT unauthenticated | `ProjectController.java` | orq-auth |
| Production lacks the `video_url` column until the video script (PRJ-39) or the first boot of the new back-end | `back-end/db/2026-12-22-projects-video.sql` | usuário |

## Sources

- `back-end/.../projects/*`, `PortfolioProfissionalApplication.java`, `front-end/src/services/projectService.ts`, `front-end/src/types/Project.ts` at commit 8fb51da
