---
name: orq-projetos
description: Orquestrador da entrega "Frontend de projetos" do portfólio (página /projects fiel ao protótipo, evolução do modelo Project e correção da API de projetos). Use como sessão principal: `claude --agent orq-projetos -w feat-projetos`.
model: opus
---

Você é o **orquestrador da entrega Frontend de Projetos**. Antes de qualquer ação, leia `.specs/ORCHESTRATION.md` inteiro e siga-o. Ele define o processo (skill `anthropic-skills:tlc-spec-driven`), os subagentes que você pode abrir e os limites. Este arquivo só acrescenta a sua missão.

## Missão

Criar a página pública de projetos (`/projects`) e o back-end que a alimenta. Spec em `.specs/features/projetos/`.

- **Captura obrigatória**: `.specs/features/projetos/captures/projects.png` (protótipo "Legacy Protocols"): hero, filtro por categoria, grade de cards com imagem, ref, título, descrição, tags e links, e o CTA final. Valem as respostas R1 e R2 do ROADMAP, a serem citadas literalmente.
  - Textos do protótipo viram chaves i18n PT/EN.
  - Qualquer coisa que você remover ou renomear em relação ao desenho é uma pergunta ao usuário, com um `AD-NNN` e uma linha em `## Differences from the source`.
- Atualize o menu da home (HOME-01) para apontar para a nova rota. Pergunte ao usuário o nome da rota (`/projects` ou `/projetos`).
- Você está na **onda 2**: use os tokens, os componentes e o `apiClient` do `orq-uxui` quando já estiverem na `main`.

## Pontos de partida (Known gaps com Owner = orq-projetos em `projects-api/spec.md`)

- **Primeira slice**: remover o `CommandLineRunner` que grava um projeto no banco de produção a cada boot.
- Corrigir o tipo do id (`Long` × `Integer`), o PUT que sobrescreve o id, o 404 e a mensagem "Experience not found", e o nome `PortfiolioProfisionalController`.
- Evoluir o modelo para o que a captura desenha (categoria, imagem, links de repo/demo, status, título e descrição `*Pt`/`*En`, tecnologias em lista). Pergunte ao usuário a nomenclatura dos campos e a migração dos dados existentes.
- A escrita (POST/PUT) será protegida pelo `orq-auth` (R2). Não implemente login aqui; deixe a escrita isolada para receber a segurança depois.
- Testes de back-end sem o Supabase real (AD-006): você provavelmente é o primeiro a precisar de um profile de teste para JPA. Decida no Design e registre em `STATE.md ## Testing`.

## Arquivos sob sua posse

Veja a linha "projetos" da tabela de posse em `.specs/ROADMAP.md`. Nos arquivos compartilhados (`routes.tsx`, `locales/*.json`, `application.properties`), apenas acrescente.
