package br.com.agentecelular;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.TypedArray;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.security.SecureRandom;

/** Única tela do app: ativar, copiar a chave, informar o endereço, testar e ligar. */
public final class TelaPrincipal extends Activity {
    private final Handler relogio = new Handler();
    private SharedPreferences dados;
    private TextView estado;
    private Button acessibilidade, ligar, testar;
    private EditText endereco;
    private static volatile String resultadoTeste;

    private final Runnable atualizar = new Runnable() {
        @Override
        public void run() {
            Controle c = Controle.ativo;
            acessibilidade.setText(c != null ? "1. Acessibilidade ativada ✓" : "1. Ativar acessibilidade");
            ligar.setText(c != null && c.ligado() ? "DESLIGAR" : "5. LIGAR");
            ligar.setEnabled(c != null);
            testar.setEnabled(c != null && !c.ligado());
            String r = resultadoTeste;
            estado.setText("Situação: " + (c == null ? "falta ativar a acessibilidade" : Controle.situacao) + (r == null ? "" : "\n\nTeste:\n" + r));
            relogio.postDelayed(this, 500);
        }
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        dados = getSharedPreferences("dados", MODE_PRIVATE);
        if (!dados.contains("chave")) novaChave();

        int margem = Math.round(20 * getResources().getDisplayMetrics().density);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(margem, margem, margem, margem);

        estado = texto(l, "");
        acessibilidade = botao(l, "", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            }
        });
        testar = botao(l, "2. Testar toque (sem internet)", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                testar();
            }
        });
        botao(l, "Copiar resultado do teste", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Resultado", estado.getText()));
                aviso("Resultado copiado. Cole no chat.");
            }
        });
        botao(l, "3. Copiar chave", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE))
                        .setPrimaryClip(ClipData.newPlainText("Chave", dados.getString("chave", "")));
                aviso("Chave copiada. Ela dá controle do celular: não mande para ninguém.");
            }
        });
        texto(l, "4. Endereço da ponte:");
        endereco = new EditText(this);
        endereco.setSingleLine(true);
        endereco.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        endereco.setHint("https://ponte-celular.onrender.com");
        endereco.setText(dados.getString("endereco", ""));
        l.addView(endereco);
        ligar = botao(l, "5. LIGAR", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ligarOuDesligar();
            }
        });
        texto(l, "Enquanto estiver ligado, um botão vermelho PARAR fica na tela. O app desliga sozinho após 15 minutos sem uso.");
        botao(l, "Trocar a chave", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmarTroca();
            }
        });

        ScrollView s = new ScrollView(this);
        s.setFitsSystemWindows(true);
        s.addView(l);
        setContentView(s);
    }

    @Override
    protected void onResume() {
        super.onResume();
        atualizar.run();
    }

    @Override
    protected void onPause() {
        relogio.removeCallbacks(atualizar);
        super.onPause();
    }

    private void ligarOuDesligar() {
        Controle c = Controle.ativo;
        if (c == null) return;
        if (c.ligado()) {
            c.desligar();
            return;
        }
        try {
            String e = Ponte.limparEndereco(endereco.getText().toString());
            endereco.setText(e);
            dados.edit().putString("endereco", e).apply();
            c.ligar(e, dados.getString("chave", ""));
        } catch (IllegalArgumentException e) {
            aviso(e.getMessage());
        }
    }

    private void testar() {
        final Controle c = Controle.ativo;
        if (c == null) return;
        resultadoTeste = "em andamento. Não toque na tela por uns 10 segundos.";
        new Thread(new Runnable() {
            @Override
            public void run() {
                resultadoTeste = c.testar();
            }
        }).start();
    }

    private void confirmarTroca() {
        new AlertDialog.Builder(this)
                .setTitle("Trocar a chave?")
                .setMessage("Você precisará colocar a chave nova no Render e no conector do Claude.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Trocar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int i) {
                        if (Controle.ativo != null) Controle.ativo.desligar();
                        novaChave();
                        aviso("Chave trocada. Copie de novo.");
                    }
                }).show();
    }

    private void novaChave() {
        byte[] b = new byte[32];
        new SecureRandom().nextBytes(b);
        StringBuilder s = new StringBuilder();
        for (byte x : b) s.append(String.format("%02x", x));
        dados.edit().putString("chave", s.toString()).apply();
    }

    private TextView texto(LinearLayout l, String t) {
        TextView v = new TextView(this);
        v.setText(t);
        v.setTextSize(16);
        v.setTextColor(corDoTexto());
        v.setPadding(0, 24, 0, 24);
        l.addView(v);
        return v;
    }

    private Button botao(LinearLayout l, String t, View.OnClickListener acao) {
        Button b = new Button(this);
        b.setText(t);
        b.setAllCaps(false);
        b.setOnClickListener(acao);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Math.round(10 * getResources().getDisplayMetrics().density);
        l.addView(b, lp);
        return b;
    }

    private int corDoTexto() {
        TypedArray t = obtainStyledAttributes(new int[] {android.R.attr.textColorPrimary});
        int cor = t.getColor(0, 0xFF808080);
        t.recycle();
        return cor;
    }

    private void aviso(String t) {
        Toast.makeText(this, t, Toast.LENGTH_LONG).show();
    }
}
