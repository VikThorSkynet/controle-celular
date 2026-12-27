package br.com.agentecelular;

import java.util.ArrayList;
import java.util.List;

/**
 * Move o dedo sem soltar, respeitando os tempos e podendo parar no meio.
 *
 * Regra do Android: um traço que continua outro sem sair do lugar não gera nenhum evento e é cancelado.
 * Por isso, dedo parado não é traço: pressionamos, esperamos e só então seguimos. O dedo continua na tela.
 */
final class Gesto {
    static final int MAXIMO_MS = 30000;
    static final int TRECHO_MS = 400;

    /** Quem mexe na tela de verdade. */
    interface Dedo {
        /** Faz um traço e espera terminar. Se continua, o dedo fica na tela no fim. */
        void traco(float x1, float y1, float x2, float y2, long ms, boolean continua) throws Exception;

        /** Espera até a hora marcada, ou menos se o usuário apertar PARAR. */
        void esperarAte(long hora) throws Exception;

        long agora();

        boolean parou();
    }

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

        boolean parado() {
            return x1 == x2 && y1 == y2;
        }
    }

    /** pontos: cada item é {x, y, ms desde o início}. Devolve false se o usuário parou no meio. */
    static boolean fazer(float[][] pontos, Dedo dedo) throws Exception {
        List<Trecho> trechos = dividir(pontos);
        Trecho unico = trechos.get(0);
        if (trechos.size() == 1 && unico.ms <= TRECHO_MS) { // toque ou arrasto curto
            dedo.traco(unico.x1, unico.y1, unico.x2, unico.y2, unico.ms, false);
            return true;
        }
        long fim = dedo.agora();
        boolean naTela = false;
        for (int i = 0; i < trechos.size(); i++) {
            Trecho t = trechos.get(i);
            boolean ultimo = i == trechos.size() - 1;
            fim += t.ms;
            if (t.parado()) {
                if (!naTela) dedo.traco(t.x1, t.y1, t.x1, t.y1, 1, true); // só encosta
                naTela = true;
                dedo.esperarAte(fim);
            } else {
                // O tempo é medido pelo relógio, para os pequenos atrasos não se somarem.
                dedo.traco(t.x1, t.y1, t.x2, t.y2, Math.max(1, fim - dedo.agora()), !ultimo);
                naTela = !ultimo;
            }
            if (naTela && (ultimo || dedo.parou())) {
                dedo.traco(t.x2, t.y2, t.x2, t.y2, 1, false); // solta
                return ultimo && !dedo.parou();
            }
        }
        return true;
    }

    /** Movimentos viram trechos curtos, em pontos inteiros. Cada pausa é um trecho só. */
    static List<Trecho> dividir(float[][] pontos) {
        if (pontos.length < 2) throw new IllegalArgumentException("O gesto precisa de pelo menos 2 pontos.");
        if (pontos[0][2] != 0) throw new IllegalArgumentException("O primeiro ponto precisa ter ms igual a 0.");
        if (pontos[pontos.length - 1][2] > MAXIMO_MS) throw new IllegalArgumentException("O gesto pode durar no máximo 30 segundos.");
        List<Trecho> trechos = new ArrayList<>();
        for (int i = 1; i < pontos.length; i++) {
            float[] a = pontos[i - 1], b = pontos[i];
            int total = Math.round(b[2]) - Math.round(a[2]);
            if (total < 1) throw new IllegalArgumentException("Os tempos dos pontos precisam ser crescentes.");
            boolean parado = Math.round(a[0]) == Math.round(b[0]) && Math.round(a[1]) == Math.round(b[1]);
            int partes = parado ? 1 : (total + TRECHO_MS - 1) / TRECHO_MS;
            for (int p = 0; p < partes; p++) {
                int t1 = total * p / partes, t2 = total * (p + 1) / partes;
                trechos.add(new Trecho(entre(a[0], b[0], t1, total), entre(a[1], b[1], t1, total),
                        entre(a[0], b[0], t2, total), entre(a[1], b[1], t2, total), t2 - t1));
            }
        }
        return trechos;
    }

    private static float entre(float a, float b, int t, int total) {
        return Math.round(a + (b - a) * t / total);
    }

    private Gesto() {}
}
