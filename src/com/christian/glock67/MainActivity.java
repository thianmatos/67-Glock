package com.christian.glock67;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.HorizontalScrollView;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class MainActivity extends Activity {
    private static final int REQ_PNG = 42;
    private CrosshairView preview;
    private TextView statusTv, styleNameTv;
    private Button powerBtn, permBtn;
    private ScrollView scrollView;
    private Updater updater;
    private View stylesAnchor, ajustesAnchor;
    private boolean dark, builtDark;
    private int cBg, cCard, cText, cSub, cMuted, cChipText, cValBg;
    private final int[] COLORS = {
        Color.rgb(34,197,94), Color.rgb(239,68,68), Color.rgb(59,130,246),
        Color.rgb(234,179,8), Color.rgb(168,85,247), Color.rgb(236,72,153),
        Color.WHITE, Color.BLACK, Color.rgb(249,115,22), Color.rgb(6,182,212)
    };

    private float dp(float v) { return v * getResources().getDisplayMetrics().density; }
    private SharedPreferences sp() { return Prefs.get(this); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 7);
        }
        updater = new Updater(this);
        dark = Prefs.isDark(this); builtDark = dark;
        cBg = dark ? Color.rgb(11,17,32) : Color.rgb(244,247,250);
        cCard = dark ? Color.rgb(23,32,51) : Color.WHITE;
        cText = dark ? Color.rgb(241,245,249) : Color.rgb(17,24,39);
        cSub = dark ? Color.rgb(148,163,184) : Color.rgb(100,116,139);
        cMuted = dark ? Color.rgb(100,116,139) : Color.rgb(148,163,184);
        cChipText = dark ? Color.rgb(147,197,253) : Color.rgb(30,64,175);
        cValBg = dark ? Color.rgb(30,58,95) : Color.rgb(219,234,254);
        FrameLayout frame = new FrameLayout(this);
        frame.setBackgroundColor(cBg);
        ScrollView scroll = new ScrollView(this);
        scrollView = scroll;
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int sidePad = Fit.sidePadDp(this);
        root.setPadding((int) dp(sidePad), (int) dp(Fit.landscape(this) ? 18 : 44), (int) dp(sidePad), (int) dp(40));
        scroll.addView(root);
        frame.addView(scroll, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        // Cabeçalho em gradiente menta/azul, como a referência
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
        // Linha do topo: pistola a esquerda, "67 Glock" a direita dela.
        LinearLayout topRow = new LinearLayout(this);
        boolean stackHeader = Fit.veryNarrow(this) || (Fit.narrow(this) && Fit.bigFont(this));
        topRow.setOrientation(stackHeader ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout logoCol = new LinearLayout(this);
        logoCol.setOrientation(LinearLayout.VERTICAL);
        logoCol.setGravity(Gravity.CENTER_HORIZONTAL);
        ImageView logo = new ImageView(this);
        logo.setImageResource(dark ? R.drawable.logo_white : R.drawable.logo_black);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        logo.setAdjustViewBounds(true);
        logo.setPadding((int)dp(6),(int)dp(6),(int)dp(6),(int)dp(6));
        logo.setContentDescription("67 Glock — toque pra verificar atualização");
        logo.setOnClickListener(v -> updater.logoTap());
        float logoW = stackHeader ? Math.min(150f, Fit.contentDp(this) * 0.55f)
                : Math.min(124f, Math.max(84f, Fit.widthDp(this) * 0.32f));
        logoCol.addView(logo, new LinearLayout.LayoutParams((int)dp(logoW),(int)dp(logoW * 0.84f)));
        TextView updateTv = text("Clicar para atualizar", 12, true, cChipText);
        updateTv.setGravity(Gravity.CENTER);
        updateTv.setPadding((int)dp(8),(int)dp(6),(int)dp(8),(int)dp(6));
        updateTv.setContentDescription("Clicar para atualizar");
        updateTv.setOnClickListener(v -> updater.logoTap());
        logoCol.addView(updateTv);
        topRow.addView(logoCol);
        LinearLayout titleCol = new LinearLayout(this);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams titleColLp = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        titleColLp.setMargins(stackHeader ? 0 : (int)dp(14), stackHeader ? (int)dp(8) : 0, 0, 0);
        if (stackHeader) titleColLp.width = LinearLayout.LayoutParams.MATCH_PARENT;
        TextView title = text("67 Glock", 36, true, dark ? Color.WHITE : Color.rgb(15,23,42));
        Fit.text(title, 24, 36);
        titleCol.addView(title);
        // Subtitulo responsivo: mede o texto inteiro contra a largura disponivel
        // ao lado da pistola (tela - respiros da raiz/header - logo - margem).
        // Se couber numa linha (tablet/tela larga/DPI alta), fica ao lado;
        // se nao couber, "By @thianmatos" vai pra baixo de "Sua mira flutuante".
        TextView subtitle = text("Sua mira flutuante · By @thianmatos", 14, false,
                dark ? Color.rgb(203,213,225) : Color.rgb(71,85,105));
        float screenDp = getResources().getDisplayMetrics().widthPixels
                / getResources().getDisplayMetrics().density;
        float availSubtitleDp = stackHeader ? Fit.contentDp(this)
                : screenDp - Fit.sidePadDp(this) * 2f - hPad * 2f - logoW - 14f;
        float subtitleWidthDp = subtitle.getPaint()
                .measureText("Sua mira flutuante · By @thianmatos") / getResources().getDisplayMetrics().density;
        if (subtitleWidthDp > availSubtitleDp) {
            subtitle.setText("Sua mira flutuante\nBy @thianmatos");
        }
        subtitle.setSingleLine(false);
        titleCol.addView(subtitle);
        statusTv = text("", 13, true, cChipText);
        GradientDrawable stBg = new GradientDrawable();
        stBg.setColor(dark ? Color.argb(60,255,255,255) : Color.argb(210,255,255,255)); stBg.setCornerRadius(dp(999));
        statusTv.setBackground(stBg);
        statusTv.setPadding((int)dp(12),(int)dp(5),(int)dp(12),(int)dp(5));
        Fit.text(statusTv, 11, 13);
        LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        stLp.setMargins(0,(int)dp(12),0,0);
        titleCol.addView(statusTv, stLp);
        topRow.addView(titleCol, titleColLp);
        header.addView(topRow);
        root.addView(header);

        // Tutorial automatico so na primeira obtencao do app (instalacao nova);
        // quem atualizou nao ve. Rever: Configuracoes > Tutorial painel de controle.
        if (Prefs.shouldShowTutorial(this)) {
            final LinearLayout tutCard = card();
            tutCard.addView(section("Dica: bloco no painel de notificações"));
            PanelTutorialView tutImg = new PanelTutorialView(this);
            tutCard.addView(tutImg, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, (int) dp(Fit.mediaHeightDp(this, 210))));
            tutCard.addView(text("Você também pode ligar e desligar a mira sem abrir o app:\n"
                    + "1. Deslize o painel de notificações pra baixo (duas vezes).\n"
                    + "2. Toque em editar botões/blocos (lápis ou \"+\").\n"
                    + "3. Adicione o bloco \u201c67 Glock\u201d ao painel.\n"
                    + "Depois: toque no bloco liga/desliga a mira; segurar abre esta configuração. "
                    + "E o app continua na sua tela de aplicativos, se preferir abrir por lá.",
                    13, false, cSub));
            Button okBtn = pill("Entendi", Color.rgb(34,197,94), Color.WHITE);
            okBtn.setOnClickListener(v -> {
                sp().edit().putBoolean("tutorial_visto", true).apply();
                tutCard.setVisibility(View.GONE);
            });
            tutCard.addView(okBtn);
            root.addView(tutCard);
        }

        // Prévia
        LinearLayout card = card();
        card.addView(section("Prévia da mira"));
        preview = new CrosshairView(this);
        GradientDrawable pvBg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Color.rgb(30,41,59), Color.rgb(51,65,85)});
        pvBg.setCornerRadius(dp(20));
        preview.setBackground(pvBg);
        preview.setClipToOutline(true);
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, (int) dp(Fit.mediaHeightDp(this, 190)));
        card.addView(preview, pp);
        styleNameTv = text("", 15, true, cText);
        styleNameTv.setGravity(Gravity.CENTER);
        styleNameTv.setPadding(0, (int) dp(10), 0, 0);
        card.addView(styleNameTv);
        root.addView(card);

        permBtn = pill("Permitir exibir sobre outros apps", Color.rgb(254,240,138), Color.rgb(113,63,18));
        permBtn.setOnClickListener(v -> {
            Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivity(i);
        });
        root.addView(permBtn);

        powerBtn = pill("Ligar mira", dark ? Color.rgb(37,99,235) : Color.rgb(15,23,42), Color.WHITE);
        powerBtn.setOnClickListener(v -> togglePower());
        root.addView(powerBtn);

        Button settingsBtn = pill("Configurações", dark ? Color.rgb(37,99,235) : Color.rgb(15,23,42), Color.WHITE);
        settingsBtn.setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));
        root.addView(settingsBtn);

        // Estilos
        LinearLayout stylesCard = card();
        stylesAnchor = stylesCard;
        stylesCard.addView(section("Estilo da mira"));
        GridLayout grid = new GridLayout(this);
        int cols = Fit.gridCols(this);
        grid.setColumnCount(cols);
        float cellW = Math.max(40f, Fit.contentDp(this) / cols - 8f);
        for (int i = 0; i < CrosshairView.STYLES; i++) {
            final int idx = i;
            CrosshairView mini = new CrosshairView(this);
            GradientDrawable miniBg = new GradientDrawable();
            miniBg.setColor(Color.rgb(30,41,59)); miniBg.setCornerRadius(dp(16));
            mini.setBackground(miniBg); mini.setClipToOutline(true);
            mini.configure(idx, Prefs.color(this), dp(Math.min(34f, cellW * 0.42f)), dp(2), 0, 255, "");
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = (int) dp(cellW); lp.height = (int) dp(cellW * 0.84f);
            lp.setMargins((int) dp(4), (int) dp(4), (int) dp(4), (int) dp(4));
            mini.setLayoutParams(lp);
            mini.setOnClickListener(v -> {
                sp().edit().putInt("style", idx).putString("png", "").apply();
                refreshPreview();
            });
            grid.addView(mini);
        }
        stylesCard.addView(grid);
        root.addView(stylesCard);

        Button pngBtn = pill("Usar meu PNG como mira", cValBg, cText);
        pngBtn.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.setType("image/png");
            i.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(i, REQ_PNG);
        });
        root.addView(pngBtn);

        // Cor
        LinearLayout colorCard = card();
        colorCard.addView(section("Cor"));
        LinearLayout colorRow = new LinearLayout(this);
        colorRow.setOrientation(LinearLayout.HORIZONTAL);
        for (int c : COLORS) {
            final int col = c;
            View sw = new View(this);
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.OVAL);
            bg.setColor(c);
            bg.setStroke((int) dp(1.5f), Color.rgb(148,163,184));
            sw.setBackground(bg);
            int swSize = Fit.veryNarrow(this) ? 30 : 34;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams((int) dp(swSize), (int) dp(swSize));
            lp.setMargins((int) dp(4), (int) dp(4), (int) dp(4), (int) dp(4));
            sw.setLayoutParams(lp);
            sw.setOnClickListener(v -> { sp().edit().putInt("color", col).apply(); refreshPreview(); });
            colorRow.addView(sw);
        }
        HorizontalScrollView colorScroll = new HorizontalScrollView(this);
        colorScroll.setHorizontalScrollBarEnabled(false);
        colorScroll.addView(colorRow);
        colorCard.addView(colorScroll);
        colorCard.addView(text("Arraste pra escolher qualquer cor:", 13, false, cSub));
        final View huePreview = new View(this);
        GradientDrawable hueBg = new GradientDrawable();
        hueBg.setShape(GradientDrawable.OVAL);
        hueBg.setColor(Prefs.color(this));
        hueBg.setStroke((int) dp(1.5f), Color.rgb(148,163,184));
        huePreview.setBackground(hueBg);
        LinearLayout hueRow = new LinearLayout(this);
        hueRow.setOrientation(LinearLayout.HORIZONTAL);
        hueRow.setGravity(Gravity.CENTER_VERTICAL);
        SeekBar hueBar = new SeekBar(this);
        hueBar.setMax(359);
        float[] hsv = new float[3];
        Color.colorToHSV(Prefs.color(this), hsv);
        hueBar.setProgress((int) hsv[0]);
        GradientDrawable rainbow = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{Color.RED, Color.YELLOW, Color.GREEN, Color.CYAN, Color.BLUE, Color.MAGENTA, Color.RED});
        rainbow.setCornerRadius(dp(999));
        hueBar.setProgressDrawable(rainbow);
        hueBar.setThumb(null);
        hueBar.setMinimumHeight((int) dp(28));
        hueBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                if (!fromUser) return;
                int col = Color.HSVToColor(new float[]{p, 1f, 1f});
                hueBg.setColor(col);
                sp().edit().putInt("color", col).apply();
                refreshPreview();
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        hueRow.addView(hueBar, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams hpLp = new LinearLayout.LayoutParams((int) dp(34), (int) dp(34));
        hpLp.setMargins((int) dp(10), (int) dp(4), (int) dp(4), (int) dp(4));
        hueRow.addView(huePreview, hpLp);
        colorCard.addView(hueRow);
        root.addView(colorCard);

        // Sliders
        LinearLayout ajustesCard = card();
        ajustesAnchor = ajustesCard;
        ajustesCard.addView(section("Ajustes"));
        addSlider(ajustesCard, "Escala da mira (tamanho)", 8, 220, Prefs.sizeDp(this), "size");
        addSlider(ajustesCard, "Espessura", 1, 10, Prefs.thickDp(this), "thick");
        addSlider(ajustesCard, "Rotação (°)", 0, 359, Prefs.rotation(this), "rotation");
        addSlider(ajustesCard, "Opacidade", 30, 255, Prefs.opacity(this), "opacity");
        addSlider(ajustesCard, "Posição horizontal (X)", -200, 200, Prefs.dx(this), "dx");
        addSlider(ajustesCard, "Posição vertical (Y)", -200, 200, Prefs.dy(this), "dy");

        root.addView(ajustesCard);

        // Perfis
        LinearLayout perfisCard = card();
        perfisCard.addView(section("Perfis (um por jogo)"));
        for (int i = 1; i <= 3; i++) {
            final int slot = i;
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(Fit.shouldStack(this, 150f)
                    ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
            Button load = pill("Perfil " + slot, cValBg, cText);
            load.setOnClickListener(v -> loadProfile(slot));
            Button save = pill("Salvar no " + slot, dark ? Color.rgb(51,65,85) : Color.rgb(226,232,240), cText);
            save.setOnClickListener(v -> saveProfile(slot));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins((int) dp(4), (int) dp(4), (int) dp(4), (int) dp(4));
            row.addView(load, lp); row.addView(save, lp);
            perfisCard.addView(row);
        }

        root.addView(perfisCard);
        root.addView(text("Sem anúncios, sem coleta: tudo fica no seu aparelho. "
                + "Alguns jogos bloqueiam sobreposição ou tratam mira externa como vantagem "
                + "injusta — uso por sua conta.", 12, false, cMuted));

        setContentView(frame);
        refreshPreview();
        refreshHeader();
        if (getIntent() != null && getIntent().getBooleanExtra("pedir_permissao", false)
                && !Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Permita exibir sobre outros apps pra mira funcionar",
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override protected void onResume() {
        super.onResume();
        if (Prefs.isDark(this) != builtDark) { recreate(); return; }
        OverlayService.ensureState(this);
        refreshHeader();
        refreshPreview();
        // Anuncia versao nova ao abrir e ao voltar pra tela principal.
        if (updater != null) updater.silentCheck();
    }

    private void togglePower() {
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Primeiro permita exibir sobre outros apps", Toast.LENGTH_LONG).show();
            permBtn.performClick();
            return;
        }
        OverlayService.toggle(this);
        refreshHeader();
        powerBtn.postDelayed(this::refreshHeader, 400);
    }

    private void scrollTo(View anchor) {
        if (anchor != null) scrollView.post(() ->
                scrollView.smoothScrollTo(0, Math.max(0, anchor.getTop() - (int) dp(12))));
    }

    private void refreshHeader() {
        boolean perm = Settings.canDrawOverlays(this);
        permBtn.setVisibility(perm ? View.GONE : View.VISIBLE);
        boolean on = OverlayService.isOn(this);
        powerBtn.setText(on ? "Desligar mira" : "Ligar mira");
        GradientDrawable powerBg = new GradientDrawable();
        powerBg.setColor(on ? Color.rgb(220,38,38)
                : (dark ? Color.rgb(37,99,235) : Color.rgb(15,23,42)));
        powerBg.setCornerRadius(dp(999));
        powerBtn.setBackground(powerBg);
        powerBtn.setTextColor(Color.WHITE);
        statusTv.setText(on ? "Mira ligada — ela aparece por cima dos jogos"
                : "Mira desligada");
    }

    private void refreshPreview() {
        preview.configure(Prefs.style(this), Prefs.color(this), dp(Prefs.sizeDp(this)),
                dp(Prefs.thickDp(this)), Prefs.rotation(this), Prefs.opacity(this), Prefs.png(this));
        styleNameTv.setText(Prefs.png(this).length() > 0 ? "PNG próprio"
                : CrosshairView.NAMES[Prefs.style(this) % CrosshairView.STYLES]);
    }

    private void addSlider(LinearLayout root, String label, int min, int max, int value, String key) {
        LinearLayout labelRow = new LinearLayout(this);
        labelRow.setOrientation(LinearLayout.HORIZONTAL);
        labelRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView tv = text(label, 14, false, dark ? Color.rgb(203,213,225) : Color.rgb(51,65,85));
        if (!Fit.fits(tv, label, Fit.contentDp(this) - 64f)) {
            labelRow.setOrientation(LinearLayout.VERTICAL);
            labelRow.setGravity(Gravity.START);
        }
        labelRow.addView(tv, new LinearLayout.LayoutParams(
                labelRow.getOrientation() == LinearLayout.VERTICAL
                        ? LinearLayout.LayoutParams.MATCH_PARENT : 0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView val = text(String.valueOf(value), 12, true, cChipText);
        GradientDrawable valBg = new GradientDrawable();
        valBg.setColor(cValBg); valBg.setCornerRadius(dp(999));
        val.setBackground(valBg);
        val.setPadding((int)dp(10),(int)dp(3),(int)dp(10),(int)dp(3));
        labelRow.addView(val);
        root.addView(labelRow);
        SeekBar sb = new SeekBar(this);
        sb.setMax(max - min);
        sb.setProgress(value - min);
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                int v = p + min;
                val.setText(String.valueOf(v));
                sp().edit().putInt(key, v).apply();
                refreshPreview();
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        root.addView(sb);
    }

    private void saveProfile(int slot) {
        SharedPreferences.Editor e = sp().edit();
        String p = "perfil" + slot + "_";
        e.putInt(p + "style", Prefs.style(this)).putInt(p + "color", Prefs.color(this))
         .putInt(p + "size", Prefs.sizeDp(this)).putInt(p + "thick", Prefs.thickDp(this))
         .putInt(p + "rotation", Prefs.rotation(this)).putInt(p + "opacity", Prefs.opacity(this))
         .putInt(p + "dx", Prefs.dx(this)).putInt(p + "dy", Prefs.dy(this))
         .putString(p + "png", Prefs.png(this)).putBoolean(p + "existe", true).apply();
        Toast.makeText(this, "Perfil " + slot + " salvo", Toast.LENGTH_SHORT).show();
    }

    private void loadProfile(int slot) {
        String p = "perfil" + slot + "_";
        if (!sp().getBoolean(p + "existe", false)) {
            Toast.makeText(this, "Perfil " + slot + " ainda vazio — ajuste e salve", Toast.LENGTH_SHORT).show();
            return;
        }
        sp().edit()
            .putInt("style", sp().getInt(p + "style", 3))
            .putInt("color", sp().getInt(p + "color", Prefs.color(this)))
            .putInt("size", sp().getInt(p + "size", 56))
            .putInt("thick", sp().getInt(p + "thick", 3))
            .putInt("rotation", sp().getInt(p + "rotation", 0))
            .putInt("opacity", sp().getInt(p + "opacity", 255))
            .putInt("dx", sp().getInt(p + "dx", 0))
            .putInt("dy", sp().getInt(p + "dy", 0))
            .putString("png", sp().getString(p + "png", "")).apply();
        recreate();
    }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ_PNG && res == RESULT_OK && data != null && data.getData() != null) {
            try {
                File out = new File(getFilesDir(), "mira.png");
                InputStream in = getContentResolver().openInputStream(data.getData());
                FileOutputStream fos = new FileOutputStream(out);
                byte[] buf = new byte[8192]; int n;
                while ((n = in.read(buf)) > 0) fos.write(buf, 0, n);
                in.close(); fos.close();
                sp().edit().putString("png", out.getAbsolutePath()).apply();
                refreshPreview();
                Toast.makeText(this, "PNG aplicado como mira", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "Não consegui ler esse PNG", Toast.LENGTH_LONG).show();
            }
        }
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
