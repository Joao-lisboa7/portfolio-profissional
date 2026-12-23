# Dashboard de Estatísticas Specification

**Approved**: 2026-12-23 - user: "Item 'Outros projetos' (Recomendado)"

**Status**: implemented (2026-12-23, 0d930a2). Evolui `../statistics/spec.md` (STAT-01..18).

## Problem Statement

A página `/statistics` mostra números e listas, sem gráficos, e um recrutador não lê ritmo, consistência, stack e uso de IA em 30 segundos. O BFF descarta dados úteis da WakaTime e devolve zeros ou dados parciais quando algo falha.

## Goals

- [x] Um dashboard com KPIs no topo e gráficos de consistência, timeline, IA e stack.
- [x] Todo número exibido vem de dado entregue pela WakaTime, e os blocos de tempo fecham entre si.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Melhor dia, dia da semana e "codando desde" | não marcados em Q5 |
| Custos, tokens, sessões e modelos de IA; máquinas; branches | dado sensível ou fora do pedido |
| Histórico gravado em banco, metas (`goals`) | não pedido |
| Navbar do site a 360px (ícones de e-mail e usuário fora da tela) | pendência do orq-uxui, aceita em Q16 |
| Instalar plugins de tracking em outros agentes | configuração da máquina, não do portfólio |

## Must never

| # | Must never | Criterion |
| --- | --- | --- |
| N1 | a chave da WakaTime chegar ao navegador | DASH-11 |
| N2 | um nome de projeto não autorizado aparecer na resposta ou na página | DASH-09 |
| N3 | falha ou cálculo em andamento parecer "0 horas" | DASH-08 |
| N4 | número estimado, de exemplo ou parcial quando a fonte não entregou | DASH-06 |
- Q14 tecnologias novas no bloco Frameworks, depois da comparação com nomes reais: "Java (Recomendado)" (Bean Validation, Mockito, Jackson) - criteria DASH-23
- Q15 tecnologia com pouquíssimo uso: "Mínimo de 3 dias (Recomendado)" - criteria DASH-23
- Q16 navbar cortada a 360px, apontada pelo revisor de telas: "Aceitar e anotar (Recomendado)" - Out of Scope
- Q17 projetos autorizados que excedem a lista: "Item 'Outros projetos' (Recomendado)" - criteria DASH-34

## External behavior

