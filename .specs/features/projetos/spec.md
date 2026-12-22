# Projetos Specification

**Approved**: 2026-12-22 - user: "Aprovo, pode seguir"

**Status**: implemented (2026-12-22, 8fb51da). Vídeo acrescentado na S10. O banco de produção já está no formato novo; falta só a coluna `video_url` (`back-end/db/2026-12-22-projects-video.sql`).

## Problem Statement

O menu da home leva a `/projetos`, que não existe, e a API de projetos grava uma linha nova no banco de produção a cada boot. O visitante precisa de uma página que mostre os projetos, e a API precisa guardar o que essa página desenha sem corromper dados.

## Goals

- [x] O visitante abre `/projects` pela home, vê os projetos em PT ou EN e filtra por categoria.
- [x] A API guarda e devolve todos os campos do card, recusa cadastro inválido e nunca altera um projeto que não foi pedido.

## Out of Scope

| Feature | Reason |
| ------- | ------ |
| Login e proteção de POST/PUT | `orq-auth` (R2). Até essa entrega, a escrita continua aberta |
| Tela de cadastro e edição | Painel admin do `orq-auth` |
| Upload de imagem | O usuário escolheu URL no cadastro (Q10) |
| DELETE de projeto | Não existe hoje e não foi pedido |
| Destinos dos botões do CTA final | Q7: "Não coloque nada neles ainda" |
| Tokens, componentes compartilhados e `apiClient` do `orq-uxui` | Q1: a melhoria de UX/UI vem depois de todas as features (AD-007) |
| Executar o script de migração em produção | Só o usuário executa (Q4) |

---

## Must never

| # | Must never | Criterion |
| --- | --- | --- |
| N1 | Um PUT alterar outro projeto: editar o projeto X não pode sobrescrever nem criar o projeto Y | PRJ-08 |
| N2 | Um erro parecer lista vazia: se a API falhar, o visitante nunca vê "nenhum projeto" | PRJ-22 |

## External behavior

O PostgreSQL do projeto (Supabase) não é tocado por nenhum teste (AD-006).

| Behavior relied on | Verified by | Evidence |
| --- | --- | --- |
| O player embutido do YouTube toca sozinho quando mudo, e com som depois do clique | sandbox | 2026-12-22, Playwright em `/projects` com o vídeo `aqz-KE-bpKQ`: prévia tocando muda, expandido tocando com som |
| `i.ytimg.com/vi/<id>/hqdefault.jpg` devolve a miniatura do vídeo | test | PRJ-35 prova o endereço; se a imagem falhar, vale PRJ-18 |

## Assumptions & Open Questions

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Movimento reduzido | quem pede menos movimento no sistema vê a capa parada | acessibilidade; não muda nada para os demais | y - Q19 delegated |
| Outros campos além dos links | nenhum: os campos de PRJ-02 cobrem tudo o que o card mostra; `repoUrl` é o GitHub e `demoUrl` é o site publicado | campo sem uso na tela seria cadastro a mais | y - Q17 delegated |
- Q18 aprovar a spec incluindo textos, larguras e limites recomendados: "Aprovo, pode seguir" - criteria PRJ-11, PRJ-15, PRJ-29 / Assumptions
- Q19 pedido depois da entrega: "Eu gostaria de que fosse possível no lugar de uma imagem colocar um vídeo também, onde ficasse uma pré visualização e quando a pessoa clicasse o vídeo expandisse.É possível? Se sim, adicione essa funcionalidade e atualize as specs" - criteria PRJ-34, PRJ-36, PRJ-37 / AD-014
- Q20 origem dos vídeos: "YouTube" - criteria PRJ-33, PRJ-36
- Q21 como é a prévia: "Toca sozinha em loop" - criteria PRJ-34, PRJ-38
- Q22 como o vídeo é cadastrado: "Novo campo videoUrl (Recomendado)" - criteria PRJ-02, PRJ-35
- Q23 o banco e o script: "Eu limpei o banco pode seguir" - criteria PRJ-39
| Textos da página | os da tabela "Textos" abaixo | Q6 pediu texto real, revisado por você na spec | y - Q18 delegated |
| Larguras da tela | 3 colunas a partir de 1024px, 2 a partir de 640px, 1 abaixo disso; o hero empilha abaixo de 1024px | a captura só desenha 1440px | y - Q18 delegated |
| Limites do cadastro | título até 120 caracteres, descrição até 600, ano de 2000 a 2100 | o card comporta cerca de 5 linhas; sem limite, um texto longo quebra a grade | y - Q18 delegated |

