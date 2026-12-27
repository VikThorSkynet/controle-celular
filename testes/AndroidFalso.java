package br.com.agentecelular;

/**
 * Imita as regras de MotionEventInjector.java (Android) para traços encadeados:
 * um traço que não gera evento é cancelado, a continuação começa onde o anterior parou,
 * e o traço termina no último evento, não no fim da duração.
 */
final class AndroidFalso implements Gesto.Dedo {
    private static final int ATRASO_MS = 7; // cada pedido demora um pouco para começar
    boolean naTela;
    int descidas, subidas;
    long hora, pararEm = Long.MAX_VALUE;
    private float x, y;
    private final java.util.Map<Float, Long> chegou = new java.util.HashMap<>(), saiu = new java.util.HashMap<>();

    @Override
    public void traco(float x1, float y1, float x2, float y2, long ms, boolean continua) {
        if (ms < 1) throw new IllegalArgumentException("duração inválida");
        hora += ATRASO_MS;
        boolean moveu = x1 != x2 || y1 != y2;
        if (naTela && (x1 != x || y1 != y)) throw new IllegalStateException("cancelado: pontos diferentes");
        if (naTela && !moveu && continua) throw new IllegalStateException("cancelado: nenhum evento");
        if (!naTela) {
            descidas++;
            chegou.put(x1, hora);
        }
        if (moveu) saiu.put(x1, hora);
        if (moveu || !continua) hora += ms;
        if (moveu) chegou.put(x2, hora);
        if (!continua) subidas++;
        naTela = continua;
        x = x2;
        y = y2;
    }

    @Override
    public void esperarAte(long quando) {
        hora = Math.max(hora, Math.min(quando, pararEm));
    }

    @Override
    public long agora() {
        return hora;
    }

    @Override
    public boolean parou() {
        return hora >= pararEm;
    }

    long saiuDe(float px) {
        return saiu.get(px);
    }

    long chegouEm(float px) {
        return chegou.get(px);
    }
}
