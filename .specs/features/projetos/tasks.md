# Projetos Tasks

**Approved**: 2026-12-22 - user: "Aprovo as 9 slices"
**Slice gate**: `cd back-end && rm -rf target/surefire-reports && ./mvnw -q test -Dtest='Project*Test' -Dsurefire.failIfNoSpecifiedTests=false && grep -oh 'testcase name="PRJ[^"]*' target/surefire-reports/*.xml && cd ../front-end && npx vitest run --reporter=verbose`
**Run back**: `cd back-end && rm -rf target/surefire-reports && ./mvnw -q test -Dtest='Project*Test' -Dsurefire.failIfNoSpecifiedTests=false && grep -oh 'testcase name="PRJ[^"]*' target/surefire-reports/*.xml`
**Run front**: `cd front-end && npx vitest run --reporter=verbose`
**Build**: `(cd front-end && npm run build); (cd front-end && npx vitest run); (cd back-end && ./mvnw -q test -Dtest='!PortfolioProfissionalApplicationTests' -Dsurefire.failIfNoSpecifiedTests=false)`

O lint fica fora do `Build` porque já está vermelho (STATE.md `## Testing`); cada slice confere que os arquivos dela não acrescentam erro.

## Slices

- [x] **S1** O boot não grava mais no banco, e os testes usam H2 - PRJ-01
  Where: `PortfolioProfissionalApplication.java`, `back-end/pom.xml`, `back-end/src/test/resources/application.properties`
- [x] **S2** Modelo novo, script de migração e leitura - PRJ-02..05
  Where: `back-end/.../projects/**`, `back-end/db/2026-12-22-projects.sql`
- [x] **S3** Criar e editar sem tocar em outro projeto, com 404 - PRJ-06..09
- [x] **S4** Validação do cadastro - PRJ-10..12
- [x] **S5** Rota `/projects` a partir da home, com os projetos carregando da API - PRJ-13, PRJ-14, PRJ-21, PRJ-32
  Where: `routes.tsx`, `pages/home/home.tsx` (só o `href`), `pages/home/home.test.tsx` (HOME-01), `pages/projects/`, `services/projectService.ts`, `types/Project.ts`, `locales/*.json`
- [x] **S6** Card completo - PRJ-17, PRJ-18, PRJ-27, PRJ-28
  Where: `components/projects/ProjectCard.tsx`; captura `.specs/features/projetos/captures/projects.png`
- [x] **S7** Erro, nova tentativa, lista vazia e troca de idioma - PRJ-22..25
- [x] **S8** Filtro por categoria com contagem - PRJ-19, PRJ-20, PRJ-30, PRJ-31
- [x] **S9** Hero, CTA final e composição da página - PRJ-15, PRJ-16, PRJ-26, PRJ-29
  Where: `components/projects/ProjectsHero.tsx`, `ProjectsCallToAction.tsx`, `projects.css`; captura `.specs/features/projetos/captures/projects.png`
- [x] **S10** Vídeo do YouTube no card, com prévia e expansão - PRJ-33..39
  Pedido pelo usuário depois da entrega (spec Q19 a Q23)

## Checks

**C1** - A página a 1440px segue a composição da captura (PRJ-15)
Proof: browser captures/projects.running.png

**C2** - A 375px os cards ficam em uma coluna, sem rolagem horizontal (PRJ-29)
Proof: browser captures/projects-mobile.running.png

## Handoff

**Settled mid-build:** correção do import em `home.tsx` (autorizada) e PostgreSQL em Docker (recusado) - user: "Faça as correções do 1 mas não implemente 2"
**Dispatched:** Verifier e revisor de telas (round 1) em 4841784, returned; revisor de telas (round 2) em 8fb51da, returned
**Walked:** com o back-end em H2 (`cd back-end && ./mvnw spring-boot:test-run -Dspring-boot.run.main-class=br.com.joaolisboa.portfolio_profissional.PortfolioProfissionalApplication`), o front em `npm run dev` e seis projetos criados por POST; nenhum estado exige login.
- API: os seis POST responderam 200 e a lista voltou do ano mais novo para o mais antigo.
- Ver os projetos: home, entrada "Projects", abriu `/projects` com hero, filtro, seis cards e CTA; "View projects" rolou até o filtro; "POR" trocou títulos, textos e contagem; os dois botões do CTA estavam desabilitados. A 375px, uma coluna e sem rolagem horizontal.
- Vídeo: com a API simulada no navegador, a prévia tocou muda, o clique abriu o player com som, e X, Esc e o clique fora fecharam; a 375px o player coube na tela.
- Filtrar: "Data & AI" deixou dois cards e "2 projects"; "Todos" devolveu os seis.

**Pictures:** o revisor julgou `projects.running.png` a 1440px. Depois do round 2, o autor refez a foto a 1488x3014, o tamanho do arquivo da captura, porque o gate exige esse tamanho; as posições medidas são as mesmas, menos a margem antes do CTA (6px).