**Open questions:** none - all resolved or logged above.

### Textos

| Onde | PT | EN |
| --- | --- | --- |
| Navbar e título do hero | Projetos | Projects |
| Linha acima do título | Portfólio // Projetos selecionados | Portfolio // Selected projects |
| Descrição do hero | Sistemas que projetei e construí de ponta a ponta: APIs, interfaces e integrações, do banco de dados à tela. | Systems I designed and built end to end: APIs, interfaces and integrations, from the database to the screen. |
| Botão do hero | Ver projetos | View projects |
| Painel: cabeçalho | Stack deste portfólio / [Full-stack] | This portfolio's stack / [Full-stack] |
| Painel: linhas | >> Java · Spring Boot; >> React · TypeScript · Tailwind CSS; >> PostgreSQL · Supabase | iguais |
| Painel: frase final | // Esta página é servida por esse sistema. | // This page is served by this system. |
| Filtro | Todos, Full-stack, Back-end, Front-end, Dados & IA | All, Full-stack, Back-end, Front-end, Data & AI |
| Contagem | 1 projeto / 6 projetos | 1 project / 6 projects |
| Status | Em desenvolvimento, Concluído, Arquivado | In development, Completed, Archived |
| Carregando | Carregando projetos... | Loading projects... |
| Erro / botão | Não foi possível carregar os projetos. / Tentar novamente | Could not load the projects. / Try again |
| Vazio | Nenhum projeto publicado ainda. | No projects published yet. |
| CTA: título | Quer saber mais? | Want to know more? |
| CTA: texto | Posso contar em detalhe como cada projeto foi pensado e construído. | I can walk you through how each project was designed and built. |
| CTA: botões | Entrar em contato, Ver experiências | Get in touch, View experience |

### Dimensões implícitas

- Validação: PRJ-10 a PRJ-12. Falha da API: PRJ-22 e PRJ-23. Falha da imagem: PRJ-18.
- Autorização e limite de requisições: fora do escopo, `orq-auth` (R2).
- Idempotência: repetir um PUT dá o mesmo resultado; repetir um POST cria outro projeto, como hoje.
- Concorrência: N/A porque só o admin escreve; vale a última gravação.
- Ciclo de vida: N/A porque não há exclusão nem expiração; "Arquivado" continua visível.
- Observabilidade: N/A porque os logs padrão do Spring bastam para esta API.
- Transições de status: N/A porque qualquer status pode mudar para qualquer outro.

## Answers

