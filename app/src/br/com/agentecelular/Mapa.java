package br.com.agentecelular;

/** A tela vira um mapa com lado maior de até 1200. Lista, print e toques usam as mesmas coordenadas. */
final class Mapa {
    static final int LADO_MAIOR = 1200;
    final int larguraReal, alturaReal, largura, altura;

    Mapa(int larguraReal, int alturaReal) {
        this.larguraReal = larguraReal;
        this.alturaReal = alturaReal;
        float escala = Math.min(1f, (float) LADO_MAIOR / Math.max(larguraReal, alturaReal));
        largura = Math.round(larguraReal * escala);
        altura = Math.round(alturaReal * escala);
    }

    float realX(double x) {
        if (!(x >= 0 && x < largura)) throw new IllegalArgumentException("X fora da tela. A largura é " + largura + ".");
        return Math.min(larguraReal - 1, Math.round(x * larguraReal / largura));
    }

    float realY(double y) {
        if (!(y >= 0 && y < altura)) throw new IllegalArgumentException("Y fora da tela. A altura é " + altura + ".");
        return Math.min(alturaReal - 1, Math.round(y * alturaReal / altura));
    }

    int mapaX(int x) {
        return limitar(x * largura / larguraReal, largura);
    }

    int mapaY(int y) {
        return limitar(y * altura / alturaReal, altura);
    }

    private static int limitar(int v, int max) {
        return Math.max(0, Math.min(max - 1, v));
    }
}
