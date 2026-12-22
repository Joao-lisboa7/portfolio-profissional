# Statistics (WakaTime) Specification

**Status**: as-built (baseline 2026-12-22). Documenta o comportamento atual do código e o que as specs legadas pediam e o código não faz. Não é uma spec aprovada para build. Evolução: `orq-estatisticas`.

## Problem Statement

A página de estatísticas mostra a atividade de programação do WakaTime para demonstrar consistência, stack e uso de IA. O back-end é o BFF: ele consolida três endpoints da WakaTime num contrato próprio. O front-end hoje mostra números e listas, sem os gráficos que a spec legada descrevia.

## Goals

- [x] Expor `GET /api/wakatime?range=last_30_days|all_time` sem vazar a chave.
- [ ] Apresentar os dados com gráficos e leitura rápida para recrutadores (gap, ver abaixo).

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Novos gráficos e layout | Pertence ao `orq-estatisticas` |

## Must never

| # | Must never | Criterion |
| --- | --- | --- |
| N1 | "Nunca expor `WAKATIME_API_KEY` ao cliente." (legacy spec 02 §1) | STAT-02 |
| N2 | "Projetos confidenciais/internos nunca devem expor nomes reais" (legacy spec 01 §2.D) | STAT-07 |

## External behavior

| Behavior relied on | Verified by | Evidence |
| --- | --- | --- |
| `GET /users/current/stats/{range}` returns `data` with `human_readable_total`, `total_seconds`, `daily_average`, `days_including_holidays`, `languages[]`, `projects[]`, `editors[]`, `operating_systems[]`, and `ai_additions`/`human_additions`... | assumed | blocks: `orq-estatisticas` confirma com uma chamada sandbox (curl com a chave do `.env`) antes do Specify dele |
| `stats/all_time` may answer `202` while processing | assumed | blocks: idem |
| `GET /users/current/summaries?start&end` accepts at most ~31 days per call (the code chunks by 30 days) | assumed | blocks: idem |
| `GET /users/current/insights/ai_days/{range}` returns `data.total_days` | assumed | blocks: idem; the code tolerates failure |
| Keys starting `waka_sec_`/`sec_` use `Bearer`, others `Basic base64(key:)` | assumed | blocks: idem |

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Spec descreve o código de `main` em 22073c8 | comportamento atual, inclusive defeitos | pedido do usuário (Q1) | y - Q1 delegated |

**Open questions:** blocks - the five `assumed` External behavior rows (stats fields, `202` while processing, summaries window limit, insights `total_days`, Bearer vs Basic auth) stay open until `orq-estatisticas` runs a sandbox call and records what it showed.

## Answers

- Q1 escopo do baseline: "Use a skill /tlc-spec-driven para criar as specs atuais do projeto use todos os códigos e artefatos atuais do projeto." - Assumptions

## User Stories

### P1: BFF WakaTime ⭐ MVP

**User Story**: As a front-end, I want um endpoint único e normalizado so that a página não fale com a WakaTime.

**Acceptance Criteria**:

1. **STAT-01** WHEN a client calls `GET /api/wakatime` without `range` THEN the API SHALL answer for `last_30_days`.
2. **STAT-02** The API SHALL send the WakaTime key only in the server-to-WakaTime `Authorization` header and never include it in any response body or header.
3. **STAT-03** IF `wakatime.api.key` is empty and no cached entry exists THEN the service SHALL throw and the controller SHALL answer HTTP 502.
4. **STAT-04** WHEN a range was fetched less than `wakatime.cache.ttl-minutes` (default 180) ago THEN the service SHALL return the cached response without calling WakaTime.
5. **STAT-05** IF a WakaTime call fails THEN the service SHALL return the last cached response for that range, or a degraded response with empty lists and zeroed overview.
6. **STAT-06** The response SHALL follow the contract `range, updatedAt, overview{totalTimeText,totalSeconds,dailyAverageText,dailyAverageSeconds,activeDays,topProject}, aiMetrics{hasAiData,aiAdditions,aiDeletions,humanAdditions,humanDeletions,aiSharePercent,aiActiveDays,tools[]}, languages[], projects[], timeline[], environment{editors[],operatingSystems[]}`.
7. **STAT-07** WHEN a project name contains any prefix from `WAKATIME_PRIVATE_PROJECTS` (case-insensitive) THEN the API SHALL omit its name and add its percent to a single `{name:"Projetos Privados", isPrivate:true}` item.
8. **STAT-08** The API SHALL set `overview.topProject` to the first non-private project, or `null` when none exists.
9. **STAT-09** The API SHALL return the top 7 languages and sum the rest into `"Outras"`.
10. **STAT-10** The API SHALL compute `aiSharePercent = aiAdditions / (aiAdditions + humanAdditions) × 100`, and 0 when the denominator is 0, and set `hasAiData` to whether that denominator is above 0.
11. **STAT-11** WHILE `range=last_30_days` the timeline SHALL hold one point per day; WHILE `range=all_time` it SHALL hold one point per `YYYY-MM` for the last 24 months.
12. **STAT-12** The API SHALL take `aiActiveDays` from insights `total_days`, falling back to counting summary days whose "AI Coding" category is above 0.

