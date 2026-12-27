# Gesto contínuo cancelado por arredondamento

- ID, tarefa e data com fuso: b-001, t-prototipo, 2026-12-26T18:45:00-03:00.
- Situação: não era a causa da falha no aparelho; ver [b-003](b-003-pausa-cancela-gesto.md). Mudança mantida como prevenção.

## Reprodução e causa

`prepareToContinueOldGesture`, em `MotionEventInjector.java` do Android, cancela o gesto se o começo de um trecho não for idêntico ao fim do anterior. As coordenadas tinham casas decimais, e o fim calculado pelo Android podia diferir na última casa. Correção posterior: `GestureDescription.java` arredonda os pontos antes de comparar, então casas decimais raramente causariam isso.

## Solução

`Gesto` e `Mapa` usam apenas pontos inteiros.

## Teste

`testes/TesteLogica.java`, "trechos se encaixam exatamente em qualquer tela". Falha com o código anterior e passa com a correção. Comando: `./testar.sh`.
