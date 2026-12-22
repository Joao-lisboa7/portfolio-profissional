# Experiences & Resume Specification

**Status**: as-built (baseline 2026-12-22). Documenta o comportamento atual do código; não é uma spec aprovada para build. Back-end: `orq-auth` protege a escrita. Front-end: `orq-uxui`.

## Problem Statement

A página de experiências mostra a trajetória profissional como uma linha do tempo de "capítulos" lida do back-end, com detalhe em modal, e embute o currículo em PDF no idioma ativo.

## Goals

- [x] Listar experiências profissionais vindas do banco, em PT e EN.
- [x] Permitir ler, baixar e abrir o currículo.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Tela de cadastro/edição de experiências | Pertence ao `orq-auth` (painel admin) |
| DELETE de experiência | Não existe hoje |

## Must never

Pending - as-built baseline: o usuário ainda não foi perguntado. `orq-auth` (escrita) e `orq-uxui` (tela) perguntam "o que nunca pode acontecer?" no Specify deles.

## External behavior

| Behavior relied on | Verified by | Evidence |
| --- | --- | --- |
| PostgreSQL (Supabase) persiste a tabela `Experience` com `ddl-auto=update` | production | `application.properties` aponta para `aws-1-ca-central-1.pooler.supabase.com`; observado pela leitura da config em 2026-12-22, sem chamada |

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Spec descreve o código de `main` em 22073c8 | comportamento atual, inclusive defeitos | pedido do usuário (Q1) | y - Q1 delegated |

**Open questions:** none - all resolved or logged above.

## Answers

- Q1 escopo do baseline: "Use a skill /tlc-spec-driven para criar as specs atuais do projeto use todos os códigos e artefatos atuais do projeto." - Assumptions

## User Stories

### P1: API de experiências ⭐ MVP

**User Story**: As a front-end, I want uma API REST de experiências so that a página liste a trajetória do banco.

**Acceptance Criteria**:

1. **EXP-01** WHEN a client calls `GET /api/experiences` THEN the API SHALL return every `Experience` as JSON with `id, company, positionPt, positionEn, seniorityLevel, descriptionPt, descriptionEn, startDate, endDate, current`.
2. **EXP-02** WHEN a client calls `GET /api/experiences/{id}` for an existing id THEN the API SHALL return that experience.
3. **EXP-03** IF `GET /api/experiences/{id}` names an id that does not exist THEN the API SHALL fail with HTTP 500 (`RuntimeException("Experience not found")`, no handler).
4. **EXP-04** WHEN a client calls `POST /api/experiences` with a body THEN the API SHALL save it and return the saved entity, with no authentication and no validation.
5. **EXP-05** WHEN a client calls `PUT /api/experiences/{id}` THEN the API SHALL overwrite every field of that experience from the body and return it.
6. **EXP-06** The API SHALL accept `seniorityLevel` only as `ESTAGIO`, `JUNIOR`, `PLENO` or `SENIOR`.
7. **EXP-07** The API SHALL allow CORS only from `http://localhost:5173`.

### P1: Linha do tempo ⭐ MVP

**User Story**: As a recrutador, I want ver as experiências em ordem com detalhe so that eu entenda a trajetória.

**Acceptance Criteria**:

1. **EXP-08** WHILE the request to `/api/experiences` is pending the page SHALL show a spinner with `experiences.loading`.
2. **EXP-09** IF the request fails THEN the page SHALL show `experiences.error` and `experiences.errorHint`.
3. **EXP-10** WHEN the API returns an empty list THEN the page SHALL show `experiences.noExperiences`.
4. **EXP-11** The page SHALL show experiences in API order, each labelled "Chapter" + roman numeral of its position (I, II, III...), alternating sides on screens from `md` up.
5. **EXP-12** WHEN the visitor uses a timeline card (click, Enter or Space) THEN the page SHALL open the detail modal for that experience.
6. **EXP-13** The detail modal SHALL list the description split on `.` as one bullet per sentence.
7. **EXP-14** WHEN the visitor presses Escape, uses the close button, or clicks the overlay THEN the modal SHALL close.
8. **EXP-15** WHERE `current` is true the page SHALL show `experiences.present` in place of the end date.

### P2: Currículo

**User Story**: As a recrutador, I want ler e baixar o currículo so that eu o anexe ao processo.

**Acceptance Criteria**:

1. **EXP-16** WHILE the language is `pt` the resume viewer SHALL load `/resumes/Joao-Pedro-Lisboa-Augusto-de-Brito-CV.pdf`, and `/resumes/João-Pedro-Lisboa-Resume.pdf` otherwise.
2. **EXP-17** The resume viewer SHALL zoom between 50% and 200% in steps of 25%, with a reset to 100%.
3. **EXP-18** The resume viewer SHALL offer "Download" (with `download` attribute) and "Open" (new tab) for the active PDF.
4. **EXP-19** IF the PDF fails to load THEN the viewer SHALL show `resume.error` and keep the Download/Open buttons usable.

**Independent Test**: nenhum teste automatizado hoje.

## Known gaps

| Gap | Evidence | Owner |
| --- | --- | --- |
| POST/PUT are unauthenticated; anyone can write | `ExperienceController` | orq-auth |
| Missing id answers 500, not 404 | `ExperienceService.findById` | orq-auth |
| No ordering: the API returns DB order, not by `startDate` desc | `ExperienceService.findAll` | orq-uxui (asks the user) |
| Dates show raw ISO (`2024-03-01`), not localized | `Experiences.tsx:861` | orq-uxui |
| API URL hardcoded `http://localhost:8080`; `VITE_API_URL` documented in README is ignored | `services/experienceService.ts` | orq-uxui (shared `apiClient` with `VITE_API_URL`) |
| `t(... as any)` breaks lint | `Experiences.tsx:100`, `ExperienceCard.tsx:82` | orq-uxui |

## Sources

- `back-end/.../experience/*`, `front-end/src/pages/experiences/*`, `components/experience-card/*`, `components/resume/*` at commit 22073c8
- `doc/prototypes.pdf` p.4 ("Battle Record") - reference for orq-uxui; whether it binds is asked in that feature's Specify
