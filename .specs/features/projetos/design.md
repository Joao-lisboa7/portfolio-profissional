# Projetos Design

**Spec**: `.specs/features/projetos/spec.md`
**Status**: Draft
**Reviewed**: review.md

---

## Architecture Overview

O back-end mantém as camadas atuais (controller, service, repository), com um record de entrada validado e separado da entidade. O front busca a lista uma vez, e a página filtra em memória, em código coberto pelo Vitest. A ordem dos cards vem da API.

```mermaid
sequenceDiagram
    actor V as Visitante
    participant P as Projects (page)
    participant S as projectService
    participant C as ProjectController
    participant D as projects (PostgreSQL)
    V->>P: abre /projects
    P->>S: getProjects()
    S->>C: GET /api/projects
    C->>D: findAllByOrderByYearDescIdDesc
    D-->>P: Project[]
    P-->>V: hero, filtro, cards, CTA
    V->>P: escolhe categoria
    P-->>V: filtra em memória, sem nova chamada
```

---

## Code Reuse Analysis

| Component | Location | How to Use |
| --- | --- | --- |
| `Navbar` | `front-end/src/components/navbar/Navbar.tsx` | título `projects.navTitle`; já define `document.title` |
| Padrão de página | `front-end/src/pages/statistics/Statistics.tsx`, `pages/about/about.css` | backdrop fixo, `main` centralizado, CSS por página, bloco de erro com `RefreshCw` |
| Escolha de idioma `*Pt`/`*En` | `front-end/src/pages/experiences/Experiences.tsx` | `i18n.language === 'pt'` |
| Enum como texto | `back-end/.../experience/model/Experience.java` | `@Enumerated(EnumType.STRING)` |
| `LuGithub` | `react-icons/lu` (já instalado) | ícone do repositório; os demais vêm de `lucide-react` |

---

## Components

Pacote do back-end: `back-end/src/main/java/br/com/joaolisboa/portfolio_profissional/projects/`.

### Back-end

- **`PortfolioProfissionalApplication`**: perde o bean `testarConexaoSupabase` e os imports dele (PRJ-01).
- **`enums/ProjectCategory`, `enums/ProjectStatus`**: os valores de PRJ-02.
- **`model/Project`**: entidade, serializada como resposta. Ver Data Models.
- **`dto/ProjectRequest`**: record com todos os campos de PRJ-02, menos `id`, e as anotações de `jakarta.validation`. `year` é `Integer`. As mensagens saem no ProblemDetail.
  - `technologies`: `@NotEmpty List<@NotBlank @Size(max = 255) String>`.
  - `repoUrl`, `demoUrl`: opcionais, `@Size(max = 2048)`, `@Pattern("(?i)^https?://\\S+$")`.
  - `imageUrl`: opcional, `@Size(max = 2048)`, `@Pattern("(?i)^(https?://\\S+|/(?!/)\\S*)$")`.
  - Texto vazio em um link é inválido; ausência é `null`.
- **`repository/ProjectRepository`**: `JpaRepository<Project, Long>` com `List<Project> findAllByOrderByYearDescIdDesc()`.
- **`service/ProjectService`**: `findAll()`, `findById(Long)`, `create(ProjectRequest)`, `update(Long, ProjectRequest)`. `findById` lança `ProjectNotFoundException`. `update` é `@Transactional`, carrega pelo id do caminho e copia os campos do record.
- **`controller/ProjectController`**: substitui `PortfiolioProfisionalController`, com as mesmas rotas, o mesmo `@CrossOrigin` e status 200 no POST, como hoje. Os corpos levam `@Valid`.
- **`controller/ProjectExceptionHandler`**: `@RestControllerAdvice(assignableTypes = ProjectController.class)`, estende `ResponseEntityExceptionHandler`. Mapeia `ProjectNotFoundException` para um ProblemDetail 404 com o `detail` de PRJ-06, e `MethodArgumentNotValidException` para 400 com a propriedade `errors` (`campo -> mensagem`; em lista, `technologies[0]`). Enum desconhecido ou JSON malformado segue o 400 padrão da classe base.
- **`back-end/pom.xml`**: `spring-boot-starter-validation`; em teste, `com.h2database:h2` e `maven-surefire-plugin` imprimindo os nomes dos testes.
- **`back-end/db/2026-12-22-projects.sql`**: script de migração, fora de `resources` para o Spring nunca o executar sozinho.

