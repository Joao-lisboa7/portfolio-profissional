# CLAUDE.md

Portfólio profissional full-stack de João Pedro: `back-end/` (Spring Boot 4.1.1, Java 25, JPA, PostgreSQL/Supabase) e `front-end/` (React 19, Vite 8, TypeScript, Tailwind 4, shadcn, react-router 7, react-i18next).

## Spec-driven

Todo trabalho de feature segue a skill `anthropic-skills:tlc-spec-driven` e a pasta `.specs/`:
- `.specs/STATE.md`: decisões de projeto (AD-NNN) e **como testar** (`## Testing`). Leia antes de planejar.
- `.specs/ROADMAP.md`: as entregas pendentes, o orquestrador de cada uma, as ondas, a posse de arquivos e as decisões do usuário já tomadas.
- `.specs/ORCHESTRATION.md`: playbook comum dos orquestradores `.claude/agents/orq-*.md`.
- `.specs/features/<feature>/spec.md`: specs. As marcadas `as-built` documentam o código existente e trazem `## Known gaps`.
- `.specs/archive/legacy-specs/`: specs antigas, mantidas só como fonte.

## Comandos

| O quê | Comando |
|---|---|
| Front dev | `cd front-end && npm run dev` (http://localhost:5173) |
| Front testes | `cd front-end && npx vitest run --reporter=verbose` |
| Front build | `cd front-end && npm run build` |
| Front lint | `cd front-end && npm run lint` (vermelho no baseline, ver STATE.md) |
| Back dev | `cd back-end && ./mvnw spring-boot:run` (http://localhost:8080, lê `back-end/.env`) |
| Back testes | `cd back-end && ./mvnw test -Dtest='!PortfolioProfissionalApplicationTests' -Dsurefire.failIfNoSpecifiedTests=false` |

**Nunca** rode `PortfolioProfissionalApplicationTests` nem suba o back-end em teste contra o `.env` real: isso grava no banco Supabase de produção (AD-006).

## Convenções

- Texto de UI só via `t()`, com chaves em `locales/en.json` e `pt.json` em paridade (AD-003). Dado bilíngue do banco usa campos `*Pt`/`*En`.
- Tema dark com dourado/âmbar e vermelho; títulos em Cinzel (`font-cinzel`), corpo em Inter.
- Alias de import `@/` → `front-end/src/`.
- Testes nomeados pelo ID do requisito: `it('PROJ-03 ...')` / `@DisplayName("PROJ-03 ...")`.
- Commits em Conventional Commits; um commit por slice.
- Segredos só em `.env` (gitignored); nomes de variáveis em `.env.example`.
