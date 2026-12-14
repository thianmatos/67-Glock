package com.christian.glock67;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class Updater {
    private static final String API = "https://api.github.com/repos/thianmatos/67-Glock/releases/latest";
    private final Activity act;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private boolean checking;
    private boolean windowShowing;
    // Trava curta so contra repeticao (abrir/voltar varias vezes seguidas).
    private static final long CHECK_GAP_MS = 5L * 60 * 1000;
    // A mesma versao so e anunciada uma vez por dia; versao mais nova sempre anuncia.
    private static final long ANNOUNCE_GAP_MS = 24L * 3600 * 1000;

    public Updater(Activity a) { act = a; }
    private SharedPreferences sp() { return Prefs.get(act); }
    private float dp(float v) { return v * act.getResources().getDisplayMetrics().density; }

    public String installed() {
        try { return act.getPackageManager().getPackageInfo(act.getPackageName(), 0).versionName; }
        catch (Exception e) { return "0"; }
    }

    static int[] parse(String v) {
        v = v.replaceAll("[^0-9.]", "");
        String[] p = v.split("\\.");
        int[] out = new int[Math.max(2, p.length)];
        for (int i = 0; i < p.length; i++) {
            try { out[i] = Integer.parseInt(p[i]); } catch (Exception e) { out[i] = 0; }
        }
        return out;
    }

    static boolean newer(String a, String b) {
        int[] x = parse(a), y = parse(b);
        for (int i = 0; i < Math.max(x.length, y.length); i++) {
            int xi = i < x.length ? x[i] : 0, yi = i < y.length ? y[i] : 0;
            if (xi != yi) return xi > yi;
        }
        return false;
    }

    private File pendingFile() {
        String path = sp().getString("update_pending_path", "");
        return path.length() > 0 ? new File(path) : null;
    }

    public void logoTap() {
        File f = pendingFile();
        String ver = sp().getString("update_pending_version", "");
        if (f != null && f.exists() && newer(ver, installed())) {
            showWindow("Atualização baixada", ver, f.length(),
                    "A versão " + ver + " já foi baixada e está esperando instalação.",
                    true);
            return;
        }
        check(true);
    }

    /** Verificacao automatica: ao abrir e ao voltar pra tela principal. */
    public void silentCheck() {
        if (checking || windowShowing) return;
        long now = System.currentTimeMillis();
        String inst = installed();
        String seen = sp().getString("update_seen_version", "");
        boolean firstOrJustUpdated = !inst.equals(seen);
        long last = sp().getLong("update_last_check", 0);
        if (!firstOrJustUpdated && now - last < CHECK_GAP_MS) return;
        sp().edit().putString("update_seen_version", inst).apply();
        check(false);
    }

    public void silentDaily() { silentCheck(); }

    private void check(boolean manual) {
        if (checking) return;
        checking = true;
        if (manual) Toast.makeText(act, "Verificando atualização…", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            try {
                HttpURLConnection c = (HttpURLConnection) new URL(API).openConnection();
                c.setRequestProperty("Accept", "application/vnd.github+json");
                c.setConnectTimeout(10000); c.setReadTimeout(10000);
                BufferedReader r = new BufferedReader(new InputStreamReader(
                        c.getInputStream(), StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder(); String line;
                while ((line = r.readLine()) != null) sb.append(line);
                r.close();
                JSONObject o = new JSONObject(sb.toString());
                String tag = o.optString("tag_name", "").replace("v", "");
                String notes = o.optString("body", "");
                JSONArray assets = o.optJSONArray("assets");
                String url = ""; long size = 0;
                if (assets != null) for (int i = 0; i < assets.length(); i++) {
                    JSONObject a = assets.getJSONObject(i);
                    String name = a.optString("name", "");
                    if (name.endsWith(".apk")) {
                        url = a.optString("browser_download_url", "");
                        size = a.optLong("size", 0);
                        break;
                    }
                }
                sp().edit().putLong("update_last_check", System.currentTimeMillis()).apply();
                final String ftag = tag, furl = url, fnotes = notes;
                final long fsize = size;
                ui.post(() -> {
                    checking = false;
                    if (act.isFinishing() || act.isDestroyed()) return;
                    if (newer(ftag, installed()) && furl.length() > 0) {
                        if (!manual) {
                            String announced = sp().getString("update_announced_version", "");
                            long announcedAt = sp().getLong("update_announced_at", 0);
                            if (ftag.equals(announced)
                                    && System.currentTimeMillis() - announcedAt < ANNOUNCE_GAP_MS) {
                                return; // mesma versao ja anunciada hoje
                            }
                            sp().edit().putString("update_announced_version", ftag)
                                    .putLong("update_announced_at", System.currentTimeMillis()).apply();
                        }
                        sp().edit().putString("update_url", furl)
                                .putString("update_version", ftag).apply();
                        showWindow("Nova atualização disponível", ftag, fsize, bullets(fnotes), false);
                    } else if (manual) {
                        Toast.makeText(act, "Você já está na versão mais recente",
                                Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (Exception e) {
                checking = false;
                if (manual) ui.post(() -> Toast.makeText(act,
                        "Não consegui verificar agora (sem conexão?)", Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private String bullets(String notes) {
        StringBuilder sb = new StringBuilder();
        for (String line : notes.split("\n")) {
            String t = line.trim();
            if (t.startsWith("- ") || t.startsWith("* "))
                sb.append("• ").append(t.substring(2)).append("\n");
        }
        return sb.length() > 0 ? sb.toString().trim() : "Melhorias e correções.";
    }

    private TextView tv(String s, int size, boolean bold, int color) {
        TextView t = new TextView(act);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        Fit.text(t, Math.max(10, size - 4), size);
        return t;
    }

    private Button pillBtn(String s, int bg, int fg) {
        Button b = new Button(act);
        b.setText(s); b.setAllCaps(false); b.setTextSize(15); b.setTextColor(fg);
        GradientDrawable g = new GradientDrawable();
        g.setColor(bg); g.setCornerRadius(dp(999));
        b.setBackground(g);
        Fit.button(act, b);
        return b;
    }

    private void showWindow(String title, String version, long size, String notes, boolean pending) {
        if (windowShowing || act.isFinishing() || act.isDestroyed()) return;
        windowShowing = true;
        LinearLayout root = new LinearLayout(act);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        int rPad = Fit.veryNarrow(act) ? 16 : 24;
        root.setPadding((int) dp(rPad), (int) dp(20), (int) dp(rPad), (int) dp(16));
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(Color.WHITE); cardBg.setCornerRadius(dp(28));
        root.setBackground(cardBg);

        ImageView logo = new ImageView(act);
        logo.setImageResource(R.drawable.ic_launcher);
        int logoS = Fit.veryNarrow(act) ? 56 : 72;
        root.addView(logo, new LinearLayout.LayoutParams((int) dp(logoS), (int) dp(logoS)));

        TextView t = tv(title, 21, true, Color.rgb(15, 23, 42));
        t.setGravity(Gravity.CENTER); t.setPadding(0, (int) dp(12), 0, (int) dp(8));
        root.addView(t);

        String sizeTxt = size > 1024 * 1024
                ? String.format("%.1f MB", size / 1048576.0)
                : Math.max(1, size / 1024) + " KB";
        TextView pill = tv("v" + version + "  •  " + sizeTxt, 13, true, Color.rgb(146, 64, 14));
        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setColor(Color.rgb(254, 243, 199)); pillBg.setCornerRadius(dp(999));
        pill.setBackground(pillBg);
        pill.setPadding((int) dp(14), (int) dp(5), (int) dp(14), (int) dp(5));
        root.addView(pill);

        LinearLayout box = new LinearLayout(act);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding((int) dp(16), (int) dp(14), (int) dp(16), (int) dp(14));
        GradientDrawable boxBg = new GradientDrawable();
        boxBg.setColor(Color.rgb(239, 246, 255)); boxBg.setCornerRadius(dp(18));
        box.setBackground(boxBg);
        box.addView(tv("O que há de novo:", 15, true, Color.rgb(15, 23, 42)));
        TextView notesTv = tv(notes, 14, false, Color.rgb(51, 65, 85));
        notesTv.setPadding(0, (int) dp(6), 0, 0);
        box.addView(notesTv);
        LinearLayout.LayoutParams boxLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        boxLp.setMargins(0, (int) dp(16), 0, (int) dp(16));
        root.addView(box, boxLp);

        ScrollView scroll = new ScrollView(act);
        scroll.addView(root);
        AlertDialog dialog = new AlertDialog.Builder(act).setView(scroll).create();
        dialog.setOnDismissListener(d -> windowShowing = false);
        if (dialog.getWindow() != null)
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        LinearLayout row = new LinearLayout(act);
        boolean stackBtns = Fit.widthDp(act) < 380f || Fit.bigFont(act);
        row.setOrientation(stackBtns ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        Button later = pillBtn(pending ? "Depois" : "Atualizar depois",
                Color.rgb(226, 232, 240), Color.rgb(15, 23, 42));
        later.setOnClickListener(v -> dialog.dismiss());
        Button now = pillBtn(pending ? "Instalar agora" : "Atualizar agora",
                Color.rgb(15, 23, 42), Color.WHITE);
        now.setOnClickListener(v -> {
            dialog.dismiss();
            if (pending) install(pendingFile());
            else download(version);
        });
        LinearLayout.LayoutParams lp = stackBtns
                ? new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT)
                : new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins((int) dp(4), (int) dp(4), (int) dp(4), (int) dp(4));
        row.addView(later, lp); row.addView(now, lp);
        root.addView(row);

        if (pending) {
            Button again = pillBtn("Baixar novamente", Color.TRANSPARENT, Color.rgb(37, 99, 235));
            again.setOnClickListener(v -> { dialog.dismiss(); check(true); });
            root.addView(again);
        }
        dialog.show();
    }

    private void download(String version) {
        String url = sp().getString("update_url", "");
        if (url.length() == 0) { check(true); return; }
        LinearLayout root = new LinearLayout(act);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding((int) dp(24), (int) dp(24), (int) dp(24), (int) dp(24));
        TextView label = tv("Baixando atualização… 0%", 16, true, Color.rgb(15, 23, 42));
        ProgressBar bar = new ProgressBar(act, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100);
        root.addView(label); root.addView(bar);
        AlertDialog dialog = new AlertDialog.Builder(act).setView(root)
                .setCancelable(false).create();
        dialog.show();

        new Thread(() -> {
            try {
                File dir = new File(act.getCacheDir(), "updates");
                dir.mkdirs();
                File out = new File(dir, "67-Glock.v" + version + ".apk");
                HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
                c.setInstanceFollowRedirects(true);
                c.setConnectTimeout(15000); c.setReadTimeout(30000);
                long total = c.getContentLengthLong();
                InputStream in = c.getInputStream();
                FileOutputStream fos = new FileOutputStream(out);
                byte[] buf = new byte[16384]; int n; long done = 0;
                while ((n = in.read(buf)) > 0) {
                    fos.write(buf, 0, n); done += n;
                    if (total > 0) {
                        int pct = (int) (done * 100 / total);
                        ui.post(() -> {
                            bar.setProgress(pct);
                            label.setText("Baixando atualização… " + pct + "%");
                        });
                    }
                }
                in.close(); fos.close();
                sp().edit().putString("update_pending_path", out.getAbsolutePath())
                        .putString("update_pending_version", version).apply();
                ui.post(() -> { dialog.dismiss(); install(out); });
            } catch (Exception e) {
                ui.post(() -> {
                    dialog.dismiss();
                    Toast.makeText(act, "Falha no download — abrindo no navegador",
                            Toast.LENGTH_LONG).show();
                    try { act.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); }
                    catch (Exception ignored) {}
                });
            }
        }).start();
    }

    private void install(File apk) {
        if (apk == null || !apk.exists()) { check(true); return; }
        if (Build.VERSION.SDK_INT >= 26 && !act.getPackageManager().canRequestPackageInstalls()) {
            Toast.makeText(act, "Permita instalar apps do 67 Glock e toque no logo de novo",
                    Toast.LENGTH_LONG).show();
            try {
                act.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:" + act.getPackageName())));
            } catch (Exception ignored) {}
            return;
        }
        Uri uri = Uri.parse("content://" + act.getPackageName() + ".updateprovider/" + apk.getName());
        Intent i = new Intent(Intent.ACTION_VIEW);
        i.setDataAndType(uri, "application/vnd.android.package-archive");
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
        try { act.startActivity(i); }
        catch (Exception e) {
            Toast.makeText(act, "Não consegui abrir o instalador", Toast.LENGTH_LONG).show();
        }
    }
}
