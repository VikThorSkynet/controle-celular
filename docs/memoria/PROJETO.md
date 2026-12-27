# Contexto integrado do projeto

## Objetivo e público

Victor quer comandar o próprio celular Android falando com o Claude: o Claude vê a tela, toca, arrasta e digita. Uso pessoal.

## Escopo, prioridades e critérios de aceitação

Protótipo mínimo primeiro, usável no dia a dia, e melhorias depois. Etapas e critérios: [PLANO.md](../../PLANO.md).

## Base integrada conhecida

Repositório: https://github.com/VikThorSkynet/controle-celular, branch `main`. A tarefa em andamento é [t-prototipo](tarefas/t-prototipo/ESTADO.md).

## Arquitetura e fontes importantes

Claude → ponte (`ponte/ponte.js`, MCP em Node; destino: Render) → app (`app/src`, Java puro). O celular busca os comandos na ponte; nada se conecta a ele. Visão geral: [README.md](../../README.md).

## Decisões e restrições duráveis

- App próprio, sem copiar código da referência: [d-001](tarefas/t-prototipo/decisoes/d-001-app-proprio-e-ponte.md).
- Ponte em Node puro no Render, no lugar do Cloudflare: [d-002](tarefas/t-prototipo/decisoes/d-002-ponte-no-render.md).
- As travas de segurança ficam no app, não na ponte nem na skill.
- A chave de conexão e a assinatura do APK nunca entram no Git.

## Executar e validar

Comandos em [config.json](config.json). Os testes automáticos não cobrem o Android real: toque, leitura e print dependem do teste no aparelho.

## Limitações conhecidas e perguntas abertas

- Aparelho de teste: Samsung SM-M356B (Galaxy M35), Android 16.
- A confirmar: se o modo de voz do Claude continua ativo com outro app na tela.
- A lista de apps protegidos (`Protecao.java`) não cobre todos os bancos, nem banco aberto no navegador.
