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

### AD-007
- **Decision**: A entrega de projetos não espera a base do `orq-uxui`: a tela usa o design atual do site, e a melhoria de UX/UI roda depois de todas as features.
- **Reason**: Pergunta: "A base do orq-uxui ainda não está na main, e esta entrega depende dela. Como sigo?" User: "Crie a tela de projetos baseado no desing atual do sistema, farei uma melhoria usando o orquestrador de UI/UX ao final da implementação de todas as features".
- **Trade-off**: O `orq-uxui` precisará trocar os estilos e o `fetch` da página pelos tokens e pelo `apiClient`. Substitui, na prática, a ordem de ondas do ROADMAP.
- **Scope**: projetos, uxui; afeta a ordem de contatos e estatisticas
- **Date**: 2026-12-22
- **Status**: active (AD-007)

### AD-008
- **Decision**: A página de projetos segue a composição de `projects.png` com a navbar, as fontes, as cores e os botões atuais do site.
- **Reason**: Pergunta: como combinar "design atual do sistema" com o protótipo à risca? User: "Composição do protótipo (Recomendado)".
- **Trade-off**: A comparação com a captura julga seções, ordem e layout, não fonte nem cor.
- **Scope**: projetos
- **Date**: 2026-12-22
- **Status**: active (AD-008)

### AD-009
- **Decision**: A página de projetos usa a Navbar atual e não tem rodapé.
- **Reason**: Pergunta: o que fazer com o cabeçalho e o rodapé de métricas fictícias do protótipo? User: "Navbar atual, sem rodapé (Recomendado)".
- **Trade-off**: Dois blocos do protótipo ficam de fora.
- **Scope**: projetos
- **Date**: 2026-12-22
- **Status**: active (AD-009)

### AD-010
- **Decision**: O hero de projetos mantém o layout do protótipo com textos reais; `SYST_SECURE_AUTH` sai.
- **Reason**: Pergunta: que conteúdo usar no hero? User: "Layout igual, texto real (Recomendado)".
- **Trade-off**: Perde o tom temático do protótipo.
- **Scope**: projetos
- **Date**: 2026-12-22
- **Status**: active (AD-010)

### AD-011
- **Decision**: O CTA final de projetos mostra os dois botões desabilitados e sem destino.
- **Reason**: Pergunta: para onde os botões levam? User: "Não coloque nada neles ainda". Pergunta: o que o visitante vê por enquanto? User: "Botões visíveis e desabilitados (Recomendado)".
- **Trade-off**: O bloco não leva a lugar nenhum até o usuário definir os links.
- **Scope**: projetos, contatos
- **Date**: 2026-12-22
- **Status**: active (AD-011)

### AD-012
- **Decision**: Projetos têm categoria (Full-stack, Back-end, Front-end, Dados & IA) e status (Em desenvolvimento, Concluído, Arquivado) em listas fixas. O status aparece só no selo da imagem, e o card não tem REF.
- **Reason**: Pergunta: quais categorias? User: "Full-stack, Back, Front, Dados/IA (Recomendado)". Pergunta: quais status? User: "3 status, um só selo (Recomendado)". Pergunta: o que o REF representa? User: "Remover".
- **Trade-off**: Categoria ou status novo exige mudança de código.
- **Scope**: projetos, auth (painel admin)
- **Date**: 2026-12-22
- **Status**: active (AD-012)

### AD-013
- **Decision**: Os testes de back-end com banco usam H2 em memória no modo PostgreSQL, configurado em `back-end/src/test/resources/application.properties`, que substitui o `application.properties` de produção no classpath de teste.
- **Reason**: Cumpre a AD-006 sem Docker e sem profile: nenhum `@SpringBootTest` alcança o Supabase, mesmo que alguém esqueça uma anotação.
- **Trade-off**: H2 não é PostgreSQL; o que só o PostgreSQL faz não é provado pela suíte. Chave nova em `application.properties` de produção precisa de um valor de teste no arquivo de teste.
- **Scope**: back-end.
- **Date**: 2026-12-22
- **Status**: active (AD-013)

### AD-014
- **Decision**: Um projeto pode ter um vídeo do YouTube (`videoUrl`). O card o toca mudo e em loop, e o clique o expande com som.
- **Reason**: Pergunta: de onde vêm os vídeos? User: "YouTube". Pergunta: como é a prévia? User: "Toca sozinha em loop". Pergunta: como é cadastrado? User: "Novo campo videoUrl (Recomendado)".
- **Trade-off**: Cada prévia carrega um player do YouTube; por isso ela só existe enquanto o card está na tela.
- **Scope**: projetos, auth (painel admin)
- **Date**: 2026-12-22
- **Status**: active (AD-014)

### AD-015
- **Decision**: Gráficos usam o chart do shadcn (Recharts). Enquanto o `orq-uxui` não o promover, o wrapper fica em `components/wakatime/chart.tsx`.
- **Reason**: Pergunta: como desenhar os gráficos? User: "Chart do shadcn (Recomendado)".
- **Trade-off**: Uma dependência a mais no bundle.
- **Scope**: estatisticas, uxui, auth
- **Date**: 2026-12-22
- **Status**: active (AD-015)

## Testing

- **Front-end (testes)**: `cd front-end && npx vitest run --reporter=verbose`. Cada teste é nomeado pelo ID do requisito: `it('PROJ-03 filters cards by category', ...)`. O reporter `verbose` imprime cada nome.
- **Back-end (testes)**: `cd back-end && ./mvnw test -Dtest='!PortfolioProfissionalApplicationTests' -Dsurefire.failIfNoSpecifiedTests=false`. Cada teste leva `@DisplayName("<ID> ...")`. Os nomes saem nos XML de `target/surefire-reports`; o `Run` line apaga a pasta, roda os testes e lista os nomes com `grep -oh 'testcase name="PRJ[^"]*'` (modelo em `features/projetos/tasks.md`). Todo teste usa H2 (AD-013). Nunca rodar `PortfolioProfissionalApplicationTests` (ver AD-006).
- **Build**: `cd front-end && npm run build` e `cd back-end && ./mvnw -q compile`. Ambos verdes em 2026-12-22.
- **Lint**: `cd front-end && npm run lint`. **Vermelho no baseline** (5 erros pré-existentes; ver `features/navbar-i18n/spec.md` Known gaps). Não entra no `**Build**:` line até o `orq-uxui` zerá-lo; nenhuma feature pode adicionar erros novos nos arquivos que toca.
- **Mocks**: HTTP no front via MSW 3 (`msw/node` em `setupServer`, com `onUnhandledFrame: 'error'`); no back-end, `RestClient` da WakaTime com `MockRestServiceServer` ou servidor fake.
- **Browser**: Playwright MCP disponível para a walk e as pictures; dev server em `http://localhost:5173` (`npm run dev`), API em `http://localhost:8080`. Antes de gravar qualquer dado de exemplo, confirme que a porta está livre: um back-end do usuário na 8080 pode estar ligado ao Supabase. Para subir a API em H2, sem tocar no Supabase: `cd back-end && ./mvnw spring-boot:test-run -Dspring-boot.run.main-class=br.com.joaolisboa.portfolio_profissional.PortfolioProfissionalApplication`.

## Handoff

