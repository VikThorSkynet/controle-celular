# Estado da tarefa

Metadados de identidade, branch, base e situação: `tarefa.json` nesta pasta.

## Objetivo e critérios de aceitação

Victor pede algo ao Claude no chat e o celular executa. Critérios: etapas 1 e 2 do [PLANO.md](../../../../PLANO.md).

## Etapa atual

Etapa 1 aprovada no aparelho com o app 0.1.2. Falta publicar a ponte (etapa 2).

## Alterações e arquivos relevantes

- `app/`: app Android. `app/stubs` são assinaturas só para compilar e não entram no APK.
- `ponte/`: servidor MCP e fila de comandos.
- `testes/`: lógica do app e ponta a ponta.

## Decisões, descobertas e bugs

- [d-001](decisoes/d-001-app-proprio-e-ponte.md): app próprio e ponte.
- [d-002](decisoes/d-002-ponte-no-render.md): ponte no Render.
- [b-003](bugs/b-003-pausa-cancela-gesto.md): dedo parado cancelava o gesto. Causa da falha no aparelho.
- [b-001](bugs/b-001-gesto-cancelado.md) e [b-002](bugs/b-002-teste-bloqueia-a-si-mesmo.md): hipóteses anteriores, não confirmadas.
- Descoberta: na referência, `customGesture` ignora os tempos intermediários. O nosso encadeia trechos de até 0,4 s com `continueStroke`; pausas são espera, não traço.
- Corrigido antes da publicação: o texto de exemplo da CHAVE era aceito como chave. Regressão coberta em `testes/ponta-a-ponta.mjs` ("ponte sem chave de verdade não funciona").

## Validação automática

`./testar.sh`, 26/12/2026: 43 testes de lógica e 18 de ponta a ponta passaram, com a ponte rodando localmente. APK conferido: alinhamento, assinatura v3, manifesto.

## Teste do usuário

26/12/2026, app 0.1.0: Victor instalou, ativou a acessibilidade e informou que "Testar toque" não funcionou. Mensagem de erro não informada. Versão 0.1.1, Samsung SM-M356B (Galaxy M35), Android 16: Leitura OK (31 itens), Print OK (77 KB), Toque OK, Gesto FALHOU (interrompido). Versão 0.1.2, mesmo aparelho, 26/12/2026 às 21:36: Leitura OK (27 itens), Print OK (76 KB), Toque OK, Gesto com pausas OK (2846 ms; pedido: 2800).

## Publicação e integração

- 26/12/2026: versão 0.1.0 enviada ao repositório.
- 26/12/2026, 22:06: Victor autorizou o envio da 0.1.2, da ponte em Node e desta memória para a `main`.
- Ponte ainda não publicada no Render.

## Pendências e próximo passo

1. Victor: publicar a ponte no Render, com a chave do app.
2. Victor: colar o endereço no app, tocar em LIGAR e adicionar o conector no Claude.
3. Testes da etapa 2 do [PLANO.md](../../../../PLANO.md).
