package br.com.agentecelular;

import java.util.Arrays;
import java.util.List;

/** Testes da lógica que não depende do Android. */
public final class TesteLogica {
    static int feitos;

    static void conferir(boolean ok, String nome) {
        if (!ok) throw new AssertionError("FALHOU: " + nome);
        System.out.println("ok  " + nome);
        feitos++;
    }

    static void recusa(Runnable r, String nome) {
        try {
            r.run();
        } catch (IllegalArgumentException e) {
            conferir(true, nome);
            return;
        }
        conferir(false, nome);
    }

    public static void main(String[] a) throws Exception {
        // 2 s parado à esquerda, vai para a direita em 300 ms, 3 s parado à direita
        float[][] p = {{200, 1800, 0}, {200, 1800, 2000}, {900, 1800, 2300}, {900, 1800, 5300}};
        AndroidFalso x = new AndroidFalso();
        conferir(Gesto.fazer(p, x) && !x.naTela, "gesto com pausas é aceito pelas regras do Android (b-003)");
        conferir(x.descidas == 1 && x.subidas == 1, "o dedo encosta e solta uma vez só");
        conferir(Math.abs(x.saiuDe(200) - 2000) <= 60, "segura 2 s à esquerda");
        conferir(Math.abs(x.hora - 5300) <= 60 && Math.abs(x.chegouEm(900) - 2300) <= 60, "segura 3 s à direita, sem acumular atraso");

        x = new AndroidFalso();
        conferir(Gesto.fazer(new float[][] {{5, 5, 0}, {5, 5, 80}}, x) && x.descidas == 1 && x.hora >= 80, "toque simples");
        x = new AndroidFalso();
        conferir(Gesto.fazer(new float[][] {{5, 5, 0}, {5, 5, 10000}}, x) && !x.naTela && Math.abs(x.hora - 10000) <= 60, "toque longo de 10 s");
        x = new AndroidFalso();
        conferir(Gesto.fazer(new float[][] {{5, 5, 0}, {5.2f, 5, 900}, {300, 5, 1900}}, x) && !x.naTela, "movimento menor que um ponto conta como parado");

        x = new AndroidFalso();
        x.pararEm = 1000;
        conferir(!Gesto.fazer(p, x) && !x.naTela && x.hora < 1100, "PARAR durante a pausa solta o dedo");
        x = new AndroidFalso();
        x.pararEm = 500;
        conferir(!Gesto.fazer(new float[][] {{0, 0, 0}, {1000, 0, 9000}}, x) && !x.naTela && x.hora < 1000, "PARAR durante o movimento solta o dedo em menos de 0,5 s");

        // O fim de um trecho precisa ser igual ao começo do próximo.
        boolean identicos = true;
        for (int largura : new int[] {720, 1080, 1220, 1344, 1440}) {
            Mapa q = new Mapa(largura, 2340);
            for (int k = 1; k < 360; k += 7) {
                List<Gesto.Trecho> r = Gesto.dividir(new float[][] {{q.realX(k), q.realY(k), 0}, {q.realX(3), q.realY(1101), 997}, {q.realX(k), q.realY(9), 1500}});
                for (int i = 1; i < r.size(); i++) {
                    Gesto.Trecho u = r.get(i - 1), v = r.get(i);
                    float fimX = u.x1 + (u.x2 - u.x1), fimY = u.y1 + (u.y2 - u.y1);
                    if (fimX != v.x1 || fimY != v.y1 || v.x1 != Math.rint(v.x1) || v.y1 != Math.rint(v.y1)) identicos = false;
                }
            }
        }
        conferir(identicos, "trechos se encaixam exatamente em qualquer tela");
        recusa(() -> Gesto.dividir(new float[][] {{1, 1, 0}, {2, 2, 0}}), "recusa tempos repetidos");
        recusa(() -> Gesto.dividir(new float[][] {{1, 1, 0}, {2, 2, 30001}}), "recusa gesto maior que 30 s");
        recusa(() -> Gesto.dividir(new float[][] {{1, 1, 0}}), "recusa gesto com um ponto");

        Mapa m = new Mapa(1080, 2400);
        conferir(m.largura == 540 && m.altura == 1200, "tela 1080x2400 vira mapa 540x1200");
        conferir(m.realX(270) == 540 && m.realY(600) == 1200, "centro do mapa é o centro da tela");
        conferir(m.mapaX(540) == 270 && m.mapaY(1200) == 600, "volta da tela para o mapa");
        Mapa d = new Mapa(2400, 1080);
        conferir(d.largura == 1200 && d.altura == 540, "tela deitada");
        Mapa f = new Mapa(1080, 2340);
        conferir(f.realX(f.largura - 0.01) <= 1079 && f.realY(f.altura - 0.01) <= 2339, "borda do mapa continua dentro da tela");
        recusa(() -> m.realX(540), "recusa X fora da tela");
        recusa(() -> m.realY(-1), "recusa Y negativo");
        recusa(() -> m.realX(Double.NaN), "recusa coordenada inválida");

        for (String b : new String[] {"com.nu.production", "com.itau", "br.com.bb.android", "br.com.gabba.Caixa", "com.mercadopago.wallet", Protecao.PROPRIO})
            conferir(Protecao.protegido(b) && !Protecao.podeTocar(b), "protegido: " + b);
        for (String b : new String[] {"com.google.android.permissioncontroller", "com.google.android.packageinstaller", "com.anthropic.claude"})
            conferir(!Protecao.podeTocar(b), "só o dono toca: " + b);
        for (String b : new String[] {"com.google.android.calculator", "com.sec.android.app.launcher", "com.whatsapp", "com.android.systemui", "com.android.settings"})
            conferir(Protecao.podeTocar(b), "liberado: " + b);
        conferir(!Protecao.podeTocar(null), "app desconhecido é recusado");

        List<String> n = Arrays.asList("Calculadora", "Calendário", "Relógio", "Google", "Google Maps");
        conferir(Protecao.procurar(n, "relogio").equals(Arrays.asList(2)), "acha app sem acento");
        conferir(Protecao.procurar(n, "google").equals(Arrays.asList(3)), "nome igual vence nome parecido");
        conferir(Protecao.procurar(n, "cal").size() == 2, "nome ambíguo devolve os dois");
        conferir(Protecao.procurar(n, " ").isEmpty(), "nome vazio não acha nada");

        conferir(Ponte.limparEndereco(" https://ponte.x.workers.dev/mcp/ ").equals("https://ponte.x.workers.dev"), "limpa o endereço");
        recusa(() -> Ponte.limparEndereco("http://ponte.x.dev"), "recusa endereço sem HTTPS");
        recusa(() -> Ponte.limparEndereco("https://a.dev/outro"), "recusa endereço com caminho");
        System.out.println(feitos + " testes de lógica passaram");
    }
}
