# Ponte em Node puro, no Render

- ID, tarefa e data com fuso: d-002, t-prototipo, 2026-12-26T18:43:00-03:00.
- Situação: sair do Cloudflare, confirmada; Render como destino, proposta do agente.
- Origem: pedido do usuário e evidência técnica.

## Contexto

O painel do Cloudflare ficou fora do ar durante a publicação, no celular do Victor e no navegador do Claude, e o login com Google foi recusado. Victor pediu outra opção.

## Escolha e motivo

- Servidor Node comum, um arquivo, sem dependências. Não fica preso a um fornecedor.
- Render: plano gratuito, uma única cópia do servidor (a fila fica na memória) e publicação a partir do GitHub.

## Alternativas e consequências

- Usar o GitHub como fila: dispensa conta nova, mas cada toque exigiria várias chamadas e seria lento.
- Rodar no computador do Victor: exige o PC ligado e um túnel.
- Consequência: no plano gratuito a ponte dorme após 15 minutos sem uso e leva cerca de 1 minuto para acordar.

## Evidências e relações

Substitui a parte do Cloudflare de [d-001](d-001-app-proprio-e-ponte.md). Limites: https://render.com/docs/free