### Front-end

- **`types/Project.ts`**: `ProjectCategory`, `ProjectStatus` e `Project` (PRJ-32).
- **`services/projectService.ts`**: mantém `getProjects()` e a URL atual; corrige a mensagem de erro.
- **`pages/projects/Projects.tsx` + `projects.css`**: dono do estado (`projects`, `status: 'loading' | 'error' | 'ready'`, `category: ProjectCategory | 'ALL'`). O efeito não depende de `t` nem do idioma, então trocar o idioma não busca de novo (PRJ-25). "Tentar novamente" volta a `loading` e chama a mesma busca. Resposta que chega após desmontar é ignorada.
- **`components/projects/ProjectsHero.tsx`**: `{ onExplore: () => void }`. A página passa um `scrollIntoView` para a seção do filtro, que tem `scroll-margin-top` por causa da navbar fixa. Aparece em todos os estados.
- **`components/projects/ProjectFilter.tsx`**: `{ categories, selected, count, onSelect }`. Botões com `aria-pressed`; contagem por plural do i18next em `aria-live="polite"`.
- **`components/projects/ProjectCard.tsx`**: `{ project: Project }`. Imagem com `alt=""`, porque o título ao lado já a descreve. `onError` da imagem mostra o fundo padrão. `data-status` no card define a borda.
- **`components/projects/ProjectVideo.tsx` + `youtube.ts`**: prévia em iframe `youtube-nocookie.com`, montada só com o card na tela (`IntersectionObserver`), e `<dialog>` nativo para o vídeo expandido. O padrão de URL é o mesmo de `ProjectRequest`.
- **`components/projects/ProjectsCallToAction.tsx`**: sem props; dois `<button disabled>`. Aparece em todos os estados.
- **`routes.tsx`**: acrescenta `projects`. **`pages/home/home.tsx`**: troca o `href` de Projetos. **`pages/home/home.test.tsx`**: HOME-01 passa a esperar `/projects`.
- **`locales/en.json`, `pt.json`**: bloco `projects.*` com os textos da spec, em paridade.

---

## Data Models

Tabela `projects`. O script e a entidade descrevem as mesmas colunas, todas `NOT NULL`, menos as três URLs:

| Coluna | Tipo | Campo |
| --- | --- | --- |
| `id` | `bigint` identity (já existe) | `id` |
| `title_pt`, `title_en` | `varchar(120)` | `titlePt`, `titleEn` |
| `description_pt`, `description_en` | `varchar(600)` | `descriptionPt`, `descriptionEn` |
| `technologies` | `varchar(255) array` | `technologies`, `List<String>` com `@JdbcTypeCode(SqlTypes.ARRAY)` |
| `category`, `status` | `varchar(20)` | enums como texto, sem CHECK |
| `project_year` | `integer` | `year` (`YEAR` é palavra reservada no H2) |
| `image_url`, `repo_url`, `demo_url`, `video_url` (esta criada por `2026-12-22-projects-video.sql`) | `varchar(2048)` | idem |

**Script** (uma transação `BEGIN ... COMMIT`), nesta ordem:
1. `ALTER TABLE projects ADD CONSTRAINT projects_migrated_20261222 CHECK (id > 0)`. É a trava contra repetição: numa segunda execução a constraint já existe, o script falha aqui e nada é apagado. O `ddl-auto=update` da entidade antiga recria colunas, mas não remove essa constraint.
2. `DELETE FROM projects`.
3. Remove com `IF EXISTS` as colunas antigas e as novas, caso o back-end novo tenha subido antes e criado parte delas.
4. Acrescenta as colunas da tabela acima.

