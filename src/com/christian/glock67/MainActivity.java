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
        FrameLayout frame = new FrameLayout(this);
        frame.setBackgroundColor(Color.rgb(244,247,250));
        ScrollView scroll = new ScrollView(this);
        scrollView = scroll;
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding((int) dp(18), (int) dp(18), (int) dp(18), (int) dp(110));
        scroll.addView(root);
        frame.addView(scroll, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        // Cabeçalho em gradiente menta/azul, como a referência
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setPadding((int) dp(22), (int) dp(22), (int) dp(22), (int) dp(24));
        GradientDrawable hg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Color.rgb(209,250,229), Color.rgb(219,234,254), Color.rgb(191,219,254)});
        hg.setCornerRadius(dp(28));
        header.setBackground(hg);
        header.setElevation(dp(3));
        boolean night = (getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        ImageView logo = new ImageView(this);
        logo.setImageResource(night ? R.drawable.logo_white : R.drawable.logo_black);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        GradientDrawable logoBg = new GradientDrawable();
        logoBg.setColor(night ? Color.rgb(15,23,42) : Color.WHITE); logoBg.setCornerRadius(dp(16));
        logo.setBackground(logoBg); logo.setClipToOutline(true);
        logo.setContentDescription("67 Glock — toque pra verificar atualização");
        logo.setOnClickListener(v -> updater.logoTap());
        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams((int)dp(84),(int)dp(67));
        logoLp.setMargins(0,0,0,(int)dp(12));
        header.addView(logo, logoLp);
        TextView chip = text("  Configuração  ", 12, true, Color.rgb(30,64,175));
        GradientDrawable chipBg = new GradientDrawable();
        chipBg.setColor(Color.argb(200,255,255,255)); chipBg.setCornerRadius(dp(999));
        chip.setBackground(chipBg);
        chip.setPadding((int)dp(10),(int)dp(4),(int)dp(10),(int)dp(4));
        LinearLayout.LayoutParams chipLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        header.addView(chip, chipLp);
        TextView title = text("67 Glock", 36, true, Color.rgb(15,23,42));
        title.setPadding(0,(int)dp(10),0,0);
        header.addView(title);
        header.addView(text("Sua mira flutuante · By @thianmatos", 14, false, Color.rgb(71,85,105)));
        statusTv = text("", 13, true, Color.rgb(30,64,175));
        GradientDrawable stBg = new GradientDrawable();
        stBg.setColor(Color.argb(210,255,255,255)); stBg.setCornerRadius(dp(999));
        statusTv.setBackground(stBg);
        statusTv.setPadding((int)dp(12),(int)dp(5),(int)dp(12),(int)dp(5));
        LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        stLp.setMargins(0,(int)dp(12),0,0);
        header.addView(statusTv, stLp);
        root.addView(header);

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
                LinearLayout.LayoutParams.MATCH_PARENT, (int) dp(190));
        card.addView(preview, pp);
        styleNameTv = text("", 15, true, Color.rgb(17,24,39));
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

        powerBtn = pill("Ligar mira", Color.rgb(15,23,42), Color.WHITE);
        powerBtn.setOnClickListener(v -> togglePower());
        root.addView(powerBtn);

        LinearLayout howCard = card();
        howCard.addView(section("Como funciona"));
        howCard.addView(text("Adicione o bloco \u201c67 Glock\u201d no painel de controle da Samsung "
                + "(deslize o painel pra baixo \u2192 lápis/editar botões \u2192 arraste o 67 Glock). "
                + "Toque no bloco liga/desliga a mira; segurar o bloco abre esta configuração.",
                13, false, Color.rgb(100,116,139)));
        root.addView(howCard);

        // Estilos
        LinearLayout stylesCard = card();
        stylesAnchor = stylesCard;
        stylesCard.addView(section("Estilo da mira"));
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(4);
        for (int i = 0; i < CrosshairView.STYLES; i++) {
            final int idx = i;
            CrosshairView mini = new CrosshairView(this);
            GradientDrawable miniBg = new GradientDrawable();
            miniBg.setColor(Color.rgb(30,41,59)); miniBg.setCornerRadius(dp(16));
            mini.setBackground(miniBg); mini.setClipToOutline(true);
            mini.configure(idx, Prefs.color(this), dp(30), dp(2), 0, 255, "");
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = (int) dp(76); lp.height = (int) dp(64);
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

        Button pngBtn = pill("Usar meu PNG como mira", Color.rgb(219,234,254), Color.rgb(17,24,39));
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
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams((int) dp(34), (int) dp(34));
            lp.setMargins((int) dp(4), (int) dp(4), (int) dp(4), (int) dp(4));
            sw.setLayoutParams(lp);
            sw.setOnClickListener(v -> { sp().edit().putInt("color", col).apply(); refreshPreview(); });
            colorRow.addView(sw);
        }
        HorizontalScrollView colorScroll = new HorizontalScrollView(this);
        colorScroll.setHorizontalScrollBarEnabled(false);
        colorScroll.addView(colorRow);
        colorCard.addView(colorScroll);
        colorCard.addView(text("Arraste pra escolher qualquer cor:", 13, false, Color.rgb(100,116,139)));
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
            row.setOrientation(LinearLayout.HORIZONTAL);
            Button load = pill("Perfil " + slot, Color.rgb(219,234,254), Color.rgb(17,24,39));
            load.setOnClickListener(v -> loadProfile(slot));
            Button save = pill("Salvar no " + slot, Color.rgb(226,232,240), Color.rgb(17,24,39));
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
                + "injusta — uso por sua conta.", 12, false, Color.rgb(148,163,184)));

        frame.addView(bottomNav());
        setContentView(frame);
        refreshPreview();
        refreshHeader();
        updater.silentDaily();
        if (getIntent() != null && getIntent().getBooleanExtra("pedir_permissao", false)
                && !Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Permita exibir sobre outros apps pra mira funcionar",
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override protected void onResume() {
        super.onResume();
        refreshHeader();
        refreshPreview();
    }

    private void togglePower() {
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Primeiro permita exibir sobre outros apps", Toast.LENGTH_LONG).show();
            permBtn.performClick();
            return;
        }
        OverlayService.toggle(this);
        refreshHeader();
    }

    private View bottomNav() {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.HORIZONTAL);
        wrap.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setGravity(Gravity.CENTER);
        nav.setPadding((int)dp(10),(int)dp(8),(int)dp(10),(int)dp(8));
        GradientDrawable navBg = new GradientDrawable();
        navBg.setColor(Color.WHITE); navBg.setCornerRadius(dp(999));
        nav.setBackground(navBg); nav.setElevation(dp(8));
        nav.addView(navBtn("\u2302", v -> scrollView.smoothScrollTo(0, 0)));
        nav.addView(navBtn("\u25ce", v -> scrollTo(stylesAnchor)));
        nav.addView(navBtn("\u2261", v -> scrollTo(ajustesAnchor)));
        wrap.addView(nav);
        Button action = new Button(this);
        action.setText("\u23fb"); action.setTextSize(22); action.setTextColor(Color.WHITE);
        action.setAllCaps(false);
        GradientDrawable ab = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Color.rgb(56,189,248), Color.rgb(37,99,235)});
        ab.setShape(GradientDrawable.OVAL);
        action.setBackground(ab); action.setElevation(dp(8));
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams((int)dp(58),(int)dp(58));
        alp.setMargins((int)dp(12),0,0,0);
        action.setLayoutParams(alp);
        action.setOnClickListener(v -> togglePower());
        wrap.addView(action);
        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        flp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        flp.setMargins(0,0,0,(int)dp(18));
        wrap.setLayoutParams(flp);
        return wrap;
    }

    private Button navBtn(String glyph, View.OnClickListener click) {
        Button b = new Button(this);
        b.setText(glyph); b.setTextSize(20); b.setAllCaps(false);
        b.setTextColor(Color.rgb(51,65,85));
        b.setBackgroundColor(Color.TRANSPARENT);
        b.setLayoutParams(new LinearLayout.LayoutParams((int)dp(56),(int)dp(44)));
        b.setOnClickListener(click);
        return b;
    }

    private void scrollTo(View anchor) {
        if (anchor != null) scrollView.post(() ->
                scrollView.smoothScrollTo(0, Math.max(0, anchor.getTop() - (int) dp(12))));
    }

    private void refreshHeader() {
        boolean perm = Settings.canDrawOverlays(this);
        permBtn.setVisibility(perm ? View.GONE : View.VISIBLE);
        boolean on = OverlayService.running;
        powerBtn.setText(on ? "Desligar mira" : "Ligar mira");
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
        TextView tv = text(label, 14, false, Color.rgb(51,65,85));
        labelRow.addView(tv, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        TextView val = text(String.valueOf(value), 12, true, Color.rgb(30,64,175));
        GradientDrawable valBg = new GradientDrawable();
        valBg.setColor(Color.rgb(219,234,254)); valBg.setCornerRadius(dp(999));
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
        return t;
    }

    private TextView section(String s) {
        TextView t = text(s, 18, true, Color.rgb(17,24,39));
        t.setPadding(0, (int) dp(2), 0, (int) dp(8));
        return t;
    }

    private LinearLayout card() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding((int) dp(14), (int) dp(14), (int) dp(14), (int) dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.WHITE);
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
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, (int) dp(52));
        lp.setMargins(0, (int) dp(6), 0, (int) dp(6));
        b.setLayoutParams(lp);
        return b;
    }
}
