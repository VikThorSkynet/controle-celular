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

    public static void main(String[] a) {
        // 2 s parado à esquerda, vai para a direita em 300 ms, 3 s parado à direita
        float[][] p = {{200, 1800, 0}, {200, 1800, 2000}, {900, 1800, 2300}, {900, 1800, 5300}};
        List<Gesto.Trecho> t = Gesto.dividir(p);
        int total = 0, esquerda = 0, direita = 0, maior = 0;
        boolean continuo = true;
        for (int i = 0; i < t.size(); i++) {
            Gesto.Trecho x = t.get(i);
            total += x.ms;
            maior = Math.max(maior, x.ms);
            if (x.x1 == 200 && x.x2 == 200) esquerda += x.ms;
            if (x.x1 == 900 && x.x2 == 900) direita += x.ms;
            if (i > 0 && (x.x1 != t.get(i - 1).x2 || x.y1 != t.get(i - 1).y2)) continuo = false;
        }
        conferir(total == 5300, "gesto dura o tempo pedido");
        conferir(esquerda == 2000 && direita == 3000, "gesto respeita 2 s à esquerda e 3 s à direita");
        conferir(continuo, "gesto não tem saltos (o dedo não solta)");
        conferir(maior <= Gesto.TRECHO_MS, "gesto pode ser parado a cada 0,4 s");
        conferir(Gesto.dividir(new float[][] {{5, 5, 0}, {5, 5, 80}}).size() == 1, "toque simples é um trecho só");
        recusa(() -> Gesto.dividir(new float[][] {{1, 1, 0}, {2, 2, 0}}), "recusa tempos repetidos");
        recusa(() -> Gesto.dividir(new float[][] {{1, 1, 0}, {2, 2, 30001}}), "recusa gesto maior que 30 s");
        recusa(() -> Gesto.dividir(new float[][] {{1, 1, 0}}), "recusa gesto com um ponto");

        Mapa m = new Mapa(1080, 2400);
        conferir(m.largura == 540 && m.altura == 1200, "tela 1080x2400 vira mapa 540x1200");
        conferir(m.realX(270) == 540 && m.realY(600) == 1200, "centro do mapa é o centro da tela");
        conferir(m.mapaX(540) == 270 && m.mapaY(1200) == 600, "volta da tela para o mapa");
        Mapa d = new Mapa(2400, 1080);
        conferir(d.largura == 1200 && d.altura == 540, "tela deitada");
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
