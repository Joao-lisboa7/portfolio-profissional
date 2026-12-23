# Dashboard de Estatísticas Design

**Spec**: `.specs/features/estatisticas/spec.md`
**Status**: Approved
**Reviewed**: review.md

## Architecture Overview

Abordagem escolhida pelo usuário: chart do shadcn (Recharts) no front; no back, cliente, cálculo puro e cache separados.

```mermaid
sequenceDiagram
    Page->>Controller: GET /api/wakatime?range
    Controller->>Service: snapshot(Range)
    Service->>Service: cache válido? devolve
    Service->>Client: all_time_since_today (start_date, timezone)
    Service->>Client: summaries (janelas de até 365 dias)
    Service->>Client: stats/{range} (só status de sincronização)
    Service->>Aggregator: aggregate(range, days, today, publicNames)
    Service-->>Page: resposta (ou snapshot anterior com isStale, ou 502)
    Page->>Projects API: getProjects() (só para os links)
```

## Contract

```ts
type Range = 'last_30_days' | 'last_year' | 'all_time'
interface Slice { totalSeconds: number; percent: number }
interface Bucket { totalSeconds: number; codingSeconds: number; aiCodingSeconds: number; otherSeconds: number }
interface Statistics {
  range: Range; updatedAt: string; isStale: boolean; isSyncing: boolean
  overview: { totalSeconds: number; dailyAverageSeconds: number; activeDays: number; totalDays: number
              currentStreak: number; longestStreak: number; topProject: (Slice & { name: string }) | null }
  ai: { hasAiData: boolean; aiAdditions: number; humanAdditions: number; aiSharePercent: number | null
        aiActiveDays: number; tools: { name: string; aiAdditions: number; percent: number }[] }
  languages: (Slice & { name: string | null; isOther: boolean })[]
  projects: (Slice & { name: string | null; isPrivate: boolean; isOther: boolean })[]
  frameworks: { name: string; days: number }[]
  daily: ({ date: string } & Bucket)[]      // janela do heatmap
  monthly: ({ month: string } & Bucket)[]   // vazio em last_30_days
  environment: { editors: (Slice & { name: string })[]; operatingSystems: (Slice & { name: string })[] }
}
```

A API não envia textos de duração nem rótulos: o front formata segundos com `t()`. Campos antigos (`*Text`, `aiDeletions`, `humanDeletions`, `timeline`, `aiMetrics`) saem; o único consumidor é esta página.

## Code Reuse Analysis

| Existing | Location | How to Use |
| --- | --- | --- |
| `StatCard`, `LanguageBar`, `.statistics-panel` | `front-end/src/components/wakatime`, `pages/statistics/statistics.css` | KPIs, linguagens e cards |
| `getProjects()` | `front-end/src/services/projectService.ts` | só leitura, para os links |
| Teste de página com MSW e `router` | `front-end/src/pages/projects/Projects.test.tsx` | mesmo padrão |
| `buildAuthHeader`, leitura de env | `WakatimeService` | movidos para o cliente e o serviço |

## Components

### Back-end (`back-end/src/main/java/.../wakatime`)

- **`client/WakatimeClient`** (interface) + implementação `RestClient`: `AccountRange accountRange()`, `List<Day> summaries(LocalDate start, LocalDate end)`, `boolean syncing(Range)`. Converte JSON em records; connect timeout 5 s, read 30 s. Lança em qualquer status diferente de 200, em corpo sem `data` e quando o número de dias difere do pedido (DASH-06). `syncing` devolve `true` para 202 ou `status != ok` / `is_up_to_date` false, e `false` (com log) se a chamada falhar, porque não alimenta número.
- **`Day`** (record): `date`, `totalSeconds`, `codingSeconds` e `aiCodingSeconds` (das categorias), e listas `languages`, `projects`, `editors`, `operatingSystems`, `dependencies` de `Item(name, totalSeconds, aiAdditions, humanAdditions)`; as linhas são 0 onde a WakaTime não as envia.
- **`service/StatisticsAggregator`**: classe pura, `StatisticsResponse aggregate(Range, List<Day>, LocalDate today, Set<String> publicNames)`. Todas as regras de DASH-02, 09, 10, 14–16, 22, 23 e os limites de DASH-25.
  - Sequência atual: termina hoje, ou ontem se hoje está zerado.
  - `otherSeconds` = total − Coding − AI Coding, mínimo 0.
  - Linhas de IA e humanas: soma sobre os editores de cada dia (mesma base de `ai.tools`). Dia com IA: essa soma de linhas de IA acima de 0, ou tempo "AI Coding" acima de 0 (regra da spec legada 02).
  - Percentuais sobre a soma da própria lista. `ai.tools`: percentual sobre as linhas de IA dos editores listados.
  - Linguagens: as 7 maiores; o resto e a linguagem chamada `Other` vão para o item `isOther`.
  - Projetos: públicos por tempo; o item privado (`name` null) entra se tiver tempo; no máximo 8 itens no total; os públicos que não cabem somam num item `isOther` (`name` null) antes do privado (DASH-34).
  - `daily`: a janela inteira em 30 dias e 1 ano; os últimos 365 dias em tudo. KPIs, sequências e `monthly` usam todos os dias do período.
