package br.com.agentecelular;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.app.KeyguardManager;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.ColorSpace;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.hardware.HardwareBuffer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import android.widget.TextView;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.json.JSONArray;
import org.json.JSONObject;

/** Mãos e olhos: executa os comandos usando o serviço de acessibilidade. */
public final class Controle extends AccessibilityService implements Ponte.Aparelho {
    private static final int OVERLAY_ACESSIBILIDADE = 2032; // WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY
    private static final int ACAO_ENTER = 0x01020054; // android.R.id.accessibilityActionImeEnter
    private static final int MAX_ITENS = 150;

    static volatile Controle ativo;
    static volatile String situacao = "Desligado";

    private final Handler principal = new Handler(Looper.getMainLooper());
    private volatile Ponte ponte;
    private volatile boolean permitido; // vira false assim que o usuário aperta PARAR
    private volatile String ultimoPacote;
    private View botaoParar;

    @Override
    protected void onServiceConnected() {
        ativo = this;
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent e) {
        CharSequence p = e.getPackageName();
        if (p != null && !Protecao.PROPRIO.contentEquals(p)) ultimoPacote = p.toString();
    }

    @Override
    public void onInterrupt() {}

    @Override
    public void onDestroy() {
        ativo = null;
        desligar();
        super.onDestroy();
    }

    // ---------- ligar e desligar (thread principal) ----------

    boolean ligado() {
        return ponte != null;
    }

    void ligar(String endereco, String chave) {
        if (ponte != null) return;
        permitido = true;
        situacao = "Conectando...";
        ponte = new Ponte(endereco, chave, this);
        new Thread(ponte, "ponte").start();
        mostrarBotaoParar();
    }

    void desligar() {
        permitido = false;
        esconderBotaoParar();
        final Ponte p = ponte;
        if (p == null) return;
        situacao = "Desligando...";
        new Thread(new Runnable() {
            @Override
            public void run() {
                p.parar();
            }
        }).start();
    }

    @Override
    public void situacao(String texto) {
        if (permitido) situacao = texto;
    }

    @Override
    public void terminou(final String motivo) {
        principal.post(new Runnable() {
            @Override
            public void run() {
                permitido = false;
                ponte = null;
                situacao = motivo;
                esconderBotaoParar();
            }
        });
    }

