# Projects API Specification

**Status**: as-built (baseline 2026-12-22). Documenta o comportamento atual do código; não é uma spec aprovada para build. Evolução: `orq-projetos` (modelo e página), `orq-auth` (proteção da escrita).

## Problem Statement

Existe um CRUD parcial de projetos no back-end e um service no front-end, mas nenhuma tela consome os dados. Esta spec registra o contrato atual que o `orq-projetos` vai evoluir.

## Goals

- [x] Persistir e listar projetos no PostgreSQL.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Página `/projects` | Pertence ao `orq-projetos` (captura binding em `.specs/features/projetos/captures/projects.png`) |
| DELETE | Não existe hoje |

## Must never

Pending - as-built baseline: o usuário ainda não foi perguntado. O `orq-projetos` pergunta "o que nunca pode acontecer?" no Specify dele.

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

1. **PROJ-01** WHEN a client calls `GET /api/projects` THEN the API SHALL return every project as JSON with `id, titulo, tecnologias, descricao`.
2. **PROJ-02** WHEN a client calls `GET /api/projects/{id}` for an existing id THEN the API SHALL return that project.
3. **PROJ-03** IF the id does not exist THEN the API SHALL fail with HTTP 500 and the message "Experience not found".
4. **PROJ-04** WHEN a client calls `POST /api/projects` THEN the API SHALL save the body and return it, with no authentication and no validation.
5. **PROJ-05** WHEN a client calls `PUT /api/projects/{id}` THEN the API SHALL copy `id, titulo, tecnologias, descricao` from the body onto the stored project and save it.
6. **PROJ-06** WHEN the back-end starts THEN it SHALL insert one project "Sistema de Portfólio" into the database (`CommandLineRunner testarConexaoSupabase`).
7. **PROJ-07** The front-end service `getProjects()` SHALL call `GET http://localhost:8080/api/projects` and throw on a non-2xx status.

**Independent Test**: nenhum teste automatizado hoje.

## Known gaps

| Gap | Evidence | Owner |
| --- | --- | --- |
| Every boot inserts a duplicate project into the production DB (PROJ-06) | `PortfolioProfissionalApplication.java` | orq-projetos (remove; first slice) |
| `ProjectRepository extends JpaRepository<Project, Integer>` but `Project.id` is `Long`; controller/service take `Integer` | `projects/*` | orq-projetos |
| `update` copies `id` from the body: a PUT with another id saves a new row or overwrites another project | `ProjectService.update` | orq-projetos |
| Error text says "Experience not found"; 500 instead of 404 | `ProjectService.findById` | orq-projetos |
| Controller class name misspelled `PortfiolioProfisionalController` | `projects/controller` | orq-projetos |
| Model lacks what the binding capture draws: category (filter), image, repo/demo links, status, bilingual title/description (`*Pt`/`*En`, AD-003), technologies as a list | capture p.3 vs `Project.java` | orq-projetos |
| Fields are Portuguese (`titulo`, `descricao`) while `Experience` uses English names | `Project.java` vs `Experience.java` | orq-projetos (asks the user) |
| POST/PUT unauthenticated | controller | orq-auth |
| Front-end error message says "experiências" | `services/projectService.ts` | orq-projetos |

## Sources

- `back-end/.../projects/*`, `PortfolioProfissionalApplication.java`, `front-end/src/services/projectService.ts`, `front-end/src/types/Project.ts` at commit 22073c8
