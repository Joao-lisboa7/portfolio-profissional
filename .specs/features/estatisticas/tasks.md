# Dashboard de Estatísticas Tasks

**Approved**: 2026-12-22 - user: "Pode seguir"

**Slice gate**: `cd back-end && rm -rf target/surefire-reports && ./mvnw -q test -Dtest='**/wakatime/**/*Test' -Dsurefire.failIfNoSpecifiedTests=false && grep -oh 'testcase name="DASH[^"]*' target/surefire-reports/*.xml && cd ../front-end && npx vitest run --reporter=verbose`
**Run back**: `cd back-end && rm -rf target/surefire-reports && ./mvnw -q test -Dtest='**/wakatime/**/*Test' -Dsurefire.failIfNoSpecifiedTests=false && grep -oh 'testcase name="DASH[^"]*' target/surefire-reports/*.xml`
**Run front**: `cd front-end && npx vitest run --reporter=verbose`
**Build**: `(cd front-end && npm run build); (cd front-end && npx vitest run); (cd back-end && ./mvnw -q test -Dtest='!PortfolioProfissionalApplicationTests' -Dsurefire.failIfNoSpecifiedTests=false)`

O lint fica fora do `Build` porque já está vermelho (STATE.md `## Testing`); nenhuma slice acrescenta erro, e a S6 fecha o de `Statistics.tsx`.

A ordem é back-end e depois front-end, como o usuário pediu (R5), em vez de fatias verticais. S1 a S5 são do agente-back; S6 a S10, do agente-front. Cada slice termina com revisão do diff, gate verde e parada para o usuário confirmar o commit (R6).

## Slices

- [x] **S1** Contrato novo somado a partir dos resumos diários, com os três períodos - DASH-01..04
  Where: `wakatime/client`, `wakatime/dto`, `wakatime/service`, `wakatime/controller`
- [x] **S2** Cache, falhas sem resultado parcial e estado de sincronização - DASH-05..08
- [x] **S3** Privacidade, chave e validade do cache - DASH-09..12
  Where: também `.env.example`, `application.properties` e o de teste (só acréscimos)
- [x] **S4** Sincronização, série diária, mensal e sequências - DASH-13..16
- [x] **S5** Ferramentas de IA e frameworks - DASH-22, DASH-23
  Antes de fechar: GET real, só com autorização do usuário, que compara o catálogo e devolve apenas rótulos e contagens
  Calcula também as linhas de IA, a participação e os dias com IA (campos de `ai` que a DASH-19..21 consome)
- [x] **S6** Página no contrato novo: seletor, carregando, erro e troca rápida de período - DASH-26..29
  Where: `types/Wakatime.ts`, `services/wakatimeService.ts`, `pages/statistics/**`, `locales/*.json`
- [x] **S7** KPIs e donut de IA - DASH-19..21
  Where: instala `recharts`; `components/wakatime/chart.tsx`
- [x] **S8** Heatmap, timeline empilhada e valores em texto - DASH-17, DASH-18, DASH-32
- [ ] **S9** Listas, link para o projeto, avisos e vazios - DASH-24, DASH-25, DASH-30, DASH-31
  Where: também `components/projects/ProjectCard.tsx` (orq-projetos)
- [ ] **S10** Layout em 360px - DASH-33

## Checks

**C1** - A 360px os blocos ficam em uma coluna e só o heatmap rola na horizontal (DASH-33)
Proof: browser captures/statistics-mobile.running.png

## Handoff

**Pausado em 2026-12-23 a pedido do usuário** ("salve o ponto em que estamos continuo a implementação depois"). S1, S2 e S3 commitadas; próximo passo: S4 (DASH-13..16), depois S5 (back) e S6 a S10 (front).

**Para retomar:** abrir um agente-back novo (`general-purpose`, background) com spec, design, a slice, STATE `## Testing` e as regras: só `wakatime/**`, testes `@Test` (parametrizado não aparece no grep do gate) com `@DisplayName "DASH-.."`, sem API real, sem `.env`, sem git. Revisar o diff, rodar o Slice gate, mostrar ao usuário e parar antes do commit (R6).

**Settled mid-build:** none

**Pendências:**
- DASH-02 só fecha com a S4 (heatmap e timeline saem vazios; sequências em 0; `isSyncing` fixo em false).
- S5 também calcula os campos de `ai`; antes de fechá-la, pedir autorização para o GET real dos nomes de dependências e conferir se vem item sem nome (hoje isso derruba a busca inteira).
- O usuário precisa pôr `WAKATIME_PUBLIC_PROJECTS` no `back-end/.env` real; sem isso nenhum nome de projeto aparece.
- `/statistics` fica quebrada contra este back-end até a S6.
- O front já tem `node_modules` (`npm ci`); o baseline `validate_tasks.py --execute` passou antes da S1.

**Dispatched:** revisor a frio do design, returned (review.md); agente-back S1, S2 e S3, returned
**Walked:** none
