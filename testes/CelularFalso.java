package br.com.agentecelular;

import org.json.JSONObject;

/** Usa a classe Ponte de verdade com um aparelho de mentira. Uso: CelularFalso endereco chave */
public final class CelularFalso {
    public static void main(String[] a) throws Exception {
        final Ponte[] p = {null};
        p[0] = new Ponte(a[0], a[1], new Ponte.Aparelho() {
            public JSONObject executar(JSONObject c) throws Exception {
                String acao = c.getString("acao");
                JSONObject d = c.getJSONObject("dados");
                if (acao.equals("ver_tela")) {
                    JSONObject r = new JSONObject().put("texto", "App: teste ção");
                    if (d.optBoolean("print")) r.put("imagem", new String(new char[400000]).replace('\0', 'A'));
                    return r;
                }
                if (acao.equals("tecla") && d.getString("nome").equals("recentes")) { // simula o botão PARAR
                    p[0].parar();
                    throw new IllegalStateException("O usuário apertou PARAR.");
                }
                if (acao.equals("digitar")) throw new IllegalStateException("Este campo é só do usuário");
                return new JSONObject().put("texto", acao + " " + d);
            }

            public void situacao(String s) {}

            public void terminou(String motivo) {
                System.out.println("TERMINOU: " + motivo);
            }
        });
        p[0].run();
    }
}
