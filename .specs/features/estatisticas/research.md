# Estatísticas — pesquisa de partida (briefing para o orq-estatisticas)

Escrito em 2026-12-22 pela sessão principal, antes do Specify. É **fonte**, não spec: cada item que entrar na spec passa por pergunta ao usuário (R5/R6 no ROADMAP). Os campos da WakaTime vêm da documentação oficial (https://wakatime.com/developers), lida em 2026-12-22; o comportamento real com a chave do usuário ainda precisa do spike (os `External behavior` de `statistics/spec.md` continuam `assumed`).

## 1. O que a API da WakaTime oferece

| Endpoint | Campos úteis para um dashboard | Observações |
|---|---|---|
| `GET /users/current/stats/{range}` (ranges: `last_7_days`, `last_30_days`, `last_6_months`, `last_year`, `all_time`, `YYYY`, `YYYY-MM`) | `total_seconds`, `daily_average`, `best_day` (date, total_seconds, text), `days_including_holidays`, `days_minus_holidays`, `holidays`, `languages[]`, `projects[]`, `editors[]`, `operating_systems[]`, `categories[]`, **`dependencies[]`** (frameworks/bibliotecas), `machines[]`, `ai_additions`, `ai_deletions`, `human_additions`, `human_deletions`, `ai_sessions`, `ai_model_breakdown[]`, `is_up_to_date`, `percent_calculated`, `status` | Pode responder 202 enquanto calcula; no plano free, ranges ≥ 1 ano são calculados no primeiro pedido (checar `is_up_to_date`). Itens de lista: `name`, `total_seconds`, `percent`, `text`, `digital`, `hours`, `minutes`. |
| `GET /users/current/summaries?start&end` | por dia: `range.date`, `grand_total.total_seconds`, `grand_total.ai_additions/human_additions`, `categories[]`, `languages[]`, `projects[]`, `editors[]`, `dependencies[]`; topo: `cumulative_total`, `daily_average` | Base para heatmap, streak, dia da semana, evolução da stack. |
| `GET /users/current/insights/{type}/{range}` | `weekdays`, `days`, `ai_days`, `best_day`, `daily_average`, `languages`, `projects`, `editors`, `categories`, `machines`, `operating_systems` | Quais tipos são premium não está documentado: confirmar no spike. |
| `GET /users/current/all_time_since_today` | `total_seconds`, `text`, `daily_average`, `range.start_date` | Disponível no free. Bom para "codando desde ...". |
| `GET /users/current/goals` | metas, `chart_data` | Provavelmente fora de escopo. |
| Limite | < 10 req/s em média em 5 min; 429 (às vezes 302) | O cache atual de 180 min já protege. |

## 2. O que recrutadores valorizam (síntese)

Não há fonte que diga que recrutadores olham WakaTime em particular. As fontes sobre perfil GitHub e portfólio são opinião de praticantes, não dados. Convergem em:
1. **Consistência acima de volume**: padrão regular de atividade, sem rajadas seguidas de silêncio.
2. **Atividade recente**: o candidato está ativo e atualizado.
3. **Stack que corresponde à vaga**: linguagens e frameworks que provam as skills declaradas.
4. **Projetos concretos**: onde o tempo foi investido, com link para o trabalho.
5. **Leitura rápida**: o recrutador passa ~30 s. Os KPIs e gráficos principais ficam no topo, e os detalhes vêm depois.

Inferência para este dashboard, em ordem de prioridade (o orquestrador confirma com o usuário):

| Prioridade | Métrica | Por quê |
|---|---|---|
| Alta | Heatmap de consistência (dia a dia, estilo contribuições) + dias ativos / dias do período + streak atual e maior streak | Sinal nº 1 nas fontes |
| Alta | Linguagens (donut ou barras) + **frameworks/dependências** (Spring, React...) | Prova a stack declarada no currículo |
| Alta | Timeline de horas (diária em 30 dias, mensal em all_time), empilhada Coding × AI Coding | Mostra ritmo e tendência |
| Média | Projetos com tempo, com link para o card em `/projects` quando houver | Liga números a entregas |
| Média | IA × humano (linhas), sessões de IA | Engenharia assistida por IA é atual. O enquadramento é sensível ("produtividade com IA", não "a IA escreve tudo"): perguntar ao usuário |
| Média | Melhor dia, dia da semana mais produtivo, "codando desde" | Bons como KPI secundário |
| Baixa | Editores, SO, máquinas | Mantém compacto (um card pequeno) |
| Evitar destaque | Total bruto de horas sozinho | Lido como sinal fraco de skill |

## 3. O consumo atual supre? **Não totalmente.** O back-end deve ser ajustado primeiro.

O `WakatimeService` já chama `stats/{range}`, `summaries` e `insights/ai_days`, mas **descarta** dados úteis e tem defeitos:

| Necessidade do dashboard | Situação hoje | Ajuste no back-end |
|---|---|---|
| Heatmap / streak / dias da semana | `summaries` é lido, mas só vira `timeline`; em `all_time` vira mapa mensal **fora de ordem** (`ConcurrentHashMap`); `last_30_days` começa em `end.minusDays(30)` (31 dias) | Série diária ordenada (`daily[]`: date, totalSeconds, codingSeconds, aiCodingSeconds) + agregados `currentStreak`, `longestStreak`, `weekdays[]`; mensal ordenado em `all_time` |
| Frameworks | `dependencies` ignorado | Expor `dependencies[]` (top N, com tempo) |
| Melhor dia | `best_day` ignorado | Expor `overview.bestDay` |
| "Codando desde" / total histórico | `all_time_since_today` só como fallback | Expor `overview.sinceDate` (opcional) |
| Ferramentas de IA | `aiMetrics.tools` é cópia de `editors` | Derivar de `ai_model_breakdown` ou de editores com `ai_additions > 0`, ou remover |
| Rótulos | "Projetos Privados" e "Outras" vêm em PT e sem tempo | Back-end manda chave/flag (`isPrivate`, `isOther`) e soma de segundos; o front traduz |
| Estado de cálculo | `is_up_to_date`, `percent_calculated` ignorados | Expor `isSyncing` + `updatedAt` (já existe) para o rodapé |
| Mais períodos | só `last_30_days` e `all_time` | Avaliar `last_7_days` / `last_year` (pergunta ao usuário; cuidado com custo de `summaries` em ranges longos) |
| Testes | `WakatimeServiceTest` existe | Fixtures JSON da doc, sem chamar a API real (AD-006) |

## 4. Front-end: elementos atuais e biblioteca

- **Hoje** (`pages/statistics/Statistics.tsx`): 3 KPIs (tempo total, média diária, dias ativos + projeto foco), painel IA (texto), barras de linguagens (`LanguageBar`), lista de projetos, editores, SOs, seletor de período (2 botões) e estados de carregando/erro. Vale manter: os KPIs, as linguagens, os projetos, o seletor e os estados. Editores e SOs viram um card compacto.
- **Biblioteca sugerida**: os componentes de chart do shadcn (`npx shadcn add chart`, baseados em Recharts), porque o projeto já usa shadcn new-york e Tailwind 4. O heatmap fica como grid SVG/CSS próprio, já que o Recharts não tem heatmap. A alternativa é Recharts puro. É decisão do Design, e a skill `dataviz` deve ser lida antes do primeiro gráfico.
- Layout de dashboard: faixa de KPIs no topo, grid de cards (2–3 colunas no desktop, 1 no mobile) e o heatmap em largura total. Tema dark, dourado/âmbar e vermelho, títulos em Cinzel.

## Fontes

- WakaTime API docs: https://wakatime.com/developers
- https://dev.to/hexshift/what-recruiters-look-for-in-a-github-profile-and-how-to-optimize-yours-j0e
- https://underdog.io/blog/what-hiring-managers-look-for-on-github
- https://www.builtinchicago.org/2018/05/08/what-companies-look-for-on-github
- https://blogs.reskilll.com/?p=324
- https://dev.to/robp773/adding-dev-data-to-your-portfolio-5afk
- https://wakatime.com/blog/68-wakatime-2024-programming-stats