- R1 protótipos seguidos à risca ou só inspiração: "Seguir à risca (Recomendado) — As páginas são exportadas para captures/ e cada tela é comparada com elas. Os textos mudam para i18n PT/EN, e cada diferença em relação ao protótipo precisa da sua aprovação." - criteria PRJ-15, PRJ-25; refinada por Q5
- R2 quem cria conta e para quê: "Só admin (você) (Recomendado) — Sem cadastro público. Só você faz login, para criar e editar projetos e experiências (os POST/PUT que hoje estão abertos passam a ser protegidos). Os visitantes navegam sem conta." - Out of Scope
- Q1 a base do orq-uxui não está na main, como sigo: "Crie a tela de projetos baseado no desing atual do sistema, farei uma melhoria usando o orquestrador de UI/UX ao final da implementação de todas as features" - criteria PRJ-15 / AD-007
- Q2 rota da página: "/projects (Recomendado)" - criteria PRJ-13, PRJ-14
- Q3 nomes dos campos: "Inglês + Pt/En (Recomendado)" - criteria PRJ-02
- Q4 linhas que já existem na tabela: "Descartar e recadastrar (Recomendado)" - criteria PRJ-03
- Q5 como combinar o design atual com o protótipo: "Composição do protótipo (Recomendado)" - criteria PRJ-15 / AD-008
- Q6a cabeçalho e rodapé do protótipo: "Navbar atual, sem rodapé (Recomendado)" - criteria PRJ-15 / AD-009
- Q6 conteúdo do hero: "Layout igual, texto real (Recomendado)" - criteria PRJ-15, PRJ-16 / AD-010
- Q7 destino dos botões do CTA final: "Não coloque nada neles ainda" - criteria PRJ-26 / AD-011
- Q7a o que o visitante vê nesses botões: "Botões visíveis e desabilitados (Recomendado)" - criteria PRJ-26 / AD-011
- Q8 categorias do filtro: "Full-stack, Back, Front, Dados/IA (Recomendado)" - criteria PRJ-02, PRJ-19, PRJ-20 / AD-012
- Q9 status: "3 status, um só selo (Recomendado)" - criteria PRJ-02, PRJ-17 / AD-012
- Q10 imagens: "URL no cadastro (Recomendado)" - criteria PRJ-12, PRJ-18
- Q11 o que nunca pode acontecer: "PUT alterar outro projeto, Erro parecer lista vazia" - criteria PRJ-08, PRJ-22
- Q12 o código REF do card: "Remover" - criteria PRJ-17 / AD-012
- Q13 quando a borda vermelha aparece: "Status em desenvolvimento (Recomendado)" - criteria PRJ-27
- Q14 projeto sem um dos links: "Ocultar o botão (Recomendado)" - criteria PRJ-28
- Q15 ordem dos cards: "Ano mais recente (Recomendado)" - criteria PRJ-04
- Q16 campos obrigatórios: "Tudo, menos imagem e links (Recomendado)" - criteria PRJ-10, PRJ-11
- Q17 comentário ao revisar a spec: "Acho que seria interessante colocar no backend a opção de link para o github e link para o site se estiver publicado. Se houver outros campos faltantes também pode inserir no backend e no types.tsx do projects" - criteria PRJ-02, PRJ-12, PRJ-28, PRJ-32 / Assumptions

## User Stories

### P1: API de projetos confiável ⭐ MVP

**User Story**: As a dono do portfólio, I want uma API que guarde os dados do card so that a página mostre os meus projetos reais.

**Why P1**: sem ela não há dados corretos para a página, e cada boot suja a produção.

**Acceptance Criteria**:

1. **PRJ-01** WHEN the back-end starts THEN it SHALL leave the number of rows in `projects` unchanged.
2. **PRJ-02** The API SHALL represent a project as JSON with exactly `id`, `titlePt`, `titleEn`, `descriptionPt`, `descriptionEn`, `technologies` (list of strings, in the order saved), `category` (`FULLSTACK`, `BACKEND`, `FRONTEND` or `DATA_AI`), `status` (`IN_DEVELOPMENT`, `COMPLETED` or `ARCHIVED`), `year`, `imageUrl`, `repoUrl`, `demoUrl` and `videoUrl`.
3. **PRJ-03** WHEN the migration script runs on a database holding the old `projects` table with rows THEN the script SHALL leave a `projects` table with no rows and the schema the new model needs.
4. **PRJ-04** WHEN a client calls `GET /api/projects` THEN the API SHALL return every project ordered by `year` descending and, within a year, by `id` descending.
5. **PRJ-05** WHEN a client calls `GET /api/projects/{id}` for an existing id THEN the API SHALL return status 200 and that project.
6. **PRJ-06** IF a client calls GET or PUT on `/api/projects/{id}` with an id that does not exist THEN the API SHALL return status 404 with `detail` "Project not found" and save nothing.
7. **PRJ-07** WHEN a client calls `PUT /api/projects/{id}` with a valid body THEN the API SHALL replace every field of that project except `id` and return the saved project.
8. **PRJ-08** IF the body of a PUT carries an `id` different from the one in the path THEN the API SHALL update only the project in the path, leaving every other project and the number of projects unchanged.
9. **PRJ-09** WHEN a client calls `POST /api/projects` with a valid body THEN the API SHALL create a new project with a generated id, ignoring any `id` in the body.
10. **PRJ-10** IF a POST or PUT has a blank `titlePt`, `titleEn`, `descriptionPt` or `descriptionEn`, no technology, a blank technology, or no `category`, `status` or `year` THEN the API SHALL return status 400 naming the invalid field and save nothing.
11. **PRJ-11** IF a POST or PUT has a title over 120 characters, a description over 600, or a `year` outside 2000 to 2100 THEN the API SHALL return status 400 naming the invalid field and save nothing.
12. **PRJ-12** IF `repoUrl` or `demoUrl` is present and is not an `http://` or `https://` URL, or `imageUrl` is present and is neither such a URL nor a path starting with a single `/`, THEN the API SHALL return status 400 naming the invalid field and save nothing.
13. **PRJ-32** The front-end `Project` type in `front-end/src/types/Project.ts` SHALL declare the same fields as PRJ-02, with `imageUrl`, `repoUrl`, `demoUrl` and `videoUrl` accepting `null`.
14. **PRJ-33** IF `videoUrl` is present and is not the URL of a YouTube video (`watch?v=`, `youtu.be/`, `shorts/` or `embed/`) THEN the API SHALL return status 400 naming the field and save nothing.
15. **PRJ-39** WHEN the video script runs on a `projects` table already in the new format, once or more, THEN it SHALL add the `video_url` column and keep every project.

