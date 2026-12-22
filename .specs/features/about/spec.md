# About Specification

**Status**: as-built (baseline 2026-12-22). Documenta o comportamento atual do código; não é uma spec aprovada para build. Mudanças aqui passam por `orq-uxui`.

## Problem Statement

A página "Sobre" apresenta quem é João Pedro: introdução com foto, origem acadêmica e profissional, habilidades técnicas e comportamentais e filosofia de trabalho. É conteúdo estático e traduzido.

## Goals

- [x] Apresentar perfil, formação e habilidades em PT e EN.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Conteúdo vindo do back-end | Hoje é estático em `locales/*` e no componente |

## Must never

Pending - as-built baseline: o usuário ainda não foi perguntado. O `orq-uxui` pergunta "o que nunca pode acontecer?" no Specify dele.

## External behavior

None - página estática, sem chamadas.

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Spec descreve o código de `main` em 22073c8 | comportamento atual, inclusive defeitos | pedido do usuário (Q1) | y - Q1 delegated |

**Open questions:** none - all resolved or logged above.

## Answers

- Q1 escopo do baseline: "Use a skill /tlc-spec-driven para criar as specs atuais do projeto use todos os códigos e artefatos atuais do projeto." - Assumptions

## User Stories

### P1: Conhecer o profissional ⭐ MVP

**User Story**: As a recrutador, I want ler um resumo do perfil e das habilidades so that eu avalie a aderência à vaga.

**Acceptance Criteria**:

1. **ABOUT-01** The about page SHALL show, in this order, four numbered sections: 01 intro (name, role, summary, portrait), 02 origin (academic and professional cards), 03 arsenal (technical and soft skills), 04 philosophy.
2. **ABOUT-02** The about page SHALL list three technical skill groups (software, data, product) with their tags and four soft skills (analytical, communication, collaboration, learning).
3. **ABOUT-03** WHEN the visitor uses the "trajectory" link in the intro THEN the page SHALL scroll to the section with id `origem`.
4. **ABOUT-04** The about page SHALL take every heading and paragraph from the `about.*` locale keys.

**Independent Test**: nenhum teste automatizado hoje.

## Known gaps

| Gap | Evidence | Owner |
| --- | --- | --- |
| `"Technical skills"`, `"Soft skills"` and the tag-list aria-label are hardcoded; skill tags (`Modelagem de dados`, `Requisitos`...) are Portuguese in both languages | `About.tsx:643,665,651,531-537` | orq-uxui |
| `foto_curriculo.JPG` is 2.6 MB and shipped unoptimized | `npm run build` output | orq-uxui |
| The prototype (doc/prototypes.pdf p.2, "Character Identification") differs from the current page | `doc/prototypes.pdf` | orq-uxui decides with the user whether it binds |

## Sources

- `front-end/src/pages/about/About.tsx`, `about.css`, `components/frame-img/*` at commit 22073c8
