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
- [ ] **S4** Validação do cadastro - PRJ-10..12
- [ ] **S5** Rota `/projects` a partir da home, com os projetos carregando da API - PRJ-13, PRJ-14, PRJ-21, PRJ-32
  Where: `routes.tsx`, `pages/home/home.tsx` (só o `href`), `pages/home/home.test.tsx` (HOME-01), `pages/projects/`, `services/projectService.ts`, `types/Project.ts`, `locales/*.json`
- [ ] **S6** Card completo - PRJ-17, PRJ-18, PRJ-27, PRJ-28
  Where: `components/projects/ProjectCard.tsx`; captura `.specs/features/projetos/captures/projects.png`
- [ ] **S7** Erro, nova tentativa, lista vazia e troca de idioma - PRJ-22..25
- [ ] **S8** Filtro por categoria com contagem - PRJ-19, PRJ-20, PRJ-30, PRJ-31
- [ ] **S9** Hero, CTA final e composição da página - PRJ-15, PRJ-16, PRJ-26, PRJ-29
  Where: `components/projects/ProjectsHero.tsx`, `ProjectsCallToAction.tsx`, `projects.css`; captura `.specs/features/projetos/captures/projects.png`

## Checks

**C1** - A página a 1440px segue a composição da captura (PRJ-15)
Proof: browser captures/projects.running.png

**C2** - A 375px os cards ficam em uma coluna, sem rolagem horizontal (PRJ-29)
Proof: browser captures/projects-mobile.running.png

## Handoff

**Settled mid-build:** correção do import em `home.tsx` (autorizada) e PostgreSQL em Docker (recusado) - user: "Faça as correções do 1 mas não implemente 2"
**Dispatched:** none
**Walked:** none