- **`service/FrameworkCatalog`**: mapa fixo tecnologia → padrões. Um padrão casa quando o nome, em minúsculas, é igual a ele ou começa por ele seguido de `.` ou `/`. Pacotes com hífen entram por nome exato, então `next-themes` não conta como Next.js nem `react-icons` como React. Conta dias distintos por tecnologia. Só entra tecnologia com 3 dias ou mais. A WakaTime entrega imports Java sem `org.`. Catálogo: Spring (`springframework`, `org.springframework`), JPA/Hibernate (`jakarta.persistence`, `hibernate`, `org.hibernate`), JUnit (`junit`, `org.junit`), Bean Validation (`jakarta.validation`), Mockito (`mockito`, `org.mockito`), Jackson (`fasterxml.jackson`, `com.fasterxml.jackson`, `tools.jackson`), React (`react`, `react-dom`), React Router (`react-router`, `react-router-dom`), Tailwind CSS (`tailwindcss`, `@tailwindcss`), Vite (`vite`, `@vitejs/plugin-react`), Vitest (`vitest`), shadcn/Radix (`radix-ui`, `@radix-ui`), i18next (`i18next`, `react-i18next`), Pandas (`pandas`), NumPy (`numpy`), FastAPI (`fastapi`), Flask (`flask`), Django (`django`), Express (`express`), Next.js (`next`), Angular (`@angular`), Vue (`vue`).
- **`service/WakatimeService`** (reescrito): cache por `Range` com `Clock` injetado; TTL 180/720 min; um lock por `Range` com nova checagem dentro dele (DASH-05); após falha, 60 s sem nova chamada àquele período (serve o snapshot com `isStale`, ou 502); sem chave, mesmo caminho de falha. "Hoje" é a data no fuso da conta. Janelas: 30 = hoje−29..hoje; ano = hoje−364..hoje; tudo = `start_date`..hoje em blocos de 365.
- **`controller/WakatimeController`**: converte `range` em `Range` (400 se inválido), 502 sem corpo quando o serviço não tem snapshot. CORS inalterado.
- DTOs como records em `dto/`; `WakatimeAllTimeDTO` e `WakatimeStatsDTO` saem.
- Config: acrescentar `WAKATIME_PUBLIC_PROJECTS` ao `.env.example`; o serviço deixa de ler `WAKATIME_PRIVATE_PROJECTS`; `wakatime.cache.ttl-minutes` passa a valer só para 30 dias e ganha `wakatime.cache.long-ttl-minutes`.

### Front-end

- `types/Wakatime.ts`, `services/wakatimeService.ts`: o contrato acima.
- `pages/statistics/useStatistics.ts`: guarda `{range, attempt, data | error}`; "carregando" é derivado de o resultado não ser do período e da tentativa atuais (o retry incrementa `attempt`), e respostas antigas são descartadas (DASH-27). Remove o erro de lint.
- `components/wakatime/`: `chart.tsx` (template do shadcn, fora de `components/ui`, que é do uxui), `RangeSelector` (inputs `radio` nativos), `KpiCards`, `ConsistencyHeatmap` (grade CSS própria, 5 níveis; rolagem só nela), `ActivityTimeline` (barras empilhadas), `AiDonut`, `Frameworks`, `ProjectsList`, `EnvironmentCard`, `ChartData` (tabela em `<details>` sob cada gráfico, DASH-32), `format.ts`, `projectLinks.ts`.
- `projectLinks.ts`: `matchProject(name, projects): number | null` (regra da spec). Se `getProjects()` falhar, não há link e nada mais muda.
- `components/projects/ProjectCard.tsx` (orq-projetos, mudança aprovada na spec): `id="project-<id>"` e um ref que faz `scrollIntoView` quando `window.location.hash` é o dele. Sem isso o link não rola, porque os cards chegam depois da navegação.
- Cores das séries como variáveis em `statistics.css`, escolhidas e validadas com a skill `dataviz` no build.
- Dependência nova: `recharts`, na versão que o template de chart do shadcn pedir.

## Must never

| # | Mechanism |
| --- | --- |
| N1 | A chave existe só no `WakatimeClient`, como header; `StatisticsResponse` não tem campo que a receba; exceções viram 502 sem corpo |
| N2 | O agregador só copia nome de projeto presente em `publicNames` (igualdade sem caixa); lista vazia publica nenhum; `topProject` sai da mesma lista filtrada; dependências saem só como rótulo do catálogo; branches e máquinas não são lidos |
| N3 | Não existe resposta "degradada": sem snapshot é 502, e a página mostra erro sem cards |
| N4 | O cliente lança em resposta parcial e o serviço descarta a busca inteira; `aiSharePercent` é `null` sem linhas; o front não tem dado de exemplo em produção |

## Risks & Concerns

| Concern | Location | Impact | Mitigation |
| --- | --- | --- | --- |
| `summaries` de 365 dias leva ~9 s | spike 2026-12-22 | primeira visita lenta após reinício | cache, lock por período, skeleton |
| Histórico do plano free além do que a conta tem não foi provado | External behavior | `all_time` pode falhar no futuro | falha inteira vira snapshot/erro, nunca total parcial |
| Nomes reais das dependências não foram vistos | spike 2026-12-22 | catálogo pode não reconhecer nada | antes de fechar a slice, pedir ao usuário um GET que compare o catálogo e devolva só rótulos reconhecidos e contagens |
| Recharts em jsdom tem tamanho zero | `front-end/src/test/setup.ts` | teste de gráfico vazio | `initialDimension` no container e `ResizeObserver` falso nos testes da página; asserções pela tabela |
| URL do back fixa em `localhost:8080` | `services/wakatimeService.ts`, `projectService.ts` | não funciona publicado | fora desta entrega (`apiClient` é do uxui) |
| Teste atual não tem ID | `WakatimeServiceTest` | não prova requisito | substituído pelos testes por ID |

## Tech Decisions

| Decision | Choice | Rationale |
| --- | --- | --- |
| Onde casar projeto com portfólio | no front | não acopla o módulo wakatime ao banco de projetos; testável no Vitest |
| Heatmap | grade própria | Recharts não tem heatmap |
| `Cache-Control` HTTP | não enviado | nenhum critério pede; o gap continua aberto |
