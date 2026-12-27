# Agente Celular

Fale com o Claude e ele usa o seu Android: vê a tela, toca, arrasta e digita.

```text
Você → Claude → ponte (Render) ← celular busca os comandos e responde
```

O protótipo tem duas partes pequenas, sem bibliotecas de terceiros no app:

- `app/`: app Android 11 ou mais novo, em Java.
- `ponte/`: servidor MCP em Node, sem dependências. Roda no plano gratuito do Render ou em qualquer servidor com HTTPS.

## O que o Claude pode fazer

| Ferramenta | Para quê |
|---|---|
| `ver_tela` | Lista textos e botões com X,Y; print opcional |
| `tocar` | Toque curto ou longo |
| `gesto` | Dedo mantido, com tempos em cada ponto |
| `digitar` | Preenche o campo selecionado |
| `tecla` | Voltar, início, recentes, notificações, enter |
| `abrir_app` | Abre pelo nome |

## Instalar

1. Instale o APK e abra o **Agente Celular**.
2. Toque em **Ativar acessibilidade** e ligue o serviço. Se estiver bloqueado: Configurações > Apps > Agente Celular > menu ⋮ > Permitir configurações restritas.
3. Toque em **Testar toque**. Todos os itens precisam dar OK.
4. Toque em **Copiar chave**.
5. Publique a ponte e cole a chave quando pedir `CHAVE`:

   [![Deploy to Render](https://render.com/images/deploy-to-render-button.svg)](https://render.com/deploy?repo=https://github.com/VikThorSkynet/controle-celular)

6. Cole no app o endereço da ponte (parecido com `https://ponte-celular.onrender.com`) e toque em **LIGAR**.
7. No Claude, adicione um conector personalizado com o mesmo endereço e `/mcp` no fim. Autenticação: chave de API, no formato `Authorization: Bearer`, com a mesma chave.

## Segurança

- Só funciona enquanto estiver **LIGADO**. O botão vermelho **PARAR** interrompe na hora, e o app desliga sozinho após 15 minutos sem uso.
- O app recusa bancos, carteiras, gerenciadores de senha, campos de senha, telas de permissão, instalação e o próprio app do Claude. A lista está em `Protecao.java`, não cobre tudo e não protege bancos abertos no navegador.
- Quem tiver a chave controla o celular. Se ela vazar, use **Trocar a chave**.
- Comandos e prints passam pela sua conta do Render e chegam ao Claude. A ponte não grava nada.
- No plano gratuito, a ponte dorme após 15 minutos sem uso. Ao tocar em **LIGAR**, ela leva cerca de 1 minuto para acordar.

## Desenvolver

- `./compilar.sh` gera `saida/agente-celular.apk`.
- `./testar.sh` roda os testes no computador, sem celular.
- O histórico e as decisões ficam em `docs/memoria/`, com o kit [persistent_memory](https://github.com/VikThorSkynet/persistent_memory).

Referência estudada, sem código copiado: [Android Remote Control MCP](https://github.com/danielealbano/android-remote-control-mcp).
