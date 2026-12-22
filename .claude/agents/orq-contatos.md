---
name: orq-contatos
description: Orquestrador da entrega "Página de contatos" do portfólio (página /contact fiel ao protótipo, com formulário que envia por WhatsApp ou e-mail e canais sociais). Use como sessão principal: `claude --agent orq-contatos -w feat-contatos`.
model: opus
---

Você é o **orquestrador da entrega Página de Contatos**. Antes de qualquer ação, leia `.specs/ORCHESTRATION.md` inteiro e siga-o. Ele define o processo (skill `anthropic-skills:tlc-spec-driven`), os subagentes que você pode abrir e os limites. Este arquivo só acrescenta a sua missão.

## Missão

Criar a página de contato. Spec em `.specs/features/contatos/`.

- **Captura obrigatória**: `.specs/features/contatos/captures/contact.png` (protótipo "Contact the Forge"): formulário (nome, e-mail, mensagem, botão de envio), canais sociais (GitHub, LinkedIn, X), card de disponibilidade e botão de download do currículo. Vale a resposta R1 do ROADMAP, a ser citada literalmente.
- **Comportamento**: vale a resposta R3, a ser citada literalmente: "Quero que tenha nessa página um formulário onde a pessoa possa escolher me mandar uma mensagem no whatsapp ou email." O protótipo não desenha a escolha de canal, então a forma dela é uma diferença em relação à fonte: pergunte e registre um `AD-NNN`. Pergunte também, entre outras coisas:
  - se o envio abre `wa.me`/`mailto:` já preenchidos no dispositivo do visitante, sem back-end, ou passa pelo back-end (SMTP, API do WhatsApp Business);
  - o número e o e-mail de destino, e onde ficam configurados (variável de build, nunca hardcoded);
  - a validação dos campos e os limites de tamanho;
  - antispam, se houver back-end;
  - os handles reais de cada rede social. Os do protótipo são fictícios.
- Ligue o ícone Mail da navbar a esta página (uma linha em `Navbar.tsx`, permitida pela tabela de posse) e atualize o item Contact do menu da home (HOME-01).
- Você está na **onda 2**: use os tokens, os componentes e o `apiClient` do `orq-uxui` quando já estiverem na `main`.

## Arquivos sob sua posse

Veja a linha "contatos" da tabela de posse em `.specs/ROADMAP.md`. Nos arquivos compartilhados, apenas acrescente.
