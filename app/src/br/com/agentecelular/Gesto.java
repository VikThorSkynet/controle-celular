package br.com.agentecelular;

import java.util.ArrayList;
import java.util.List;

/** Divide o caminho do dedo em trechos curtos, para respeitar os tempos e poder parar no meio. */
final class Gesto {
    static final int MAXIMO_MS = 30000;
    static final int TRECHO_MS = 400;

    static final class Trecho {
        final float x1, y1, x2, y2;
        final int ms;

        Trecho(float x1, float y1, float x2, float y2, int ms) {
            this.x1 = x1;
            this.y1 = y1;
            this.x2 = x2;
            this.y2 = y2;
            this.ms = ms;
        }
    }

    /** pontos: cada item é {x, y, ms desde o início}. */
    static List<Trecho> dividir(float[][] pontos) {
        if (pontos.length < 2) throw new IllegalArgumentException("O gesto precisa de pelo menos 2 pontos.");
        if (pontos[0][2] != 0) throw new IllegalArgumentException("O primeiro ponto precisa ter ms igual a 0.");
        if (pontos[pontos.length - 1][2] > MAXIMO_MS) throw new IllegalArgumentException("O gesto pode durar no máximo 30 segundos.");
        List<Trecho> trechos = new ArrayList<>();
        for (int i = 1; i < pontos.length; i++) {
            float[] a = pontos[i - 1], b = pontos[i];
            int total = Math.round(b[2]) - Math.round(a[2]);
            if (total < 1) throw new IllegalArgumentException("Os tempos dos pontos precisam ser crescentes.");
            int partes = (total + TRECHO_MS - 1) / TRECHO_MS;
            for (int p = 0; p < partes; p++) {
                int t1 = total * p / partes, t2 = total * (p + 1) / partes;
                trechos.add(new Trecho(entre(a[0], b[0], t1, total), entre(a[1], b[1], t1, total),
                        entre(a[0], b[0], t2, total), entre(a[1], b[1], t2, total), t2 - t1));
            }
        }
        return trechos;
    }

    private static float entre(float a, float b, int t, int total) {
        return a + (b - a) * t / total;
    }

    private Gesto() {}
}
