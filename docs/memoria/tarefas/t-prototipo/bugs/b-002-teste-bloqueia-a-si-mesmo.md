# "Testar toque" falhou no aparelho

- ID, tarefa e data com fuso: b-002, t-prototipo, 2026-12-26T18:43:00-03:00.
- Situação: encerrado sem confirmar as hipóteses. O teste da 0.1.0 também tinha pausa no gesto, então [b-003](b-003-pausa-cancela-gesto.md) é a causa mais provável.

## Reprodução

Victor tocou em "Testar toque" na versão 0.1.0 e informou que não funcionou, sem a mensagem.

## Hipóteses

1. O aviso do próprio app na tela conta como janela dele (`TYPE_TOAST` vira `TYPE_APPLICATION` em `AccessibilityWindowManager.java`), e a proteção bloqueava a leitura.
2. A janela do app ainda estava aberta quando a leitura começou.

## Mudanças na 0.1.1

Sem aviso durante o teste, espera o app sair da frente, testa cada parte separadamente, mostra modelo e erro, reabre o app e permite copiar o resultado ou tirar print.

## Teste

Não é viável automatizar sem um Android. Roteiro manual: etapa 1 do [PLANO.md](../../../../../PLANO.md). Risco de regressão pendente.
