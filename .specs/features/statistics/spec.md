# Statistics (WakaTime) Specification

**Status**: as-built (baseline 2026-12-22). Documenta o comportamento atual do código e o que as specs legadas pediam e o código não faz. Não é uma spec aprovada para build. Evoluída por `../estatisticas/spec.md` (DASH-01..34), implementada em 0d930a2; os critérios abaixo refletem essa entrega.

## Problem Statement

A página de estatísticas mostra a atividade de programação do WakaTime para demonstrar consistência, stack e uso de IA. O back-end é o BFF: ele consolida três endpoints da WakaTime num contrato próprio. O BFF agrega os resumos diários da WakaTime e o front-end mostra um dashboard com gráficos.

## Goals

- [x] Expor `GET /api/wakatime?range=last_30_days|last_year|all_time` sem vazar a chave.
- [x] Apresentar os dados com gráficos e leitura rápida para recrutadores.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Regras detalhadas do dashboard | Estão em `../estatisticas/spec.md` |

## Must never

| # | Must never | Criterion |
| --- | --- | --- |
| N1 | "Nunca expor `WAKATIME_API_KEY` ao cliente." (legacy spec 02 §1) | STAT-02 |
| N2 | "Projetos confidenciais/internos nunca devem expor nomes reais" (legacy spec 01 §2.D) | STAT-07 |

## External behavior

| Behavior relied on | Verified by | Evidence |
| --- | --- | --- |
| Endpoints e formatos da WakaTime usados pelo BFF | sandbox | 2026-12-22 e 23, registrados em `../estatisticas/spec.md ## External behavior` |

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Spec descreve o código de `main` em 22073c8 | comportamento atual, inclusive defeitos | pedido do usuário (Q1) | y - Q1 delegated |

**Open questions:** none.

## Answers

- Q1 escopo do baseline: "Use a skill /tlc-spec-driven para criar as specs atuais do projeto use todos os códigos e artefatos atuais do projeto." - Assumptions

## User Stories

### P1: BFF WakaTime ⭐ MVP

**User Story**: As a front-end, I want um endpoint único e normalizado so that a página não fale com a WakaTime.

**Acceptance Criteria**:

1. **STAT-01** WHEN a client calls `GET /api/wakatime` without `range` THEN the API SHALL answer for `last_30_days`, and SHALL answer 400 to a range other than `last_30_days`, `last_year` or `all_time`. (DASH-01, DASH-03)
2. **STAT-02** The API SHALL send the WakaTime key only in the server-to-WakaTime `Authorization` header and never include it in any response body or header.
3. **STAT-03** IF `wakatime.api.key` is empty and no snapshot exists THEN the API SHALL answer 502 with no statistics body. (DASH-08)
4. **STAT-04** WHEN a snapshot is younger than 180 minutes for `last_30_days`, or 720 minutes for the other ranges, THEN the API SHALL serve it without calling WakaTime. (DASH-12)
5. **STAT-05** IF a WakaTime call fails THEN the API SHALL serve the previous snapshot marked `isStale`, or answer 502 when there is none. (DASH-06, DASH-07, DASH-08)
6. **STAT-06** The response SHALL follow the contract `range, updatedAt, isStale, isSyncing, overview, ai, languages[], projects[], frameworks[], daily[], timeline[], environment` of `dto/StatisticsResponse.java`. (DASH-02, DASH-13 to DASH-16)
7. **STAT-07** WHEN a project name is not an entry of `WAKATIME_PUBLIC_PROJECTS` (ignoring case) THEN the API SHALL omit its name and add it to one `isPrivate` item. (DASH-09, DASH-10)
8. **STAT-08** The API SHALL set `overview.topProject` to the first authorized project, or `null` when none exists. (DASH-09, DASH-34)
9. **STAT-09** The API SHALL return the top 7 languages and sum the rest into one item flagged `isOther` without a name. (DASH-25)
10. **STAT-10** The API SHALL compute `aiSharePercent = aiAdditions / (aiAdditions + humanAdditions) × 100`, and 0 when the denominator is 0, and set `hasAiData` to whether that denominator is above 0.
11. **STAT-11** The API SHALL send one daily point per calendar day of the heatmap window and, for `last_year` and `all_time`, a monthly timeline in chronological order. (DASH-14, DASH-15)
12. **STAT-12** The API SHALL count AI active days from the daily summaries. (DASH-20)

