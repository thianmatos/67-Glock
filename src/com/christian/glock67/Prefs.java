package com.christian.glock67;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.SharedPreferences;
import android.graphics.Color;

public final class Prefs {
    public static SharedPreferences get(Context c) {
        return c.getSharedPreferences("glock67", Context.MODE_PRIVATE);
    }
    /**
     * Tutorial automatico e so pra quem esta obtendo o app pela primeira vez
     * (instalacao nova). Quem apenas atualizou de uma versao anterior nao ve:
     * detectamos pela existencia de preferencias anteriores ou pelo pacote ter
     * sido atualizado depois da primeira instalacao (lastUpdateTime maior que
     * firstInstallTime). Nesse caso marcamos como visto pra nunca aparecer.
     * Quem quiser rever usa Configuracoes > Tutorial painel de controle.
     */
    public static boolean shouldShowTutorial(Context c) {
        SharedPreferences sp = get(c);
        if (sp.getBoolean("tutorial_visto", false)) return false;
        boolean hasPriorPrefs = !sp.getAll().isEmpty();
        Boolean wasUpdated = null;
        try {
            PackageInfo pi = c.getPackageManager().getPackageInfo(c.getPackageName(), 0);
            // Numa instalacao nova os dois tempos sao iguais; numa atualizacao,
            // lastUpdateTime avanca. Margem pequena pra relogio/registro do sistema.
            wasUpdated = pi.lastUpdateTime > pi.firstInstallTime + 1000L;
        } catch (Exception ignored) { }
        // Com info do pacote: instalacao nova mostra ate tocar Entendi, mesmo se
        // ja mexeu em algum ajuste. Sem info do pacote, preferencias anteriores
        // sao o sinal de que ja usava o app.
        if (wasUpdated != null ? wasUpdated : hasPriorPrefs) {
            sp.edit().putBoolean("tutorial_visto", true).apply();
            return false;
        }
        return true;
    }
    public static boolean enabled(Context c) { return get(c).getBoolean("enabled", false); }
    public static void setEnabled(Context c, boolean v) {
        get(c).edit().putBoolean("enabled", v).commit();
    }
    public static int style(Context c) { return get(c).getInt("style", 3); }
    public static int color(Context c) { return get(c).getInt("color", Color.rgb(34, 197, 94)); }
    public static int sizeDp(Context c) { return get(c).getInt("size", 56); }
    public static int thickDp(Context c) { return get(c).getInt("thick", 3); }
    public static int rotation(Context c) { return get(c).getInt("rotation", 0); }
    public static int opacity(Context c) { return get(c).getInt("opacity", 255); }
    public static int dx(Context c) { return get(c).getInt("dx", 0); }
    public static int dy(Context c) { return get(c).getInt("dy", 0); }
    public static String png(Context c) { return get(c).getString("png", ""); }
    // tema: 0 = seguir sistema, 1 = claro, 2 = escuro (padrao claro na 1a abertura)
    public static int tema(Context c) { return get(c).getInt("tema", 1); }
    public static boolean isDark(Context c) {
        int t = tema(c);
        if (t == 2) return true;
        if (t == 1) return false;
        return (c.getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;
    }
}
