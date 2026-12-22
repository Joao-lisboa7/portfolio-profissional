# STATE

## Decisions

### AD-001
- **Decision**: O repositório é um monorepo com `back-end/` (Spring Boot 4.1.1, Java 25, Spring Web MVC, Spring Data JPA, PostgreSQL no Supabase, `spring-dotenv`) e `front-end/` (React 19, Vite 8, TypeScript 6, Tailwind 4, shadcn `new-york`, react-router 7, react-i18next, lucide-react).
- **Reason**: É a stack que o portfólio quer demonstrar: full-stack Java + React.
- **Trade-off**: Dois builds e dois deploys separados (front estático, API Java).
- **Scope**: todas as features.
- **Date**: 2026-12-22
- **Status**: active

### AD-002
- **Decision**: O back-end é o BFF de integrações de terceiros (WakaTime hoje). Chaves de API vivem só no servidor (`.env`) e nunca chegam ao cliente.
- **Reason**: O front é estático e público; qualquer segredo nele vaza.
- **Trade-off**: Toda integração passa por um endpoint `/api/*` próprio, com cache e degradação no servidor.
- **Scope**: statistics, contatos, auth, toda integração futura.
- **Date**: 2026-12-22
- **Status**: active

### AD-003
- **Decision**: Todo texto de UI vem de `front-end/src/locales/en.json` e `pt.json` via `t()`, com 100% de paridade de chaves e nenhum valor vazio; chaves agrupadas pelo prefixo da página/feature (`projects.*`, `contact.*`, `auth.*`...). Dados vindos da API não são traduzidos no front. Conteúdo bilíngue do banco usa campos `*Pt`/`*En` (padrão de `Experience`).
- **Reason**: O site é bilíngue (ENG/POR na navbar). Absorve `.specs/archive/legacy-specs/restrictions/`.
- **Trade-off**: Toda string nova toca dois arquivos JSON compartilhados por todas as features.
- **Scope**: todo o front-end.
- **Date**: 2026-12-22
- **Status**: active

### AD-004
- **Decision**: O front-end testa com Vitest + Testing Library + jsdom (`src/**/*.test.tsx`, setup em `src/test/setup.ts`); chamadas HTTP são mockadas com MSW. O back-end testa com JUnit 5 + Spring Boot Test.
- **Reason**: Vitest reusa a config do Vite (alias `@/`, plugins); MSW mocka na camada de rede, sem acoplar o teste à implementação do service.
- **Trade-off**: Testes de front não exercitam CSS nem layout real; o que é visual é provado pelas pictures/screens da skill.
- **Scope**: todas as features.
- **Date**: 2026-12-22
- **Status**: active

### AD-005
- **Decision**: Cada entrega tem um agente orquestrador (`.claude/agents/orq-*.md`) que roda como sessão principal numa aba própria, em git worktree e branch próprios (`claude --agent orq-<feature> -w feat-<feature>`). O orquestrador constrói as slices; subagentes só pesquisam, revisam e verificam. Merge para `main` e `git push` são feitos só pelo usuário.
- **Reason**: O usuário quer comandar cada entrega em paralelo. User: "O orquestrador, slice a slice".
- **Trade-off**: Arquivos compartilhados (`routes.tsx`, `locales/*.json`, `Navbar.tsx`) podem gerar conflito de merge; cada orquestrador só acrescenta neles, e os conflitos ficam com o usuário.
- **Scope**: projetos, contatos, auth, uxui, estatisticas.
- **Date**: 2026-12-22
- **Status**: active

### AD-006
- **Decision**: Testes do back-end nunca tocam o banco Supabase real nem a API real da WakaTime. A feature que primeiro precisar de teste com JPA cria um profile de teste (H2 em modo PostgreSQL ou Testcontainers, decisão do design dela) e torna `PortfolioProfissionalApplicationTests` seguro.
- **Reason**: Hoje `contextLoads` sobe o contexto com o `.env` real e o `CommandLineRunner` grava um projeto no banco de produção a cada execução.
- **Trade-off**: Até lá, a suíte do back-end é rodada sem `PortfolioProfissionalApplicationTests`.
- **Scope**: back-end.
- **Date**: 2026-12-22
- **Status**: active

## Testing

- **Front-end (testes)**: `cd front-end && npx vitest run --reporter=verbose`. Cada teste é nomeado pelo ID do requisito: `it('PROJ-03 filters cards by category', ...)`. O reporter `verbose` imprime cada nome.
- **Back-end (testes)**: `cd back-end && ./mvnw test -Dtest='!PortfolioProfissionalApplicationTests' -Dsurefire.failIfNoSpecifiedTests=false`. Cada teste leva `@DisplayName("<ID> ...")`. Para o surefire imprimir os nomes, a feature que adicionar testes configura `surefire` com `reportFormat=plain`/`printSummary`, ou o `Run` line usa `grep` nos relatórios em `target/surefire-reports`. Nunca rodar `PortfolioProfissionalApplicationTests` (ver AD-006).
- **Build**: `cd front-end && npm run build` e `cd back-end && ./mvnw -q compile`. Ambos verdes em 2026-12-22.
- **Lint**: `cd front-end && npm run lint`. **Vermelho no baseline** (5 erros pré-existentes; ver `features/navbar-i18n/spec.md` Known gaps). Não entra no `**Build**:` line até o `orq-uxui` zerá-lo; nenhuma feature pode adicionar erros novos nos arquivos que toca.
- **Mocks**: HTTP no front via MSW (`msw/node` em `setupServer`); no back-end, `RestClient` da WakaTime com `MockRestServiceServer` ou servidor fake.
- **Browser**: Playwright MCP disponível para a walk e as pictures; dev server em `http://localhost:5173` (`npm run dev`), API em `http://localhost:8080`.

## Handoff