**Independent Test**: criar, listar, editar e buscar projetos por HTTP contra o banco de teste.

---

### P1: Ver os projetos ⭐ MVP

**User Story**: As a visitante, I want uma página com os projetos so that eu conheça o trabalho do João Pedro.

**Why P1**: é a entrega em si.

**Acceptance Criteria**:

1. **PRJ-13** WHEN a visitor uses the "Projetos" entry of the home menu THEN the site SHALL open `/projects`.
2. **PRJ-14** WHEN a visitor opens `/projects` THEN the site SHALL show the projects page with the site navbar titled `projects.navTitle`.
3. **PRJ-15** WHEN `/projects` finishes loading with projects at 1440px wide THEN the page SHALL show the hero, the filter bar, the card grid and the final call, in that order, composed as in `.specs/features/projetos/captures/projects.png` with the departures listed below.
4. **PRJ-16** WHEN a visitor uses the hero button "Ver projetos" THEN the page SHALL scroll to the filter bar and cards.
5. **PRJ-17** The card SHALL show the project's image, status badge, title, description, technologies in saved order, and year.
6. **PRJ-18** IF a project has no `imageUrl` or its image fails to load THEN the card SHALL show the default dark and gold background in place of the image.
7. **PRJ-27** WHILE a project has status `IN_DEVELOPMENT` the card SHALL have the red border and corners, and every other card the gold corners.
8. **PRJ-28** The card SHALL show a repository button only when `repoUrl` exists and a demo button only when `demoUrl` exists, each opening its URL in a new tab with `rel="noopener noreferrer"` and an accessible name that includes the project title.
9. **PRJ-21** WHILE the projects are loading the page SHALL show `projects.loading`.
10. **PRJ-22** IF the request for projects fails THEN the page SHALL show `projects.error` with a "Tentar novamente" button, and neither the empty message nor a project count.
11. **PRJ-23** WHEN a visitor uses "Tentar novamente" THEN the page SHALL request the projects again and show the cards if the request succeeds.
12. **PRJ-24** WHEN the API returns no projects THEN the page SHALL show `projects.empty` and no filter bar.
13. **PRJ-25** WHEN a visitor switches between ENG and POR THEN the page SHALL show its interface texts, project titles and descriptions in that language without requesting the projects again.
14. **PRJ-26** The final call SHALL show the buttons "Entrar em contato" and "Ver experiências" disabled and without a destination.
15. **PRJ-29** WHILE the window is narrower than 640px the page SHALL show the cards in one column, in two columns from 640px and in three from 1024px, with no horizontal scroll at 375px.

**Independent Test**: abrir a home, entrar em Projetos e ver os cards em PT e EN.

---

### P2: Filtrar por categoria

**User Story**: As a visitante, I want filtrar por categoria so that eu veja só o que me interessa.

**Why P2**: a página já serve sem o filtro, mas o protótipo o desenha.

**Acceptance Criteria**:

1. **PRJ-19** The filter bar SHALL list "Todos" first and then, in the order Full-stack, Back-end, Front-end, Dados & IA, only the categories that have at least one project.
2. **PRJ-20** WHEN a visitor chooses a category THEN the page SHALL show only that category's cards and mark that option as selected.
3. **PRJ-30** WHEN a visitor chooses "Todos" THEN the page SHALL show every card again.
4. **PRJ-31** The filter bar SHALL show the number of cards visible under the current filter.