    private void mostrarBotaoParar() {
        if (botaoParar != null) return;
        float dp = getResources().getDisplayMetrics().density;
        TextView b = new TextView(this);
        b.setText("■ PARAR");
        b.setTextColor(Color.WHITE);
        b.setTextSize(15);
        b.setGravity(Gravity.CENTER);
        b.setMinHeight(Math.round(48 * dp));
        b.setPadding(Math.round(16 * dp), 0, Math.round(16 * dp), 0);
        GradientDrawable fundo = new GradientDrawable();
        fundo.setColor(Color.rgb(198, 40, 40));
        fundo.setCornerRadius(24 * dp);
        b.setBackground(fundo);
        b.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                desligar();
            }
        });
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
                OVERLAY_ACESSIBILIDADE, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.END;
        lp.y = Math.round(72 * dp);
        janelas().addView(b, lp);
        botaoParar = b;
    }

    private void esconderBotaoParar() {
        if (botaoParar == null) return;
        janelas().removeView(botaoParar);
        botaoParar = null;
    }

    private WindowManager janelas() {
        return (WindowManager) getSystemService(WINDOW_SERVICE);
    }

    // ---------- comandos (thread da ponte) ----------

    @Override
    public JSONObject executar(JSONObject comando) throws Exception {
        String acao = comando.getString("acao");
        JSONObject d = comando.getJSONObject("dados");
        conferirPermissao();
        if (acao.equals("ver_tela")) return lerTela(d.optBoolean("print"));

        String feito;
        if (acao.equals("tocar")) feito = tocar(d);
        else if (acao.equals("gesto")) feito = gesto(d.getJSONArray("pontos"));
        else if (acao.equals("digitar")) feito = digitar(d.getString("texto"));
        else if (acao.equals("tecla")) feito = tecla(d.getString("nome"));
        else if (acao.equals("abrir_app")) feito = abrirApp(d.getString("nome"));
        else throw new IllegalArgumentException("Atualize o app do celular: ele não conhece \"" + acao + "\".");

        Thread.sleep(acao.equals("abrir_app") ? 1500 : 700); // tempo para a tela mudar
        String tela;
        try {
            tela = lerTela(false).getString("texto");
        } catch (IllegalStateException e) {
            tela = e.getMessage();
        }
        return new JSONObject().put("texto", feito + "\n\n" + tela);
    }

    private void conferirPermissao() {
        if (!permitido) throw new IllegalStateException("O usuário apertou PARAR. Não envie mais comandos.");
        if (((KeyguardManager) getSystemService(KEYGUARD_SERVICE)).isKeyguardLocked())
            throw new IllegalStateException("O celular está bloqueado. Peça para o usuário desbloquear.");
    }

    private Mapa mapa() {
        Point p = new Point();
        janelas().getDefaultDisplay().getRealSize(p);
        return new Mapa(p.x, p.y);
    }

    // ---------- olhos ----------

    private JSONObject lerTela(boolean comPrint) throws Exception {
        Mapa mapa = mapa();
        List<AccessibilityWindowInfo> janelas = janelasDeCimaParaBaixo();
        for (AccessibilityWindowInfo j : janelas) {
            String p = pacote(j);
            if (j.getType() == AccessibilityWindowInfo.TYPE_APPLICATION && Protecao.protegido(p == null ? ultimoPacote : p))
                throw new IllegalStateException("Há um app protegido na tela (banco, senhas ou o próprio Agente). Não posso ver nem tocar. Use tecla inicio ou abrir_app.");
        }
        AccessibilityNodeInfo raizAtiva = getRootInActiveWindow();
        StringBuilder s = new StringBuilder();
        s.append("App: ").append(raizAtiva == null ? ultimoPacote : raizAtiva.getPackageName());
        s.append("\nTela: ").append(mapa.largura).append(" x ").append(mapa.altura).append("\nX,Y | tipo | texto\n");
        int[] itens = {0};
        for (AccessibilityWindowInfo j : janelas) {
            AccessibilityNodeInfo raiz = j.getRoot();
            if (raiz != null && !Protecao.protegido(pacote(j))) listar(raiz, mapa, s, itens);
        }
        if (itens[0] == 0) s.append("(nenhum elemento legível; peça print=true)\n");
        if (itens[0] >= MAX_ITENS) s.append("(lista cortada em ").append(MAX_ITENS).append(" itens)\n");
        JSONObject r = new JSONObject().put("texto", s.toString());
        if (comPrint) r.put("imagem", tirarPrint(mapa));
        return r;
    }

    private void listar(AccessibilityNodeInfo no, Mapa mapa, StringBuilder s, int[] itens) {
        if (itens[0] >= MAX_ITENS || !no.isVisibleToUser()) return;
        CharSequence texto = no.getText();
        if (texto == null || texto.length() == 0) texto = no.getContentDescription();
        boolean temTexto = texto != null && texto.toString().trim().length() > 0;
        if (temTexto || no.isClickable() || no.isEditable() || no.isScrollable()) {
            Rect r = new Rect();
            no.getBoundsInScreen(r);
            if (r.width() > 0 && r.height() > 0) {
                String tipo = no.isEditable() ? "campo" : no.isClickable() ? "botão" : no.isScrollable() ? "rolagem" : "texto";
                if (no.isCheckable()) tipo += no.isChecked() ? " marcado" : " desmarcado";
                if (no.isFocused() && no.isEditable()) tipo += " selecionado";
                if (!no.isEnabled()) tipo += " inativo";
                String t = no.isPassword() ? "(senha oculta)" : temTexto ? texto.toString().replaceAll("\\s+", " ").trim() : nomeInterno(no);
                if (t.length() > 160) t = t.substring(0, 160) + "...";
                s.append(mapa.mapaX(r.centerX())).append(',').append(mapa.mapaY(r.centerY()))
                        .append(" | ").append(tipo).append(" | ").append(t).append('\n');
                itens[0]++;
            }
        }
        for (int i = 0; i < no.getChildCount(); i++) {
            AccessibilityNodeInfo filho = no.getChild(i);
            if (filho != null) listar(filho, mapa, s, itens);
        }
    }

    /** Botão sem texto próprio: usa o nome interno, que costuma dizer para que ele serve. */
    private static String nomeInterno(AccessibilityNodeInfo no) {
        String id = no.getViewIdResourceName();
        return id == null ? "(sem texto)" : "(" + id.substring(id.indexOf('/') + 1) + ")";
    }

    private String tirarPrint(final Mapa mapa) throws Exception {
        final CountDownLatch pronto = new CountDownLatch(1);
        final String[] imagem = {null};
        final String[] erro = {"O Android não entregou o print."};
        takeScreenshot(0, new java.util.concurrent.Executor() {
            @Override
            public void execute(Runnable r) {
                new Thread(r).start();
            }
        }, new TakeScreenshotCallback() {
            @Override
            public void onSuccess(ScreenshotResult res) {
                HardwareBuffer buffer = res.getHardwareBuffer();
                try {
                    // Método público desde o Android 10; chamado assim porque compilamos com uma biblioteca mais antiga.
                    Bitmap original = (Bitmap) Bitmap.class
                            .getMethod("wrapHardwareBuffer", HardwareBuffer.class, ColorSpace.class)
                            .invoke(null, buffer, res.getColorSpace());
                    Bitmap comum = original.copy(Bitmap.Config.ARGB_8888, false);
                    Bitmap menor = Bitmap.createScaledBitmap(comum, mapa.largura, mapa.altura, true);
                    ByteArrayOutputStream jpg = new ByteArrayOutputStream();
                    menor.compress(Bitmap.CompressFormat.JPEG, 70, jpg);
                    imagem[0] = Base64.encodeToString(jpg.toByteArray(), Base64.NO_WRAP);
                } catch (Exception e) {
                    erro[0] = "Falha ao converter o print: " + e;
                } finally {
                    buffer.close();
                    pronto.countDown();
                }
            }

            @Override
            public void onFailure(int codigo) {
                erro[0] = codigo == 3 ? "Prints rápidos demais. Espere um segundo." : "O Android recusou o print (código " + codigo + ").";
                pronto.countDown();
            }
        });
        pronto.await(8, TimeUnit.SECONDS);
        if (imagem[0] == null) throw new IllegalStateException(erro[0]);
        return imagem[0];
    }

    private List<AccessibilityWindowInfo> janelasDeCimaParaBaixo() {
        List<AccessibilityWindowInfo> lista = new ArrayList<>(getWindows());
        Collections.sort(lista, new Comparator<AccessibilityWindowInfo>() {
            @Override
            public int compare(AccessibilityWindowInfo a, AccessibilityWindowInfo b) {
                return b.getLayer() - a.getLayer();
            }
        });
        return lista;
    }

    private static String pacote(AccessibilityWindowInfo j) {
        AccessibilityNodeInfo raiz = j.getRoot();
        return raiz == null || raiz.getPackageName() == null ? null : raiz.getPackageName().toString();
    }

    // ---------- mãos ----------

    private String tocar(JSONObject d) throws Exception {
        Mapa mapa = mapa();
        int ms = Math.max(50, Math.min(10000, d.optInt("segurar_ms", 80)));
        float x = mapa.realX(d.getDouble("x")), y = mapa.realY(d.getDouble("y"));
        moverDedo(new float[][] {{x, y, 0}, {x, y, ms}});
        return "Toque feito.";
    }

    private String gesto(JSONArray pontos) throws Exception {
        Mapa mapa = mapa();
        float[][] reais = new float[pontos.length()][];
        for (int i = 0; i < reais.length; i++) {
            JSONObject p = pontos.getJSONObject(i);
            reais[i] = new float[] {mapa.realX(p.getDouble("x")), mapa.realY(p.getDouble("y")), (float) p.getDouble("ms")};
        }
        moverDedo(reais);
        return "Gesto feito.";
    }

    /** Encadeia os trechos sem soltar o dedo. Entre um e outro, confere se o usuário apertou PARAR. */
    private void moverDedo(float[][] pontos) throws Exception {
        List<Gesto.Trecho> trechos = Gesto.dividir(pontos);
        for (float[] p : pontos) conferirPonto(p[0], p[1]);
        GestureDescription.StrokeDescription traco = null;
        for (int i = 0; i < trechos.size(); i++) {
            Gesto.Trecho t = trechos.get(i);
            boolean continua = i < trechos.size() - 1;
            Path caminho = new Path();
            caminho.moveTo(t.x1, t.y1);
            if (t.x1 != t.x2 || t.y1 != t.y2) caminho.lineTo(t.x2, t.y2);
            traco = traco == null
                    ? new GestureDescription.StrokeDescription(caminho, 0, t.ms, continua)
                    : traco.continueStroke(caminho, 0, t.ms, continua);
            enviar(traco);
            if (continua && !permitido) {
                Path fim = new Path();
                fim.moveTo(t.x2, t.y2);
                enviar(traco.continueStroke(fim, 0, 1, false)); // solta o dedo
                conferirPermissao();
            }
        }
    }

    private void enviar(GestureDescription.StrokeDescription traco) throws Exception {
        final CountDownLatch fim = new CountDownLatch(1);
        final boolean[] ok = {false};
        boolean aceito = dispatchGesture(new GestureDescription.Builder().addStroke(traco).build(), new GestureResultCallback() {
            @Override
            public void onCompleted(GestureDescription g) {
                ok[0] = true;
                fim.countDown();
            }

            @Override
            public void onCancelled(GestureDescription g) {
                fim.countDown();
            }
        }, principal);
        if (!aceito) throw new IllegalStateException("O Android recusou o toque.");
        if (!fim.await(traco.getDuration() + 5000, TimeUnit.MILLISECONDS) || !ok[0])
            throw new IllegalStateException("O toque foi interrompido, talvez porque o usuário tocou na tela ao mesmo tempo.");
    }

    private void conferirPonto(float x, float y) {
        String dono = ultimoPacote;
        for (AccessibilityWindowInfo j : janelasDeCimaParaBaixo()) {
            if (j.getType() == AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY) continue;
            Rect r = new Rect();
            j.getBoundsInScreen(r);
            if (r.contains((int) x, (int) y)) {
                String p = pacote(j);
                if (p != null) dono = p;
                break;
            }
        }
        if (!Protecao.podeTocar(dono))
            throw new IllegalStateException("Não posso tocar nesta tela (" + dono + "). Bancos, senhas, permissões, instalação e o app do Claude são só do usuário. Abra outro app com abrir_app.");
    }

    private AccessibilityNodeInfo campoSelecionado() {
        AccessibilityNodeInfo campo = findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
        if (campo == null || !campo.isEditable()) throw new IllegalStateException("Nenhum campo de texto selecionado. Toque no campo antes.");
        String p = campo.getPackageName() == null ? null : campo.getPackageName().toString();
        if (campo.isPassword() || !Protecao.podeTocar(p)) throw new IllegalStateException("Este campo é só do usuário (senha ou app protegido). Peça para ele digitar.");
        return campo;
    }

    private String digitar(String texto) {
        Bundle b = new Bundle();
        b.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, texto);
        if (!campoSelecionado().performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, b)) throw new IllegalStateException("O app não aceitou o texto.");
        return "Texto digitado.";
    }

    private String tecla(String nome) {
        boolean ok;
        if (nome.equals("enter")) ok = campoSelecionado().performAction(ACAO_ENTER);
        else if (nome.equals("voltar")) ok = performGlobalAction(GLOBAL_ACTION_BACK);
        else if (nome.equals("inicio")) ok = performGlobalAction(GLOBAL_ACTION_HOME);
        else if (nome.equals("recentes")) ok = performGlobalAction(GLOBAL_ACTION_RECENTS);
        else if (nome.equals("notificacoes")) ok = performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS);
        else throw new IllegalArgumentException("Tecla desconhecida: " + nome);
        if (!ok) throw new IllegalStateException("O Android não aceitou a tecla " + nome + ".");
        return "Tecla " + nome + " apertada.";
    }

    private String abrirApp(String nome) {
        List<ResolveInfo> apps = getPackageManager().queryIntentActivities(
                new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0);
        List<String> nomes = new ArrayList<>();
        for (ResolveInfo a : apps) nomes.add(a.loadLabel(getPackageManager()).toString());
        List<Integer> achados = Protecao.procurar(nomes, nome);
        if (achados.isEmpty()) throw new IllegalStateException("Não achei o app \"" + nome + "\".");
        if (achados.size() > 1) {
            StringBuilder s = new StringBuilder("Há mais de um app parecido: ");
            for (int i : achados) s.append(nomes.get(i)).append("; ");
            throw new IllegalStateException(s.append("diga o nome completo.").toString());
        }
        ResolveInfo app = apps.get(achados.get(0));
        String p = app.activityInfo.packageName;
        if (Protecao.protegido(p)) throw new IllegalStateException("\"" + nomes.get(achados.get(0)) + "\" é um app protegido. Só o usuário pode abrir.");
        startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                .setClassName(p, app.activityInfo.name)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED));
        return "Abri " + nomes.get(achados.get(0)) + ".";
    }

    // ---------- teste sem internet ----------

    /** Vai para a tela inicial, lê, tira print e arrasta para os lados. Devolve um resumo. */
    String testar() {
        boolean antes = permitido;
        permitido = true;
        StringBuilder s = new StringBuilder();
        try {
            tecla("inicio");
            Thread.sleep(1200);
            String tela = lerTela(false).getString("texto");
            s.append("Leitura: OK, ").append(tela.split("\n").length - 3).append(" itens\n");
            s.append("Print: OK, ").append(tirarPrint(mapa()).length() * 3 / 4 / 1024).append(" KB\n");
            Mapa m = mapa();
            float y = m.alturaReal * 0.5f, a = m.larguraReal * 0.7f, b = m.larguraReal * 0.3f;
            moverDedo(new float[][] {{a, y, 0}, {b, y, 500}, {b, y, 1000}, {a, y, 1500}});
            s.append("Gesto: OK");
        } catch (Exception e) {
            s.append("FALHOU: ").append(e.getMessage() == null ? e.toString() : e.getMessage());
        } finally {
            permitido = antes && ponte != null;
        }
        return s.toString();
    }
}