### P1: Página de estatísticas ⭐ MVP

**User Story**: As a recrutador, I want ver a atividade recente ou total so that eu avalie ritmo e stack.

**Acceptance Criteria**:

1. **STAT-13** The page SHALL start on `last_30_days`, and the "Last 30 days" / "All time" buttons SHALL refetch with the chosen range.
2. **STAT-14** WHILE a fetch is pending the page SHALL show pulse skeletons (3 cards and one panel).
3. **STAT-15** IF the fetch fails THEN the page SHALL show `statistics.error` and a retry button that refetches the same range.
4. **STAT-16** The page SHALL show three KPI cards: total time, daily average, active days (with the top project name as subtext, or `—`).
5. **STAT-17** WHERE `aiMetrics.hasAiData` is true the page SHALL show the AI panel with the share %, AI and human additions/deletions, and the tools list.
6. **STAT-18** The page SHALL list up to 8 languages as horizontal bars, up to 8 projects, 6 editors and 6 operating systems, each with time text and rounded percent, and an empty message when a list is empty.

**Independent Test**: `back-end/src/test/.../WakatimeServiceTest.java` covers STAT-03 (unnamed by ID).

## Known gaps

Gaps against the legacy specs (`.specs/archive/legacy-specs/Statistics_Page/01–03`) and defects:

| Gap | Evidence | Owner |
| --- | --- | --- |
| `all_time` timeline built from a `ConcurrentHashMap`: months come out in random order | `WakatimeService.mapResponse` | orq-estatisticas |
| No charts: AI × human donut, stacked timeline, consistency heatmap (legacy 03 blocks 2 and 5) | `Statistics.tsx` | orq-estatisticas |
| 3 KPI cards instead of 4; no AI-share KPI; top project has no link to its portfolio card (legacy 03 block 1) | `Statistics.tsx` | orq-estatisticas (link depends on orq-projetos) |
| `aiMetrics.tools` is a copy of `editors`, not AI tools | `WakatimeService` | orq-estatisticas |
| "Projetos Privados" has empty `timeText` and seconds are not summed; "Outras" has empty `timeText` | `WakatimeService` | orq-estatisticas |
| Labels "Projetos Privados"/"Outras" come from the back-end in Portuguese only (AD-003) | `WakatimeService` | orq-estatisticas |
| No `Cache-Control`, no `isSyncing` for HTTP 202, single TTL for both ranges (legacy 02 §3.4) | `WakatimeController` | orq-estatisticas |
| No `updatedAt` footer, no stale-data banner (legacy 03 §3) | `Statistics.tsx` | orq-estatisticas |
| `isPrivate` serializes as `private` (Jackson drops the `is`), so the front-end `isPrivate` is always undefined | `WakaTimeStatsResponse.Project` public field `isPrivate` | orq-estatisticas (confirm with a probe) |
| Range buttons have `role="radiogroup"` but no `role="radio"`/`aria-checked` | `Statistics.tsx` | orq-estatisticas |
| `set-state-in-effect` lint error | `Statistics.tsx:32` | orq-estatisticas |
| `AI +n` and `Human` labels are partially hardcoded | `Statistics.tsx` | orq-estatisticas |
| `WakatimeAllTimeDTO`/`WakatimeStatsDTO` are unused (the service parses `Map`) | `wakatime/dto` | orq-estatisticas |

## Sources

- `back-end/.../wakatime/*`, `front-end/src/pages/statistics/*`, `components/wakatime/*`, `services/wakatimeService.ts`, `types/Wakatime.ts` at commit 22073c8
- `.specs/archive/legacy-specs/Statistics_Page/01_m_tricas_dom_nio_e_contrato_de_dados_wakatime.md` - business metrics and JSON contract (user-authored)
- `.specs/archive/legacy-specs/Statistics_Page/02_especifica_o_de_implementa_o_back_end_wakatime.md` - BFF rules
- `.specs/archive/legacy-specs/Statistics_Page/03_especifica_o_de_implementa_o_front_end_wakatime.md` - page blocks and UX
