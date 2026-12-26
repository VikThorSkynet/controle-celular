# Estado da tarefa

Metadados de identidade, branch, base e situação: `tarefa.json` nesta pasta.

## Objetivo e critérios de aceitação

Victor pede algo ao Claude no chat e o celular executa. Critérios: etapas 1 e 2 do [PLANO.md](../../../../PLANO.md).

## Etapa atual

App 0.1.0 e ponte prontos e testados no computador. Falta o teste no aparelho e publicar a ponte.

## Alterações e arquivos relevantes

- `app/`: app Android. `app/stubs` são assinaturas só para compilar e não entram no APK.
- `ponte/`: servidor MCP e fila de comandos.
- `testes/`: lógica do app e ponta a ponta.

## Decisões, descobertas e bugs

- [d-001](decisoes/d-001-app-proprio-e-ponte.md): app próprio e ponte.
- Descoberta: na referência, `customGesture` ignora os tempos intermediários. O nosso encadeia trechos de até 0,4 s com `continueStroke`.
- Corrigido antes da publicação: o texto de exemplo da CHAVE era aceito como chave. Regressão coberta em `testes/ponta-a-ponta.mjs` ("ponte sem chave de verdade não funciona").

## Validação automática

`./testar.sh`, 26/12/2026: 37 testes de lógica e 18 de ponta a ponta passaram, com a ponte rodando localmente. APK conferido: alinhamento, assinatura v3, manifesto.

## Teste do usuário

Não realizado.

## Publicação e integração

Código enviado ao repositório em 26/12/2026, com autorização do Victor. Ponte ainda não publicada no Cloudflare.

## Pendências e próximo passo

1. Victor: instalar o APK e usar "Testar toque".
2. Victor: publicar a ponte pelo botão do README e ligar o app.
3. Victor: adicionar o conector no Claude e fazer os testes da etapa 2.
