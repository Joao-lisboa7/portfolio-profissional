# Navbar & i18n Specification

**Status**: as-built (baseline 2026-12-22). Documenta o comportamento atual do código; não é uma spec aprovada para build. Mudanças aqui passam por um orquestrador (`orq-uxui`; outros só acrescentam chaves de locale).

## Problem Statement

O portfólio é bilíngue (inglês/português) e toda página interna usa a mesma navbar fixa com título, voltar e seletor ENG/POR. Esta spec registra esse contrato compartilhado.

## Goals

- [x] Trocar o idioma de toda a UI sem recarregar a página.
- [x] Dar a cada página título e botão de voltar consistentes.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Persistir idioma escolhido / detectar idioma do navegador | Não existe hoje; decisão do `orq-uxui` |
| Ações dos ícones Mail/User | Não existe hoje; ver Known gaps |

## Must never

Pending - as-built baseline: o usuário ainda não foi perguntado. O `orq-uxui` pergunta "o que nunca pode acontecer?" no Specify dele.

## External behavior

None - i18n é local (`react-i18next` com recursos embutidos no bundle).

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Spec descreve o código de `main` em 22073c8 | comportamento atual, inclusive defeitos | pedido do usuário (Q1) | y - Q1 delegated |

**Open questions:** none - all resolved or logged above.

## Answers

- Q1 escopo do baseline: "Use a skill /tlc-spec-driven para criar as specs atuais do projeto use todos os códigos e artefatos atuais do projeto." - Assumptions

## User Stories

### P1: Trocar idioma ⭐ MVP

**User Story**: As a visitante, I want alternar entre inglês e português so that eu leia o portfólio no meu idioma.

**Acceptance Criteria**:

1. **I18N-01** The app SHALL start in English (`lng: 'en'`, `fallbackLng: 'en'`) on every page load.
2. **I18N-02** WHEN the visitor uses "POR" in the navbar THEN the app SHALL render every `t()` text from `locales/pt.json` and mark "POR" active (red background).
3. **I18N-03** WHEN the visitor uses "ENG" in the navbar THEN the app SHALL render every `t()` text from `locales/en.json` and mark "ENG" active.
4. **I18N-04** The files `locales/en.json` and `locales/pt.json` SHALL hold the same set of keys, none with an empty value.
5. **I18N-05** WHILE the language is `pt` the experiences page and card SHALL show the `positionPt`/`descriptionPt` fields of each experience, and the `*En` fields otherwise.

### P1: Navbar comum ⭐ MVP

**User Story**: As a visitante, I want uma barra fixa com título e voltar so that eu saiba onde estou e consiga retornar.

**Acceptance Criteria**:

1. **I18N-06** The navbar SHALL stay fixed at the top of the viewport and set `document.title` to its `title` prop.
2. **I18N-07** WHEN the visitor uses the back button AND the browser history has more than one entry THEN the navbar SHALL navigate back one entry.
3. **I18N-08** WHEN the visitor uses the back button AND the history has one entry THEN the navbar SHALL navigate to `/`.

**Independent Test**: nenhum teste automatizado hoje.

## Known gaps

| Gap | Evidence | Owner |
| --- | --- | --- |
| Mail and User icon buttons have no action and no accessible name | `Navbar.tsx` | orq-contatos (Mail → `/contact`), orq-auth (User → `/login`) |
| The language buttons have no `aria-pressed` and no `type="button"`; the group has no label | `Navbar.tsx` | orq-uxui |
| Chosen language is lost on reload and `<html lang>` never changes | `i18n.ts` | orq-uxui |
| Dependency `i18n` (unrelated package) and `cn` are in `package.json` but unused; `i18next` is used without being a direct dependency | `package.json` | orq-uxui |
| `npm run lint` fails with 5 errors at baseline: `no-explicit-any` in `Experiences.tsx:100` and `ExperienceCard.tsx:82`, `react-refresh/only-export-components` in `ui/button.tsx` and `ui/button-group.tsx`, `set-state-in-effect` in `Statistics.tsx:32` | `npm run lint` 2026-12-22 | orq-uxui (the first four), orq-estatisticas (Statistics) |
| Hardcoded UI strings outside locales: `"Technical skills"`, `"Soft skills"`, the aria-label `Tecnologias e práticas: ...` in About; `alt="Foto de João Pedro"` in FrameImg; route error/404 texts | `About.tsx`, `FrameImg.tsx`, `routes.tsx` | orq-uxui |

## Sources

- `front-end/src/components/navbar/Navbar.tsx`, `front-end/src/i18n.ts`, `front-end/src/locales/*.json` at commit 22073c8
- `.specs/archive/legacy-specs/restrictions/regras_e_restri_es_do_subagente_1_textos_e_locales.md` - regras de locale absorvidas em AD-003