| Behavior relied on | Verified by | Evidence |
| --- | --- | --- |
| `stats/{last_30_days,last_year,all_time}` answer 200 with totals, lists, `dependencies[]`, `best_day`, AI/human line counts, `status`, `is_up_to_date` | sandbox | 2026-12-22: três chamadas 200 |
| `stats` may serve an older snapshot with `status:"pending_update"` and `end` in the past, then refresh | sandbox | 2026-12-22: `last_30_days`, `end` dois dias atrás, depois `status:"ok"`. `202` não observado |
| `days_including_holidays` counts calendar days, not active days | sandbox | 2026-12-22: 30 em `last_30_days`, com 14 em `days_minus_holidays` |
| `summaries` accepts a 365-day window (~9 s, ~1 MB) and answers 400 for ~720 days | sandbox | 2026-12-22: `{"error":"Please try a smaller time range."}` |
| `insights/ai_days` and `insights/weekdays` answer 402 for `last_30_days` and `all_time`; 200 only for `last_year` | sandbox | 2026-12-22 |
| Totals differ between endpoints for the same window (stats 76h54 × summaries 93h14) | sandbox | 2026-12-22, causa não investigada |
| `all_time_since_today` returns `range.start_date` (2026-04-17) | sandbox | 2026-12-22 |
| `ai_model_breakdown[]` has `{name,lines,cost}`, no time or percent | sandbox | 2026-12-22 |
| `summaries` returns one item per requested day, zeroed for days without data, including days before the account's first data | sandbox | 2026-12-22: 365 itens para 365 dias pedidos (primeiro dado em 2026-04-17); 7 itens zerados para 2024-01-01..07 |
| Summaries name Java imports without the `org.` prefix (`springframework.web`, `junit.jupiter`, `hibernate.annotations`); no item in any list has a blank name | sandbox | 2026-12-23: 365 dias, 1563 itens de dependências |
| Auth works with `Basic base64(key)`, `Basic base64(key:)` and `Bearer` for a `waka_` key | sandbox | 2026-12-22 |
| Each daily summary item has `name`, `total_seconds`, `percent` in languages, projects, editors, operating_systems and dependencies; projects and editors also carry `ai_additions` and `human_additions` | sandbox | 2026-12-22: `summaries` de 2026-12-01 a 12-21 |

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Dia ativo, sequência e fuso | ativo = tempo acima de 0; datas no fuso da conta WakaTime; a sequência atual não quebra por hoje ainda estar zerado | `days_including_holidays` conta dias de calendário | y - Q13 delegated |
| Média diária | total ÷ dias ativos, rotulada "por dia ativo" | dias sem atividade antes de abril distorcem a média | y - Q13 delegated |
| Alcance do heatmap | todo o período em 30 dias e 1 ano; em "tudo", os últimos 365 dias | mais que um ano não cabe na tela | y - Q13 delegated |
| Frameworks medidos em dias, não em horas | dias em que a tecnologia apareceu | somar tempo de várias dependências do mesmo arquivo infla o número | y - Q13 delegated |
| Cache | em memória: 3 h para 30 dias, 12 h para 1 ano e tudo; perde-se ao reiniciar | spec legada 02 §3.4 | y - Q13 delegated |
| Projeto correspondente | nome na WakaTime igual, sem diferenciar maiúsculas, ao último segmento do `repoUrl` ou a um dos títulos | o modelo `Project` não tem campo WakaTime | y - Q13 delegated |
| Ir até o card | link `/projects#project-<id>`; exige acrescentar o `id` no `ProjectCard`, que é do orq-projetos (já na `main`) | Q6 pede o card | y - Q13 delegated |
| Itens antigos | mantêm-se cadeado em projetos privados, nota sobre IA com revisão humana, card compacto de editores e SOs | spec legada 03 | y - Q13 delegated |
| Commits | só após confirmação explícita | R6 | y - Q13 delegated |

**Open questions:** none.

## Answers

- R5 escopo e divisão (ROADMAP): "essa página deve ser reformulada aparentando um dashboard, podendo manter os elementos atuais mais relevantes. [...] Veja se o consumo da API atual supre os dados, se não, a api no backend deve ser ajustada após isso o inicio da reformulação frontend e inserção de gráficos. (Se necessário use alguma biblioteca). Passe as informação necessárias para o orquestrador que deve eleger dois subagentes um para o back e outro para o front" - criteria DASH-01, DASH-25
- R6 commits (ROADMAP): "Quando um slice, task, ou spec forem finalizados o agente não deve fazer o commit antes que eu confirme." - Assumptions
- Q1 spike somente GET na WakaTime: "Autorizo (Recomendado)" - Assumptions (evidência em External behavior)
- Q2 períodos do dashboard: "30 dias, 1 ano e tudo (Recomendado)" - superada por Q9, criteria DASH-01
- Q3 apresentação do uso de IA: "Destaque com contexto (Recomendado)" - criteria DASH-19, DASH-20, DASH-21
- Q4 nomes de projetos públicos: "Só os autorizados (Recomendado)" - criteria DASH-09, DASH-10
- Q5 blocos novos: "Consistência (Recomendado), Timeline (Recomendado), Frameworks (Recomendado)" (KPIs de contexto não marcado) - criteria DASH-14, DASH-15, DASH-16, DASH-17, DASH-18, DASH-23
- Q6 projeto correspondente a um do portfólio: "Link para /projects (Recomendado)" - criteria DASH-24
- Q7 falha ou cálculo em andamento: "Último dado + aviso (Recomendado)" - criteria DASH-07, DASH-08, DASH-30
- Q8 o que nunca pode acontecer: "Vazar a chave, Zeros como se fossem reais, Dados inventados" - criteria DASH-11, DASH-08, DASH-06
- Q9 períodos, sabendo que a conta só tem dados desde 17/04/2026: "Manter os três" - criteria DASH-01, DASH-26
- Q10 fonte dos números de tempo: "Soma dos dias (Recomendado)" - criteria DASH-02
- Q11 bloco Frameworks: "Lista curada (Recomendado)" - criteria DASH-23
- Q12 lista de ferramentas de IA (aberta): "Antes de confirmar é possível conectar o Wakatime ao Orca?" - criteria DASH-22
- Q13 pendências (plugin, ferramentas de IA, privacidade como 'nunca'): "Siga da maneira que você avaliar como melhor" - criteria DASH-22 / Must never N2 / Assumptions