### P1: Página de estatísticas ⭐ MVP

**User Story**: As a recrutador, I want ver a atividade recente ou total so that eu avalie ritmo e stack.

**Acceptance Criteria**:

1. **STAT-13** The page SHALL start on 30 days and refetch when the visitor picks 30 days, 1 year or all time. (DASH-26, DASH-27)
2. **STAT-14** WHILE a fetch is pending the page SHALL show skeletons in the shape of the dashboard. (DASH-28)
3. **STAT-15** IF the fetch fails THEN the page SHALL show `statistics.error` and a retry button that refetches the same range.
4. **STAT-16** The page SHALL show four KPI cards: total time, daily average, AI share of added lines and focus project. (DASH-19, DASH-21, DASH-24)
5. **STAT-17** WHERE the range has AI or human added lines the page SHALL show the AI donut, the days with AI use and the AI tools. (DASH-20, DASH-22)
6. **STAT-18** The page SHALL list languages, up to 8 projects, the frameworks, editors and operating systems, with an empty message for an empty list. (DASH-23, DASH-25, DASH-31, DASH-34)

**Independent Test**: os testes `DASH-*` de `WakatimeApiTest.java` e `Statistics.test.tsx`.

## Known gaps

Gaps do baseline e o que os fechou (entrega até 0d930a2). Os que seguem abertos estão em `../estatisticas/spec.md ## Known gaps`.

| Gap | Fechado por | Owner |
| --- | --- | --- |
| `all_time` timeline built from a `ConcurrentHashMap`: months come out in random order | DASH-15, S1-S5 | orq-estatisticas |
| No charts: AI × human donut, stacked timeline, consistency heatmap (legacy 03 blocks 2 and 5) | DASH-17, DASH-18, DASH-20, b87ea56 e 36c1b33 | orq-estatisticas |
| 3 KPI cards instead of 4; no AI-share KPI; top project has no link to its portfolio card (legacy 03 block 1) | DASH-19, DASH-24, b87ea56 e a6f8d69 | orq-estatisticas (link depends on orq-projetos) |
| `aiMetrics.tools` is a copy of `editors`, not AI tools | DASH-22 | orq-estatisticas |
| "Projetos Privados" has empty `timeText` and seconds are not summed; "Outras" has empty `timeText` | DASH-10, DASH-25, DASH-34 | orq-estatisticas |
| Labels "Projetos Privados"/"Outras" come from the back-end in Portuguese only (AD-003) | DASH-10, DASH-25 | orq-estatisticas |
| No `Cache-Control`, no `isSyncing` for HTTP 202, single TTL for both ranges (legacy 02 §3.4) | parcial: DASH-12 e DASH-13; `Cache-Control` segue aberto | orq-estatisticas |
| No `updatedAt` footer, no stale-data banner (legacy 03 §3) | DASH-30, a6f8d69 | orq-estatisticas |
| `isPrivate` serializes as `private` (Jackson drops the `is`), so the front-end `isPrivate` is always undefined | DASH-10 | orq-estatisticas (confirm with a probe) |
| Range buttons have `role="radiogroup"` but no `role="radio"`/`aria-checked` | DASH-26 | orq-estatisticas |
| `set-state-in-effect` lint error | b87ea56 | orq-estatisticas |
| `AI +n` and `Human` labels are partially hardcoded | DASH-25 | orq-estatisticas |
| `WakatimeAllTimeDTO`/`WakatimeStatsDTO` are unused (the service parses `Map`) | removidos nesta entrega | orq-estatisticas |

## Sources

- `back-end/.../wakatime/*`, `front-end/src/pages/statistics/*`, `components/wakatime/*`, `services/wakatimeService.ts`, `types/Wakatime.ts` at commit 22073c8
- `.specs/archive/legacy-specs/Statistics_Page/01_m_tricas_dom_nio_e_contrato_de_dados_wakatime.md` - business metrics and JSON contract (user-authored)
- `.specs/archive/legacy-specs/Statistics_Page/02_especifica_o_de_implementa_o_back_end_wakatime.md` - BFF rules
- `.specs/archive/legacy-specs/Statistics_Page/03_especifica_o_de_implementa_o_front_end_wakatime.md` - page blocks and UX
