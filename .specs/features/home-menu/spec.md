# Home & Menu Specification

**Status**: as-built (baseline 2026-12-22). Documenta o comportamento atual do código; não é uma spec aprovada para build. Mudanças aqui passam por um orquestrador (`orq-uxui`).

## Problem Statement

A home é a porta de entrada do portfólio: um "menu de jogo" sobre vídeo de fundo que leva às seções do site. Esta spec registra o que ela faz hoje, para que as features novas partam de um contrato conhecido.

## Goals

- [x] Apresentar nome e cargo e levar o visitante às seções do portfólio.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Redesenho da home | Pertence ao `orq-uxui` |
| Páginas de Projetos e Contato | Pertencem a `orq-projetos` e `orq-contatos` |

---

## Must never

Pending - as-built baseline: o usuário ainda não foi perguntado. O próximo orquestrador que alterar este módulo (`orq-uxui`) pergunta "o que nunca pode acontecer?" no Specify dele.

## External behavior

None - a home não chama back-end nem terceiros.

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Spec descreve o código de `main` em 22073c8 | comportamento atual, inclusive defeitos | pedido do usuário (Q1) | y - Q1 delegated |

**Open questions:** none - all resolved or logged above.

## Answers

- Q1 escopo do baseline: "Use a skill /tlc-spec-driven para criar as specs atuais do projeto use todos os códigos e artefatos atuais do projeto." - Assumptions

## User Stories

### P1: Navegar pelo menu ⭐ MVP

**User Story**: As a visitante, I want um menu com as seções do portfólio so that eu chegue ao que procuro.

**Acceptance Criteria**:

1. **HOME-01** The home page SHALL list five menu entries in this order with these destinations: About (`/about`), Projects (`/projetos`), Experience (`/experiences`), Statistics (`/statistics`), Contact (`/Contatos`).
2. **HOME-02** The home page SHALL show `home.name` as the menu title and `home.role` as its subtitle.
3. **HOME-03** The home page SHALL play `/video/Faiscas-de-Fogo-SnapYT.App.mp4` muted, in a loop, as background.
4. **HOME-04** WHEN a menu entry has an `href` starting with `http` THEN the menu SHALL open it in a new tab with `rel="noopener noreferrer"`.
5. **HOME-05** The home page SHALL render the navbar without the back button.

**Independent Test**: `src/pages/home/home.test.tsx` (HOME-01).

---

## Known gaps

| Gap | Evidence | Owner |
| --- | --- | --- |
| `/projetos` and `/Contatos` have no route; they render "Rota não encontrada" | `src/routes.tsx` | orq-projetos, orq-contatos (create `/projects`, `/contact` and update HOME-01) |
| `home.tsx` imports `components/menu/Menu` but the file is `menu.tsx`; it builds on Windows and breaks on case-sensitive filesystems (Linux/Vercel) | `src/pages/home/home.tsx:4` | orq-uxui |
| Menu ids are out of order (`1,2,4,5,3`) and the 404/error elements are plain untranslated `<p>` | `src/routes.tsx` | orq-uxui |
| Hover state is mouse-only (`onMouseEnter`); keyboard focus gets no highlight | `src/components/menu/menu.tsx` | orq-uxui |

## Sources

- `front-end/src/pages/home/home.tsx`, `front-end/src/components/menu/menu.tsx`, `front-end/src/routes.tsx` at commit 22073c8