## User Stories

### P1: BFF do dashboard ⭐ MVP

**User Story**: As a front-end, I want um contrato com séries e agregados prontos so that a página só desenhe.

**Acceptance Criteria**:

1. **DASH-01** WHEN a client calls `GET /api/wakatime` with `range` `last_30_days`, `last_year`, `all_time` or none THEN the API SHALL answer 200 for that range, using `last_30_days` when absent. (muda STAT-01)
2. **DASH-02** The API SHALL compute total time, timeline, heatmap, languages, projects, editors and operating systems by summing the daily summaries of the range.
3. **DASH-03** IF `range` has any other value THEN the API SHALL answer 400 without calling WakaTime.
4. **DASH-04** WHILE a range needs more than 365 days the API SHALL request the summaries in windows of at most 365 days.
5. **DASH-05** WHEN several clients request an uncached range at the same time THEN the API SHALL fetch it from WakaTime once.
6. **DASH-06** IF any call that feeds a displayed number fails THEN the API SHALL discard the whole fetch and serve no partial result. (muda STAT-05)
7. **DASH-07** IF a fetch fails and a previous snapshot of the range exists THEN the API SHALL serve it with `isStale` true and its original `updatedAt`. (muda STAT-05)
8. **DASH-08** IF a fetch fails or the key is empty and no snapshot exists THEN the API SHALL answer 502 with no statistics body. (muda STAT-03, STAT-05)
9. **DASH-09** The API SHALL send a project name only when it equals, ignoring case, an entry of `WAKATIME_PUBLIC_PROJECTS`, and an empty list SHALL publish no name. (muda STAT-07, STAT-08)
10. **DASH-10** The API SHALL add the time and percent of every other project into one item flagged `isPrivate`, serialized with that field name and without a translated label. (muda STAT-07)
11. **DASH-11** The API SHALL never include the WakaTime key in a response body or header. (mantém STAT-02)
12. **DASH-12** WHEN a snapshot is younger than 180 minutes for `last_30_days`, or 720 minutes for the other ranges, THEN the API SHALL serve it without calling WakaTime. (muda STAT-04)
13. **DASH-13** WHEN WakaTime reports `status` other than `ok` or `is_up_to_date` false THEN the API SHALL set `isSyncing` true.
14. **DASH-14** The API SHALL send one daily point per calendar day of the heatmap window, ordered by date, with total, coding, AI coding and other seconds. (muda STAT-11)
15. **DASH-15** WHILE `range` is `last_year` or `all_time` the API SHALL send the timeline as one point per month, in chronological order. (muda STAT-11)
16. **DASH-16** The API SHALL send active days, total days of the range, current streak and longest streak computed from the daily series.

**Independent Test**: testes do back-end com a WakaTime simulada, sem chamada real (AD-006).

### P1: Dashboard ⭐ MVP

**User Story**: As a recrutador, I want ver ritmo, consistência, stack e uso de IA de relance so that eu avalie o candidato em segundos.

**Acceptance Criteria**:

1. **DASH-17** The page SHALL show a calendar heatmap of daily time, with active days over total days, current streak and longest streak.
2. **DASH-18** The page SHALL show a stacked timeline of coding, AI coding and other time, by day for 30 days and by month for the other ranges.
3. **DASH-19** The page SHALL show four KPI cards: total time with active days, daily average per active day, AI share of added lines, and focus project. (muda STAT-16)
4. **DASH-20** WHERE the range has AI or human added lines the page SHALL show a donut of the two, the days with AI use and a note that AI is used under human review. (muda STAT-17)
5. **DASH-21** IF the range has no AI or human added lines THEN the page SHALL omit the donut and the AI KPI value SHALL read as unavailable, never 0%.
6. **DASH-22** The API SHALL list as AI tools only the editors with AI added lines, each with its percent of those lines. (muda STAT-06)
7. **DASH-23** The API SHALL send as frameworks only dependencies recognised by a curated list, grouped by technology, only those seen on at least 3 days of the range, ranked by days of use, at most 10.
8. **DASH-24** WHERE a public project matches a portfolio project the page SHALL render its name as a link to that project's card on `/projects`.
9. **DASH-25** The page SHALL list the top 7 languages plus an "other" item with summed time, up to 8 projects, the frameworks, and a compact card of editors and operating systems, with labels translated in PT and EN. (muda STAT-09, STAT-18)
10. **DASH-26** WHEN a visitor picks 30 days, 1 year or all time THEN the page SHALL fetch that range, starting on 30 days, with the selector exposed as a radio group with the checked option. (muda STAT-13)
11. **DASH-27** IF an older range answers after the visitor picked another THEN the page SHALL keep showing the last picked range.
12. **DASH-28** WHILE a fetch is pending the page SHALL show skeletons in the shape of the dashboard. (muda STAT-14)
13. **DASH-29** IF the request fails THEN the page SHALL show the error and a retry button, and no zeroed card. (muda STAT-15)
14. **DASH-30** WHERE the response is stale or syncing the page SHALL show a notice, and the page SHALL show the `updatedAt` date in a footer.
15. **DASH-31** IF a list or chart has no data THEN the page SHALL show an empty message in its place.
16. **DASH-32** The page SHALL offer the values of each chart as text reachable by keyboard and screen reader.
17. **DASH-33** WHILE the window is 360px wide the page SHALL stack blocks in one column, with only the heatmap scrolling horizontally.
18. **DASH-34** IF the authorized projects do not fit the 8 items of the project list THEN the API SHALL sum the ones that do not fit into one item flagged `isOther` without a name, and the page SHALL label it "other projects" in PT and EN, so the list adds up to 100%.

**Independent Test**: abrir `/statistics` contra o back-end ou mocks do contrato e trocar os três períodos.

## Known gaps

| Gap | Owner |
| --- | --- |
| A API não envia `Cache-Control` | estatisticas |
| Um snapshot obtido com a WakaTime ainda processando fica em cache por 3 h ou 12 h, e o aviso de sincronização dura junto | estatisticas |
| O KPI de projeto foco mostra o maior projeto autorizado, mesmo que o tempo privado seja maior | estatisticas |
| A URL da API está fixa em `http://localhost:8080` | orq-uxui (`apiClient` com `VITE_API_URL`) |
| Navbar do site a 360px corta os ícones de e-mail e usuário (Q16) | orq-uxui |
| Nomes longos de projeto quebram no meio da palavra em telas estreitas | estatisticas |
| O heatmap de 30 dias fica alinhado à esquerda no desktop | estatisticas |
| A biblioteca de gráficos levou o bundle de ~332 para ~469 kB (gzip); `/statistics` não é carregada sob demanda | estatisticas |
| Sem `WAKATIME_PUBLIC_PROJECTS` no `back-end/.env`, nenhum nome de projeto aparece | usuário (configuração) |

## Sources

- `research.md` - métricas, prioridades e lacunas
- `../statistics/spec.md` - contrato atual e known gaps
- `.specs/archive/legacy-specs/Statistics_Page/01–03` - blocos, KPIs, cache e estados (escritas pelo usuário)
