package br.com.agentecelular;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Apps em que o agente não entra. Esta trava fica no celular: o Claude não consegue mudá-la. */
final class Protecao {
    static final String PROPRIO = "br.com.agentecelular";

    // Pedaços do nome interno (pacote) de bancos, carteiras e senhas. A lista não cobre todos.
    private static final String[] PROTEGIDOS = {
        PROPRIO, "bank", "banco", "itau", "bradesco", "santander", "caixa", "com.nu.production", "intermedium",
        "bb.android", "picpay", "mercadopago", "pagseguro", "pagbank", "paypal", "wallet", "sicoob", "sicredi",
        "banrisul", "neon", "c6bank", "btg", "xpinvest", "binance", "authenticator", "bitwarden", "1password", "lastpass",
    };
    // Telas em que só o dono do celular pode tocar: permissões, instalação e o próprio Claude.
    private static final String[] SO_O_DONO = {"permissioncontroller", "packageinstaller", "com.anthropic."};

    static boolean protegido(String pacote) {
        return contem(pacote, PROTEGIDOS);
    }

    static boolean podeTocar(String pacote) {
        return pacote != null && !protegido(pacote) && !contem(pacote, SO_O_DONO);
    }

    private static boolean contem(String pacote, String[] lista) {
        if (pacote == null) return false;
        String p = pacote.toLowerCase(Locale.ROOT);
        for (String item : lista) if (p.contains(item)) return true;
        return false;
    }

    static String simples(String s) {
        return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).trim();
    }

    /** Índices dos apps que combinam com o nome: primeiro iguais, depois começo, depois qualquer parte. */
    static List<Integer> procurar(List<String> nomes, String pedido) {
        String alvo = simples(pedido);
        for (int nivel = 0; nivel < 3; nivel++) {
            List<Integer> achados = new ArrayList<>();
            for (int i = 0; i < nomes.size(); i++) {
                String nome = simples(nomes.get(i));
                boolean combina = nivel == 0 ? nome.equals(alvo) : nivel == 1 ? nome.startsWith(alvo) : nome.contains(alvo);
                if (!alvo.isEmpty() && combina) achados.add(i);
            }
            if (!achados.isEmpty()) return achados;
        }
        return new ArrayList<>();
    }

    private Protecao() {}
}
