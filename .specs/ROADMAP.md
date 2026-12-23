# ROADMAP

O que falta para o portfólio ficar completo: cinco entregas, cada uma com um orquestrador próprio. Como os orquestradores trabalham: [ORCHESTRATION.md](ORCHESTRATION.md). Decisões de projeto: [STATE.md](STATE.md).

## Entregas

| # | Entrega | Orquestrador | Pasta da spec | Branch / worktree | Onda | Depende de |
|---|---|---|---|---|---|---|
| 1 | Melhoria de UX/UI | `orq-uxui` | `.specs/features/uxui/` | `feat-uxui` | 1 | — |
| 2 | Frontend de projetos (entregue em 2026-12-22, aguardando merge) | `orq-projetos` | `.specs/features/projetos/` | `feat-projetos` | 2 | slice de base do uxui na `main` |
| 3 | Página de contatos | `orq-contatos` | `.specs/features/contatos/` | `feat-contatos` | 2 | slice de base do uxui na `main` |
| 4 | Apresentação dos dados em Estatísticas (entregue em 2026-12-23, aguardando merge) | `orq-estatisticas` | `.specs/features/estatisticas/` | `feat-estatisticas` | 2 | slice de base do uxui na `main` |
| 5 | Registro/Login | `orq-auth` | `.specs/features/auth/` | `feat-auth` | 3 | modelo de projetos do `orq-projetos` na `main` |

As ondas são uma recomendação. Na onda 1, o `orq-uxui` entrega primeiro a slice de base (tokens, componentes compartilhados e `apiClient` com `VITE_API_URL`) e você faz o merge. Na onda 2, as três páginas rodam em paralelo enquanto o uxui segue polindo Home, About e Experiences. Na onda 3 entra o auth, que protege a escrita do modelo de projetos já evoluído.

## Como abrir cada orquestrador (uma aba de terminal por entrega, na raiz do repo)

```
claude --agent orq-uxui         -w feat-uxui
claude --agent orq-projetos     -w feat-projetos
claude --agent orq-contatos     -w feat-contatos
claude --agent orq-estatisticas -w feat-estatisticas
claude --agent orq-auth         -w feat-auth
```

O `-w` cria um git worktree isolado com branch própria. O `--agent` faz do orquestrador a sessão principal, o que permite a ele abrir subagentes. Para retomar depois: abra `claude --agent orq-<x>` dentro da pasta do worktree. O orquestrador reconstrói o estado a partir de `.specs/features/<feature>/` e do git (skill: Resume).

## Decisões do usuário que já valem (citar literalmente no `## Answers` da spec de cada entrega)

Perguntas feitas em 2026-12-22, ao planejar esta reorganização:

- **R1 - protótipos** (projetos, contatos). Pergunta: os protótipos de Projetos (p.3) e Contato (p.7) de `doc/prototypes.pdf` são seguidos à risca ou só inspiração? Resposta: "Seguir à risca (Recomendado) — As páginas são exportadas para captures/ e cada tela é comparada com elas. Os textos mudam para i18n PT/EN, e cada diferença em relação ao protótipo precisa da sua aprovação."
  - Capturas: `.specs/features/projetos/captures/projects.png` (1488×3014) e `.specs/features/contatos/captures/contact.png` (1488×1290). O frame desenhado tem cerca de 1440px de largura, dentro de uma margem branca do Visily; a margem e o selo "Made with Visily" não fazem parte do design.
- **R2 - auth** (auth, projetos). Pergunta: quem cria conta e para quê? Resposta: "Só admin (você) (Recomendado) — Sem cadastro público. Só você faz login, para criar e editar projetos e experiências (os POST/PUT que hoje estão abertos passam a ser protegidos). Os visitantes navegam sem conta."
- **R3 - contato** (contatos). Pergunta: o que o formulário da página de Contato faz ao enviar? Resposta: "Quero que tenha nessa página um formulário onde a pessoa possa escolher me mandar uma mensagem no whatsapp ou email."
- **R4 - orquestração** (todas). Pergunta: quem escreve o código das slices? Resposta: "O orquestrador, slice a slice (Recomendado) — Segue a regra da skill: cada slice é construída na janela principal, com uma barreira de testes e um commit por slice. Os subagentes pesquisam, revisam e verificam."

Pedido feito em 2026-12-22, ao disparar o `orq-estatisticas` (vale só para estatisticas; substitui R4 nessa entrega):

- **R5 - escopo e divisão** (estatisticas). Palavras do usuário: "essa página deve ser reformulada aparentando um dashboard, podendo manter os elementos atuais mais relevantes. [...] Veja se o consumo da API atual supre os dados, se não, a api no backend deve ser ajustada após isso o inicio da reformulação frontend e inserção de gráficos. (Se necessário use alguma biblioteca). Passe as informação necessárias para o orquestrador que deve eleger dois subagentes um para o back e outro para o front"
- **R6 - commits** (estatisticas). Palavras do usuário: "Quando um slice, task, ou spec forem finalizados o agente não deve fazer o commit antes que eu confirme."

## Posse de arquivos

Cada orquestrador edita só o que é seu. Nos arquivos compartilhados, apenas **acrescenta**: as próprias rotas e as próprias chaves de locale, sob o prefixo da entrega.

| Área | Dono | Outros podem |
|---|---|---|
| `front-end/src/styles/**`, `components/ui/**`, novos componentes compartilhados, `components/menu/**`, `pages/home/**`, `pages/about/**`, `pages/experiences/**`, `components/experience-card/**`, `components/resume/**`, `components/frame-img/**`, `lib/**`, `services/apiClient.ts`, `eslint.config.js` | uxui | usar; pedir mudança ao uxui pelo usuário |
| `components/navbar/**` | uxui | projetos/contatos/auth: ligar os ícones Mail/User (onda 2 e 3), com uma linha cada |
| `front-end/src/pages/projects/**`, `components/projects/**`, `services/projectService.ts`, `types/Project.ts`; `back-end/.../projects/**`; o `CommandLineRunner` em `PortfolioProfissionalApplication.java` | projetos | auth: anotar a segurança nos endpoints de escrita |
| `front-end/src/pages/contact/**`, `components/contact/**`, `services/contact*`; `back-end/.../contact/**` (se houver) | contatos | — |
| `front-end/src/pages/statistics/**`, `components/wakatime/**`, `services/wakatimeService.ts`, `types/Wakatime.ts`; `back-end/.../wakatime/**` | estatisticas | — |
| `back-end/.../security/**`, `back-end/.../auth/**`, `pom.xml` (dependências de segurança), `front-end/src/pages/login/**`, `pages/admin/**`, `services/auth*`; proteção de `experience/controller` | auth | — |
| `front-end/src/routes.tsx`, `locales/en.json`, `locales/pt.json` | todos (append-only) | cada um acrescenta só o seu |
| `back-end/src/main/resources/application.properties`, `.env.example` | todos (append-only) | cada um acrescenta só as suas chaves |
| `.specs/STATE.md ## Decisions` | todos | acrescentar AD novo; nunca editar um existente, exceto `Status: superseded by` |

## Known gaps por dono

As specs as-built em `.specs/features/{home-menu,navbar-i18n,about,experiences,projects-api,statistics}/spec.md` trazem uma seção `## Known gaps` com a coluna `Owner`. Cada orquestrador começa o Specify lendo as linhas que são suas.