**Independent Test**: escolher uma categoria e conferir os cards e a contagem.

### P2: Vídeo no card

**User Story**: As a visitante, I want assistir ao vídeo de um projeto so that eu o veja funcionando.

**Why P2**: pedido depois da entrega da página; o card já serve sem vídeo.

**Acceptance Criteria**:

1. **PRJ-34** WHILE the card of a project with `videoUrl` is on screen the card SHALL play the video in the cover, muted, in a loop and without controls; a project without `videoUrl` SHALL show no play button.
2. **PRJ-35** WHERE a project has a video the card SHALL show, until the preview plays, `imageUrl` as the cover, or the YouTube thumbnail when there is no `imageUrl`.
3. **PRJ-36** WHEN a visitor clicks the preview THEN the page SHALL open the video expanded over the page, playing with sound and the YouTube controls.
4. **PRJ-37** WHEN a visitor uses the close button, Esc or a click outside the player THEN the page SHALL close the expanded video and stop it.
5. **PRJ-38** WHERE the visitor's system asks for reduced motion the card SHALL keep the cover still, and the click SHALL still expand the video.

**Independent Test**: cadastrar um projeto com `videoUrl`, ver a prévia tocar, expandir e fechar.

---

## Differences from the source

| Source shows | Product shows | Confirmed |
| ------------ | ------------- | --------- |
| Fontes e cores próprias do protótipo | Cinzel, Inter e as cores que o site já usa | y - AD-008 |
| Cabeçalho com menu hambúrguer, "08MS", "ELDRITCH", "V4.2.0" | Navbar atual do site | y - AD-009 |
| Rodapé com métricas, versão, texto central e ícones | nada | y - AD-009 |
| Título "Legacy Protocols" em duas linhas e demais textos temáticos do hero | "Projetos" e textos reais da tabela "Textos" | y - AD-010 |
| "SYST_SECURE_AUTH" com ícone ao lado do botão | nada | y - AD-010 |
| Terminal com sequência de boot e barra "100%" | mesmo painel com a stack real, sem a barra | y - AD-010 |
| Textos do CTA final e botões ativos | textos reais e botões desabilitados | y - AD-011 |
| Categorias Engine, UI/UX, Systems, Protocol | Full-stack, Back-end, Front-end, Dados & IA; categoria sem projeto não aparece | y - AD-012 |
| Status Active, Stable, Archived, Legacy, repetido no rodapé do card | três status, só no selo da imagem | y - AD-012 |
| Card com imagem parada | vídeo do YouTube em loop com botão de play, quando o projeto tem `videoUrl` | y - AD-014 |
| "REF // 0X4F12" acima do título do card | nada | y - AD-012 |

## Known gaps

| Gap | Evidence | Owner |
| --- | --- | --- |
| O script de migração só foi provado em H2, não em PostgreSQL; o usuário recusou o teste em Docker | `back-end/db/2026-12-22-projects.sql` | usuário (backup antes de executar) |
| POST e PUT sem autenticação | `projects/controller/ProjectController.java` | orq-auth |
| Botões do CTA final sem destino (AD-011) | `components/projects/ProjectsCallToAction.tsx` | usuário define; orq-contatos cria `/contact` |
| URL da API fixa em `localhost:8080` e CORS só para `localhost:5173` | `services/projectService.ts`, `ProjectController.java` | orq-uxui (`apiClient`), deploy |
| A API trunca ano decimal, aceita o número do enum em `category`/`status`, não nomeia o campo quando o valor do enum é desconhecido e aceita URLs malformadas como `http://?` | `verification.md` Notes | orq-auth (formulário do painel admin) |
| A 375px os ícones da navbar saem da tela | `components/navbar/Navbar.tsx` | orq-uxui |

## Sources

- `.claude/agents/orq-projetos.md` e `.specs/ROADMAP.md` (R1, R2) - missão e decisões anteriores
- `.specs/features/projects-api/spec.md` e `.specs/features/home-menu/spec.md` - comportamento atual e Known gaps
- ![projects](captures/projects.png) - binding - página inteira com projetos, filtro em "All"; a margem branca e o selo "Made with Visily" não fazem parte do design