O script altera a tabela em vez de recriá-la, o que preserva permissões e políticas de RLS do Supabase.

**Ordem em produção (usuário):** parar o back-end antigo, executar o script, subir o novo. O cabeçalho do script avisa que nenhum worktree com o código antigo pode subir contra o Supabase depois da migração.

---

## Test Setup

`back-end/src/test/resources/application.properties` substitui o arquivo de produção no classpath de teste: H2 em memória com `MODE=PostgreSQL`, `ddl-auto=create-drop`, chave WakaTime falsa e nenhum `spring.config.import`. Todo `@SpringBootTest`, inclusive `PortfolioProfissionalApplicationTests`, passa a usar o H2 sem depender de alguém lembrar de um profile (AD-013).

- **API**: `@SpringBootTest` + `MockMvc`, com o contexto e o banco reais do teste.
- **Migração (PRJ-03)**: contexto com um banco H2 de nome próprio e `ddl-auto=none`. O `spring.sql.init` cria a tabela antiga com linhas e roda o script real. O teste confere zero linhas, a nulidade e o tamanho das colunas no `information_schema`, grava e relê um projeto pelo repositório, e roda o script de novo para provar que ele falha sem apagar esse projeto.
- **Front**: MSW em `onUnhandledFrame: 'error'`.

---

## Must never

| # | Mechanism |
| --- | --- |
| N1 | `ProjectRequest` não tem `id`, então o corpo não tem como apontar outro projeto. `ProjectService.update` carrega e grava só a entidade do id do caminho, e id inexistente lança antes de qualquer escrita |
| N2 | `Projects.tsx` guarda um único `status`. A mensagem de vazio e a contagem só são renderizadas em `ready`, estado que só uma resposta 2xx alcança; `getProjects()` lança em não-2xx e em falha de rede |

---

## Risks & Concerns

| Concern | Location (file:line) | Impact | Mitigation |
| ------- | -------------------- | ------ | ---------- |
| O build do front está vermelho no baseline: import `Menu`, arquivo `menu.tsx` | `front-end/src/pages/home/home.tsx:4` | nenhuma slice tem build verde | corrigido em commit próprio antes da S1, com autorização do usuário (o arquivo é do `orq-uxui`) |
| H2 não é PostgreSQL | `back-end/db/2026-12-22-projects.sql` | o script pode passar no teste e falhar em produção | risco aceito: o usuário recusou o teste em Docker. O script usa só SQL comum aos dois bancos, roda numa transação, e o cabeçalho pede backup da tabela antes |
| `ddl-auto=update` em produção | `back-end/src/main/resources/application.properties:13` | subir o back-end novo antes do script cria colunas pela metade | passo 3 do script; ordem documentada no cabeçalho dele |
| POST e PUT sem autenticação | `projects/controller` | qualquer um escreve se a API for publicada | `orq-auth` (R2); não publicar a API antes |
| URL da API fixa em `localhost:8080` e CORS só para `localhost:5173` | `front-end/src/services/projectService.ts:3` | a página só funciona em desenvolvimento, como as demais | `orq-uxui` traz o `apiClient` (AD-007) |

---

## Tech Decisions (only non-obvious ones)

| Decision | Choice | Rationale |
| --- | --- | --- |
| Banco de teste | H2 em modo PostgreSQL, não Testcontainers | a suíte roda sem Docker ligado; AD-013 |
| Tecnologias | coluna array, não tabela filha | preserva a ordem numa única leitura e escrita, sem N+1 |
| Filtro | no front, em memória | poucos projetos, lista já carregada, regra coberta pelo Vitest |
| Status e categoria sem CHECK | validação no enum | o `ddl-auto=update` não atualiza um CHECK quando o enum cresce |
