package com.christian.glock67;

import android.content.Context;
import android.os.Build;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Regra do Christian: o app identifica quando um elemento nao cabe na tela
 * e se ajusta pra caber (encolher, quebrar linha ou empilhar), em qualquer
 * largura, escala de fonte, retrato/paisagem ou tablet.
 */
public final class Fit {
    private Fit() {}

    public static float widthDp(Context c) {
        DisplayMetrics m = c.getResources().getDisplayMetrics();
        return m.widthPixels / m.density;
    }

    public static float heightDp(Context c) {
        DisplayMetrics m = c.getResources().getDisplayMetrics();
        return m.heightPixels / m.density;
    }

    public static float fontScale(Context c) {
        return c.getResources().getConfiguration().fontScale;
    }

    public static boolean narrow(Context c) { return widthDp(c) < 360f; }
    public static boolean veryNarrow(Context c) { return widthDp(c) < 320f; }
    public static boolean wide(Context c) { return widthDp(c) >= 600f; }
    public static boolean landscape(Context c) { return widthDp(c) > heightDp(c); }
    public static boolean bigFont(Context c) { return fontScale(c) > 1.15f; }

    /** Respiro lateral da raiz: estreito encolhe; tablet centra o conteudo (~760dp). */
    public static int sidePadDp(Context c) {
        float w = widthDp(c);
        if (w < 340f) return 12;
        if (w > 820f) return Math.round((w - 760f) / 2f);
        return 18;
    }

    public static int cardPadDp(Context c) { return veryNarrow(c) ? 10 : 14; }
    public static int headerPadDp(Context c) { return veryNarrow(c) ? 14 : 22; }

    /** Largura util dentro de um card da raiz. */
    public static float contentDp(Context c) {
        return Math.min(widthDp(c), 760f) - sidePadDp(c) * 2f - cardPadDp(c) * 2f;
    }

    /** Texto que encolhe sozinho se nao couber, e sempre pode quebrar linha. */
    public static void text(TextView t, int minSp, int maxSp) {
        t.setSingleLine(false);
        t.setMaxLines(6);
        if (Build.VERSION.SDK_INT >= 26) {
            t.setAutoSizeTextTypeUniformWithConfiguration(
                    minSp, maxSp, 1, TypedValue.COMPLEX_UNIT_SP);
        }
        if (Build.VERSION.SDK_INT >= 23) {
            t.setBreakStrategy(android.text.Layout.BREAK_STRATEGY_BALANCED);
            t.setHyphenationFrequency(android.text.Layout.HYPHENATION_FREQUENCY_NORMAL);
        }
    }

    /** Botao: altura minima (nunca fixa), texto quebra/encolhe, respiro interno. */
    public static void button(Context c, Button b) {
        float d = c.getResources().getDisplayMetrics().density;
        b.setSingleLine(false);
        b.setMaxLines(3);
        b.setMinHeight((int) (52 * d));
        b.setPadding((int) (14 * d), (int) (10 * d), (int) (14 * d), (int) (10 * d));
        text(b, 12, 16);
    }

    public static LinearLayout.LayoutParams pillLp(Context c) {
        float d = c.getResources().getDisplayMetrics().density;
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, (int) (6 * d), 0, (int) (6 * d));
        return lp;
    }

    /** Colunas da grade conforme a largura real. */
    public static int gridCols(Context c) {
        float w = contentDp(c);
        if (w >= 900f) return 8;
        if (w >= 560f) return 6;
        if (w < 260f) return 3;
        return 4;
    }

    /** Altura de imagem/previa proporcional, sem estourar paisagem. */
    public static int mediaHeightDp(Context c, int wanted) {
        float maxByHeight = heightDp(c) * (landscape(c) ? 0.42f : 0.30f);
        float maxByWidth = contentDp(c) * 0.62f;
        return Math.round(Math.max(110f, Math.min(wanted, Math.min(maxByHeight, maxByWidth))));
    }

    /** true se o texto (no tamanho dado) cabe na largura disponivel em dp. */
    public static boolean fits(TextView t, String s, float availDp) {
        float d = t.getResources().getDisplayMetrics().density;
        return t.getPaint().measureText(s) / d <= availDp;
    }

    /** Linha de dois itens: lado a lado se couber, empilhado se nao. */
    public static boolean shouldStack(Context c, float minEachDp) {
        return contentDp(c) < minEachDp * 2f + 16f || bigFont(c) && narrow(c);
    }
}
