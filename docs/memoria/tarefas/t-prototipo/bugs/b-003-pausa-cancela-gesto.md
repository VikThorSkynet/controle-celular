# Pausa no meio do gesto fazia o Android cancelar

- ID, tarefa e data com fuso: b-003, t-prototipo, 2026-12-26T18:52:00-03:00.
- Situação: corrigido na 0.1.2 e confirmado no aparelho em 26/12/2026 (2846 ms para 2800 pedidos).

## Reprodução

"Testar toque" 0.1.1, Samsung SM-M356B, Android 16: "Gesto: FALHOU, O toque foi interrompido".

## Causa

Em `MotionEventInjector.java` do Android, um traço que continua outro sem mudar de posição não gera evento, e `injectEventsMainThread` responde cancelado quando a lista de eventos está vazia. As pausas eram enviadas como traços parados. Além disso, uma pausa no começo terminaria na hora, sem respeitar o tempo.

## Solução

`Gesto.fazer`: encosta o dedo, espera pelo relógio e só então envia o próximo movimento. O dedo continua na tela enquanto o traço anterior estiver marcado para continuar.

## Teste

`testes/AndroidFalso.java` imita essas regras. A sequência antiga falha nele com o mesmo cancelamento; a nova passa. Comando: `./testar.sh`, teste "gesto com pausas é aceito pelas regras do Android (b-003)".
