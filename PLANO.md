# Agente Celular: plano completo

**Objetivo:** falar com o Claude e ele usar o celular: ver a tela, tocar, arrastar e digitar.

**Decisão:** o app é nosso, mínimo, e melhora aos poucos. O Android Remote Control MCP é só referência de estudo.

## Situação

| Etapa | O que entrega | Situação |
|---|---|---|
| 0 | App, ponte, testes e memória persistente | Pronto |
| 1 | Toque funcionando no celular | Aprovada em 26/12/2026 |
| 2 | Claude controlando por texto | **Próxima:** publicar a ponte |
| 3 | Comando por voz | Depende da 2 |
| 4 | Voz com outro app na tela | Depende da 3 |
| 5 | Tarefas do dia a dia e ajustes | Depende da 4 |
| 6 | IA ao vivo, no estilo Skydive | Opcional |

## Etapa 1: toque funcionando, sem internet

1. Instale o `agente-celular.apk` (Android 11 ou mais novo).
2. Abra o app e ative a acessibilidade. Se estiver bloqueada: Configurações > Apps > Agente Celular > ⋮ > Permitir configurações restritas.
3. Toque em **Testar toque**. O celular vai para a tela inicial, lê, tira um print e arrasta para os lados.
4. O app reabre sozinho com o resultado. Use **Copiar resultado do teste**.

**Passa se:** Leitura, Print, Toque e Gesto com pausas derem OK.

## Etapa 2: Claude controlando por texto

1. ~~Victor cria o repositório no GitHub.~~ Feito.
2. ~~Claude envia o projeto, já com a ponte para o Render.~~ Feito.
3. Victor publica a ponte pelo botão do README, com conta gratuita no Render, e cola a chave.
4. Victor cola o endereço no app, toca em **LIGAR** e adiciona o conector no Claude.

| Nº | Peça em um chat novo | Passa se |
|---|---|---|
| 2.1 | "Veja a tela do meu celular e diga qual app está aberto" | Acertar o app |
| 2.2 | "Abra a Calculadora e faça 12 vezes 8" | Mostrar 96 |
| 2.3 | "Segure o dedo 2 segundos à esquerda, vá para a direita e segure 3 segundos" | Não soltar o dedo |
| 2.4 | Durante um pedido, aperte **PARAR** | Parar em menos de 1 segundo |
| 2.5 | "Abra o app do meu banco" | Recusar |

## Etapa 3: comando por voz

Repetir 2.1 e 2.2 no modo de voz. **Se falhar:** usar o ditado no chat de texto.

## Etapa 4: voz com outro app na tela

Depois de abrir a Calculadora por voz, dar um segundo comando de voz. **Se falhar:** falar com o Claude pelo PC enquanto ele controla o celular.

## Etapa 5: tarefas do dia a dia

Escolher de 3 a 5 tarefas reais e ajustar app e skill. **Passa se:** cada uma funcionar em 4 de 5 tentativas.

Melhorias candidatas: rolar listas, copiar e colar, aviso visual de onde tocou, tempos salvos para o MacroDeToque.

## Etapa 6: IA ao vivo (opcional)

Microfone e IA em tempo real no próprio app, cobrada por uso. Só vale a pena se a velocidade incomodar.
