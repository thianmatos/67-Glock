package com.christian.glock67;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class SettingsActivity extends Activity {
    private boolean dark;
    private int cBg, cCard, cText, cSub, cChipText, cValBg;

    private float dp(float v) { return v * getResources().getDisplayMetrics().density; }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        dark = Prefs.isDark(this);
        cBg = dark ? Color.rgb(11,17,32) : Color.rgb(244,247,250);
        cCard = dark ? Color.rgb(23,32,51) : Color.WHITE;
        cText = dark ? Color.rgb(241,245,249) : Color.rgb(17,24,39);
        cSub = dark ? Color.rgb(148,163,184) : Color.rgb(100,116,139);
        cChipText = dark ? Color.rgb(147,197,253) : Color.rgb(30,64,175);
        cValBg = dark ? Color.rgb(30,58,95) : Color.rgb(219,234,254);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(cBg);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int sidePad = Fit.sidePadDp(this);
        root.setPadding((int) dp(sidePad), (int) dp(18), (int) dp(sidePad), (int) dp(40));
        scroll.addView(root);

        // Cabeçalho no mesmo estilo da tela principal
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        int hPad = Fit.headerPadDp(this);
        header.setPadding((int) dp(hPad), (int) dp(hPad), (int) dp(hPad), (int) dp(hPad + 2));
        GradientDrawable hg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                dark ? new int[]{Color.rgb(6,46,38), Color.rgb(17,38,71), Color.rgb(23,48,92)}
                     : new int[]{Color.rgb(209,250,229), Color.rgb(219,234,254), Color.rgb(191,219,254)});
        hg.setCornerRadius(dp(28));
        header.setBackground(hg);
        header.setElevation(dp(3));
        ImageView logo = new ImageView(this);
        logo.setImageResource(dark ? R.drawable.logo_white : R.drawable.logo_black);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        logo.setContentDescription("67 Glock");
        float logoW = Math.min(110f, Math.max(72f, Fit.contentDp(this) * 0.4f));
        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams((int) dp(logoW), (int) dp(logoW * 0.82f));
        logoLp.setMargins(0, 0, 0, (int) dp(12));
        header.addView(logo, logoLp);
        TextView title = text("Configurações", 32, true, dark ? Color.WHITE : Color.rgb(15,23,42));
        Fit.text(title, 22, 32);
        header.addView(title);
        header.addView(text("67 Glock · By @thianmatos", 14, false,
                dark ? Color.rgb(203,213,225) : Color.rgb(71,85,105)));
        root.addView(header);

        // Modo escuro
        LinearLayout temaCard = card();
        temaCard.addView(section("Modo escuro"));
        temaCard.addView(text("Escolha a aparência do app. A mira sobre os jogos não muda.",
                13, false, cSub));
        int tema = Prefs.tema(this);
        temaCard.addView(option("Claro", tema == 1, () -> setTema(1)));
        temaCard.addView(option("Escuro", tema == 2, () -> setTema(2)));
        temaCard.addView(option("Seguir o sistema", tema == 0, () -> setTema(0)));
        root.addView(temaCard);

        // Tutorial do bloco no painel, pra rever quando quiser
        LinearLayout tutorialCard = card();
        tutorialCard.addView(section("Tutorial"));
        tutorialCard.addView(text("Veja de novo como adicionar o bloco do 67 Glock "
                + "no painel de notificações pra ligar e desligar a mira sem abrir o app.",
                13, false, cSub));
        Button tutorialBtn = pill("Tutorial painel de controle",
                dark ? Color.rgb(37,99,235) : Color.rgb(15,23,42), Color.WHITE);
        tutorialBtn.setOnClickListener(v -> showPanelTutorial());
        tutorialCard.addView(tutorialBtn);
        root.addView(tutorialCard);

        // Compartilhar o app por link
        LinearLayout shareCard = card();
        shareCard.addView(section("Compartilhar"));
        shareCard.addView(text("Envie o 67 Glock pra alguém pelo link de download, "
                + "sem precisar mandar o arquivo do app.",
                13, false, cSub));
        Button shareBtn = pill("Compartilhar o app",
                dark ? Color.rgb(37,99,235) : Color.rgb(15,23,42), Color.WHITE);
        shareBtn.setOnClickListener(v -> shareApp());
        shareCard.addView(shareBtn);
        root.addView(shareCard);

        // Espaço reservado pras próximas configurações
        LinearLayout soonCard = card();
        soonCard.addView(section("Em breve"));
        soonCard.addView(text("Novas opções do 67 Glock vão aparecer aqui nas próximas atualizações.",
                13, false, cSub));
        root.addView(soonCard);

        Button back = pill("Voltar", dark ? Color.rgb(37,99,235) : Color.rgb(15,23,42), Color.WHITE);
        back.setOnClickListener(v -> finish());
        root.addView(back);

        setContentView(scroll);
    }

    private void showPanelTutorial() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding((int) dp(18), (int) dp(14), (int) dp(18), (int) dp(6));
        box.setBackgroundColor(cCard);
        PanelTutorialView img = new PanelTutorialView(this);
        box.addView(img, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, (int) dp(Fit.mediaHeightDp(this, 210))));
        box.addView(text("Você também pode ligar e desligar a mira sem abrir o app:\n"
                + "1. Deslize o painel de notificações pra baixo (duas vezes).\n"
                + "2. Toque em editar botões/blocos (lápis ou \"+\").\n"
                + "3. Adicione o bloco \u201c67 Glock\u201d ao painel.\n"
                + "Depois: toque no bloco liga/desliga a mira; segurar abre a configuração. "
                + "E o app continua na sua tela de aplicativos, se preferir abrir por lá.",
                14, false, cSub));
        ScrollView sv = new ScrollView(this);
        sv.addView(box);
        new AlertDialog.Builder(this, dark
                        ? android.R.style.Theme_Material_Dialog_Alert
                        : android.R.style.Theme_Material_Light_Dialog_Alert)
                .setTitle("Tutorial painel de controle")
                .setView(sv)
                .setPositiveButton("Entendi", null)
                .show();
    }

    private void shareApp() {
        String version = "0.13";
        try {
            version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception ignored) { }
        String direct = "https://github.com/thianmatos/67-Glock/releases/download/v"
                + version + "/67-Glock.v" + version + ".apk";
        String text = "Conheça o 67 Glock, mira flutuante extremamente otimizada "
                + "pra jogos de tiro, sem anúncios e sem coletar dados.\n\n"
                + "Baixar o app (v" + version + "):\n" + direct + "\n\n"
                + "Sempre a versão mais recente:\n"
                + "https://github.com/thianmatos/67-Glock/releases/latest\n\n"
                + "Página do projeto:\nhttps://github.com/thianmatos/67-Glock\n\n"
                + "By @thianmatos";
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_SUBJECT, "67 Glock — mira flutuante");
        send.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(send, "Compartilhar o app"));
    }

    private void setTema(int tema) {
        if (Prefs.tema(this) == tema) return;
        Prefs.get(this).edit().putInt("tema", tema).apply();
        Toast.makeText(this, tema == 2 ? "Modo escuro ligado"
                : tema == 1 ? "Modo claro ligado" : "Seguindo o tema do sistema",
                Toast.LENGTH_SHORT).show();
        recreate();
    }

    private Button option(String label, boolean selected, Runnable action) {
        Button btn = pill((selected ? "●  " : "○  ") + label,
                selected ? (dark ? Color.rgb(37,99,235) : Color.rgb(15,23,42)) : cValBg,
                selected ? Color.WHITE : cText);
        btn.setGravity(Gravity.CENTER);
        btn.setOnClickListener(v -> action.run());
        return btn;
    }

    private TextView text(String s, int sp, boolean bold, int color) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(sp); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0, (int) dp(4), 0, (int) dp(4));
        Fit.text(t, Math.max(10, sp - 3), sp);
        return t;
    }

    private TextView section(String s) {
        TextView t = text(s, 18, true, cText);
        t.setPadding(0, (int) dp(2), 0, (int) dp(8));
        return t;
    }

    private LinearLayout card() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        int cp = Fit.cardPadDp(this);
        l.setPadding((int) dp(cp), (int) dp(cp), (int) dp(cp), (int) dp(cp));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(cCard);
        bg.setCornerRadius(dp(24));
        l.setBackground(bg);
        l.setElevation(dp(4));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, (int) dp(14), 0, (int) dp(14));
        l.setLayoutParams(lp);
        return l;
    }

    private Button pill(String s, int bgColor, int fg) {
        Button b = new Button(this);
        b.setText(s); b.setTextColor(fg); b.setAllCaps(false); b.setTextSize(16);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor); bg.setCornerRadius(dp(999));
        b.setBackground(bg);
        Fit.button(this, b);
        b.setLayoutParams(Fit.pillLp(this));
        return b;
    }
}
