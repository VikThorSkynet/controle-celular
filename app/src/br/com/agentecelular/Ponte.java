package br.com.agentecelular;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONObject;

/** Busca comandos na ponte, executa no aparelho e devolve o resultado. O celular nunca recebe conexões. */
final class Ponte implements Runnable {
    interface Aparelho {
        JSONObject executar(JSONObject comando) throws Exception;

        void situacao(String texto);

        /** Chamado uma vez, quando a ponte termina. */
        void terminou(String motivo);
    }

    static final long INATIVIDADE_MS = 15 * 60 * 1000;

    private final String endereco, chave;
    private final Aparelho aparelho;
    private volatile boolean ligada = true;
    private volatile HttpURLConnection busca;

    Ponte(String endereco, String chave, Aparelho aparelho) {
        this.endereco = endereco;
        this.chave = chave;
        this.aparelho = aparelho;
    }

    /** Aceita o endereço da ponte com ou sem barra ou /mcp no fim. Só HTTPS. */
    static String limparEndereco(String texto) {
        String s = texto.trim().replaceAll("/+$", "").replaceAll("/mcp$", "");
        if (!s.matches("https://[A-Za-z0-9.-]+(:\\d+)?")) throw new IllegalArgumentException("O endereço precisa ser como https://ponte-celular.onrender.com");
        return s;
    }

    @Override
    public void run() {
        long ultimo = System.nanoTime();
        String motivo = "Desligado";
        while (ligada) {
            if ((System.nanoTime() - ultimo) / 1000000 > INATIVIDADE_MS) {
                motivo = "Desligado após 15 minutos sem uso";
                break;
            }
            try {
                JSONObject comando = buscar();
                if (comando == null || !ligada) continue;
                ultimo = System.nanoTime();
                JSONObject resposta;
                try {
                    resposta = aparelho.executar(comando);
                } catch (Throwable e) {
                    String m = e.getMessage();
                    resposta = new JSONObject().put("erro", m == null ? "Falha no celular: " + e.getClass().getSimpleName() : m);
                }
                responder(resposta.put("id", comando.getString("id")));
                ultimo = System.nanoTime();
            } catch (Recusada e) {
                motivo = e.getMessage();
                break;
            } catch (Exception e) {
                if (!ligada) break;
                aparelho.situacao("Sem conexão com a ponte. Se ela estava parada, leva cerca de 1 minuto para acordar. Tentando de novo...");
                dormir(3000);
            }
        }
        ligada = false;
        try {
            pedir("POST", "/celular/sair", "{}", 5000);
        } catch (Exception ignorada) {
            // Sem internet: a ponte percebe sozinha que o celular saiu.
        }
        aparelho.terminou(motivo);
    }

    /** Pode ser chamado de qualquer thread, menos da principal. */
    void parar() {
        ligada = false;
        HttpURLConnection c = busca;
        if (c != null) c.disconnect();
    }

    private JSONObject buscar() throws Exception {
        String corpo = pedir("GET", "/celular/buscar", null, 40000);
        if (ligada) aparelho.situacao("LIGADO: esperando comandos do Claude");
        return corpo.isEmpty() ? null : new JSONObject(corpo);
    }

    private void responder(JSONObject resposta) throws Exception {
        for (int tentativa = 1; ; tentativa++) {
            try {
                pedir("POST", "/celular/responder", resposta.toString(), 20000);
                return;
            } catch (Recusada e) {
                throw e;
            } catch (IOException e) {
                if (tentativa == 3) throw e;
                dormir(500);
            }
        }
    }

    private String pedir(String metodo, String caminho, String corpo, int esperaMs) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(endereco + caminho).openConnection();
        if (metodo.equals("GET")) busca = c;
        try {
            c.setRequestMethod(metodo);
            c.setInstanceFollowRedirects(false); // a chave nunca segue para outro endereço
            c.setConnectTimeout(10000);
            c.setReadTimeout(esperaMs);
            c.setRequestProperty("Authorization", "Bearer " + chave);
            if (corpo != null) {
                byte[] bytes = corpo.getBytes("UTF-8");
                c.setDoOutput(true);
                c.setRequestProperty("Content-Type", "application/json");
                c.setFixedLengthStreamingMode(bytes.length);
                try (OutputStream saida = c.getOutputStream()) {
                    saida.write(bytes);
                }
            }
            int codigo = c.getResponseCode();
            if (codigo == 401) throw new Recusada("A ponte recusou a chave. Confira o valor de CHAVE no Render.");
            if (codigo == 410) return ""; // resposta chegou tarde demais
            if (codigo < 200 || codigo > 299) throw new IOException("A ponte respondeu " + codigo);
            if (codigo == 204) return "";
            try (InputStream entrada = c.getInputStream()) {
                ByteArrayOutputStream tudo = new ByteArrayOutputStream();
                byte[] parte = new byte[8192];
                for (int n; (n = entrada.read(parte)) > 0; ) tudo.write(parte, 0, n);
                return tudo.toString("UTF-8");
            }
        } finally {
            if (metodo.equals("GET")) busca = null;
            c.disconnect();
        }
    }

    private static void dormir(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static final class Recusada extends IOException {
        Recusada(String m) {
            super(m);
        }
    }
}
