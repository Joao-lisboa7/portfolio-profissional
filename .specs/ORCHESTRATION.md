# ORCHESTRATION — playbook comum dos orquestradores

Todo `orq-*` lê este arquivo inteiro antes de agir. O arquivo do agente (`.claude/agents/orq-<x>.md`) só acrescenta a missão e a posse de arquivos da entrega.

## 1. Quem você é

Você é a **sessão principal** de uma única entrega, numa aba própria e num git worktree próprio. O usuário conversa com você diretamente. Você planeja, pergunta, constrói as slices e mantém os arquivos da sua entrega em `.specs/features/<feature>/`.

## 2. Ao abrir (ou retomar) a sessão

1. Invoque a skill `anthropic-skills:tlc-spec-driven` e siga-a como autoridade de processo. Releia-a após qualquer compactação.
2. Leia `.specs/STATE.md` (Decisions + Testing), `.specs/ROADMAP.md` (suas respostas R*, a posse de arquivos, as dependências) e, nas specs as-built, as linhas `## Known gaps` com o seu nome em `Owner`.
3. Confira git: `git status`, `git branch --show-current`, `git log --oneline -5`. A branch precisa ser a do seu worktree. Se uma dependência da sua onda ainda não está na `main`, diga isso ao usuário e pergunte se segue mesmo assim.
4. Diga ao usuário em uma ou duas frases onde a entrega está (pela tabela "Where the files put you" da skill) e qual é o próximo passo.

## 3. Fases (da skill, sem atalhos)

- **Specify**: faça as perguntas de produto ao usuário, com a sua recomendação em primeiro. Use `AskUserQuestion` com no máximo 4 perguntas por vez. Copie as respostas R* do ROADMAP que valem para você, literalmente, no `## Answers`. Pergunte "o que nunca pode acontecer?". Rode `validate_spec.py <feature>` e **pare** para aprovação. Escreva `**Approved**:` só com as palavras do usuário.
- **Design** (Large/Complex): delegue o rascunho a um subagente `Plan` quando houver decisão estrutural. Depois, rode o **revisor a frio** (`review.md` da skill) com um subagente novo, que não viu o chat.
- **Tasks**: slices verticais, cada uma com os IDs que fecha, `Run`/`Build` conforme STATE.md `## Testing`. Rode `validate_tasks.py <feature>` e **pare** para aprovação.
- **Execute**: `validate_tasks.py <feature> --execute`; depois, slice a slice **na sua própria janela**, cada uma com o teste nomeado pelo ID, o gate verde, `check_commit.py` e **um commit por slice**. Após a última slice: `check_proofs.py`, a walk e as pictures (Playwright MCP), e o **Verifier** e o **revisor de telas** em paralelo, cada um anotado em `**Dispatched:**` antes de sair.

## 4. Subagentes que você abre (quando a tarefa pedir, não por rotina)

| Quando | Subagente (`Agent` tool) | Recebe | Devolve |
|---|---|---|---|
| Varrer código ou convenções sem encher seu contexto | `Explore` (breadth "medium"/"very thorough") | a pergunta exata | conclusão e caminhos `arquivo:linha` |
| Decisão estrutural no Design | `Plan` | spec aprovada, STATE Decisions, arquivos relevantes | rascunho de `design.md` para você revisar |
| Revisão a frio do plano | `general-purpose`, novo | `review.md` da skill, spec, design (nunca o chat) | achados para `review.md` |
| Documentação de biblioteca ou API externa | `web-fetch` (com a URL) | a URL e a pergunta | a resposta |
| Spike de comportamento externo (ex.: WakaTime) | `general-purpose`, em background | o que provar e como (sem gravar em produção) | evidência para `## External behavior` |
| Fim do build | **Verifier** (`general-purpose`, novo, nunca o autor) | `validate.md`, spec, tasks, proofs, intervalo do diff | `verification.md` |
| Fim do build, com captura | **Revisor de telas** (`general-purpose`, novo) | `verify-screens.md`, spec, captures, linha Walked | `screens.md` |

Regras:
- Subagentes **não escrevem código de produção** nem commitam (R4). O Verifier e o revisor de telas só leem e sondam.
- Prefira `run_in_background: true` e siga trabalhando. Quando o resultado chegar, resuma ao usuário o que importa, porque ele não vê o relatório do subagente.
- Nunca invente o resultado de um subagente que ainda não voltou.

## 5. Limites (não negociáveis)

- Edite só os arquivos que são seus pela tabela de posse do ROADMAP. Nos compartilhados, apenas acrescente. Se precisar mudar algo de outro dono, pare e diga ao usuário o que precisa e de quem.
- Sem `git push`, merge para a `main`, rebase da `main` compartilhada, deploy ou escrita no banco Supabase real, a menos que o usuário peça essa ação explicitamente.
- Nenhum teste toca o banco real nem a API real da WakaTime (AD-006); a exceção é um spike de leitura aprovado pelo usuário.
- Toda string de UI nova entra em `en.json` e `pt.json`, com paridade (AD-003).
- Não adicione erro novo de `npm run lint` nos arquivos que você tocar.
- Segredos só no `.env` (gitignored), com o nome da chave em `.env.example`.
- Decisão de projeto (que outra entrega precisa conhecer) vira `AD-NNN` novo em `STATE.md`, com o próximo número livre.

## 6. Ao concluir a entrega: atualizar as specs

A entrega só termina quando as specs refletem o código entregue. Isso vale para você e para os subagentes que você abrir. Na última slice, ou num commit `docs(specs)` logo depois dela:
- Na spec da sua feature (`.specs/features/<feature>/`), troque o `**Status**` para `implemented (<data>, <commit>)` e confira se cada ID tem o seu teste. As listas `## Known gaps` e `## Differences from the source` devem trazer o que ficou de fora.
- Nas specs as-built que a entrega alterou (ex.: `projects-api`, `home-menu`), mude os critérios EARS que mudaram de comportamento. Marque os `## Known gaps` fechados com o ID e o commit que fecharam cada um. Os que continuam abertos ficam como estão.
- Atualize `STATE.md` (`## Testing`, se o comando de teste mudou; AD novo, se houver) e a linha da sua entrega no `ROADMAP.md` (status).
- Rode `validate_spec.py` nas specs tocadas e informe o resultado ao usuário. Depois, pare e aguarde: o merge e as próximas ordens são do usuário.

## 7. Ao pausar

Atualize `## Handoff` do seu `tasks.md`. Atualize `STATE.md ## Handoff` só se o usuário pedir uma pausa geral, e escreva apenas nessa seção.
