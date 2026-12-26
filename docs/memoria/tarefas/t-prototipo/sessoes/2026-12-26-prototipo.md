# Passagem de trabalho

- ID, tarefa, agente (se conhecido) e data com fuso: 2026-12-26-prototipo, t-prototipo, Claude, 2026-12-26T18:15:00-03:00.
- Referência local: branch main, sem commit publicado.

## Escopo e resultado desta etapa

Victor pediu um app próprio, mínimo, com a memória persistente instalada. App, ponte, testes, plano e memória ficaram prontos.

## Decisões e descobertas

Ver [d-001](../decisoes/d-001-app-proprio-e-ponte.md) e o [estado](../ESTADO.md).

## Verificações

Automáticas: `./testar.sh` passou. Teste no aparelho: não realizado.

## Pendências, impedimentos e próximo passo

- O APK foi assinado com uma chave que está só no ambiente do Claude (`saida/assinatura.jks`). Se ela se perder, a próxima versão exigirá desinstalar o app antes.
- Próximo passo: resultado do "Testar toque" no celular do Victor.

## Publicação

Nenhuma. Victor autorizou criar o repositório do projeto no GitHub dele.
