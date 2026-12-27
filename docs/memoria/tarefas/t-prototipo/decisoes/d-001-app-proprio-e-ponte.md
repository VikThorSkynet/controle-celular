# App próprio com uma ponte na internet

- ID, tarefa e data com fuso: d-001, t-prototipo, 2026-12-26T18:03:00-03:00.
- Situação: app próprio, confirmada; ponte no Cloudflare, substituída por [d-002](d-002-ponte-no-render.md).
- Origem: pedido do usuário (app próprio e o mais simples possível) e evidência técnica (ponte).

## Contexto

O Claude só acessa conectores com endereço HTTPS público. Um celular não tem um. O túnel gratuito da referência só funciona no app assinado pelo autor dela.

## Escolha e motivo

- App em Java puro, sem bibliotecas. Pequeno, fácil de ler e de compilar.
- O celular busca comandos na ponte. Nenhuma porta fica aberta nele e o endereço nunca muda.
- O MCP fica na ponte: mudar textos ou nomes de ferramentas não exige reinstalar o app.
- Uma chave única de 64 caracteres, criada no celular, protege os dois lados.

## Alternativas e consequências

- Usar o app da referência: mais completo (98 ferramentas), mas não é nosso, e a licença GPL valeria para mudanças distribuídas.
- Túnel rápido do Cloudflare dentro do app: dispensa conta, mas o endereço muda a cada início e o conector teria de ser refeito.
- Consequência: é preciso uma conta gratuita no Cloudflare, que processa os comandos e prints em trânsito.

## Evidências e relações

[Android Remote Control MCP](https://github.com/danielealbano/android-remote-control-mcp) 1.14.0 foi estudado como referência. Nenhum código foi copiado.
