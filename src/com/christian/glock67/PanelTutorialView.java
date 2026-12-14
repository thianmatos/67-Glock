package com.christian.glock67;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;

/** Ilustração desenhada no app: painel de notificações com o bloco 67 Glock destacado. */
public class PanelTutorialView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Bitmap tileIcon;

    public PanelTutorialView(Context c) {
        super(c);
        tileIcon = BitmapFactory.decodeResource(getResources(), R.drawable.ic_tile_on);
        setContentDescription("Ilustração do painel de notificações com o bloco 67 Glock destacado");
    }

    private float dp(float v) { return v * getResources().getDisplayMetrics().density; }

    @Override protected void onDraw(Canvas cv) {
        super.onDraw(cv);
        float w = getWidth(), h = getHeight();
        // fundo do painel
        p.setStyle(Paint.Style.FILL);
        p.setColor(Color.rgb(23, 32, 45));
        cv.drawRoundRect(new RectF(0, 0, w, h), dp(24), dp(24), p);
        // alça superior
        p.setColor(Color.argb(120, 255, 255, 255));
        float hw = dp(44);
        cv.drawRoundRect(new RectF(w/2 - hw/2, dp(10), w/2 + hw/2, dp(15)), dp(3), dp(3), p);
        // título
        p.setColor(Color.WHITE);
        p.setTypeface(Typeface.DEFAULT_BOLD);
        float titleTs = dp(13);
        p.setTextSize(titleTs);
        while (p.measureText("Painel de notificações") > w - dp(76) && titleTs > dp(9)) {
            titleTs -= dp(0.5f); p.setTextSize(titleTs);
        }
        p.setTextAlign(Paint.Align.LEFT);
        cv.drawText("Painel de notificações", dp(16), dp(38), p);
        // lápis de editar (círculo + símbolo)
        float ex = w - dp(30), ey = dp(30);
        p.setColor(Color.argb(50, 255, 255, 255));
        cv.drawCircle(ex, ey, dp(15), p);
        p.setColor(Color.WHITE);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(dp(14));
        cv.drawText("✎", ex, ey + dp(5), p);

        String[] labels = {"Wi-Fi", "Bluetooth", "Lanterna", "67 Glock",
                           "Modo avião", "Dados móveis", "Localização", "Não perturbar"};
        int cols = 4;
        float cellW = w / cols;
        float top = dp(56);
        float rowH = (h - top - dp(8)) / 2f;
        float r = Math.min(cellW, rowH) * 0.30f;
        for (int i = 0; i < labels.length; i++) {
            int col = i % cols, row = i / cols;
            float cx = cellW * col + cellW / 2f;
            float cy = top + rowH * row + rowH * 0.38f;
            boolean glock = i == 3;
            if (glock) {
                // destaque: anel verde + seta
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(dp(3));
                p.setColor(Color.rgb(34, 197, 94));
                cv.drawCircle(cx, cy, r + dp(7), p);
                p.setStyle(Paint.Style.FILL);
                p.setColor(Color.WHITE);
                cv.drawCircle(cx, cy, r, p);
                if (tileIcon != null) {
                    // O glyph do tile e branco (pro painel tingir); sobre o circulo
                    // branco da ilustracao ele precisa ser escuro, senao some.
                    Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
                    iconPaint.setColorFilter(new PorterDuffColorFilter(
                            Color.rgb(34, 36, 40), PorterDuff.Mode.SRC_IN));
                    float s = r * 1.5f;
                    cv.drawBitmap(tileIcon, null,
                            new RectF(cx - s/2, cy - s/2, cx + s/2, cy + s/2), iconPaint);
                }
            } else {
                p.setStyle(Paint.Style.FILL);
                p.setColor(Color.argb(45, 255, 255, 255));
                cv.drawCircle(cx, cy, r, p);
                p.setColor(Color.argb(160, 255, 255, 255));
                cv.drawCircle(cx, cy, r * 0.32f, p);
            }
            p.setStyle(Paint.Style.FILL);
            p.setColor(glock ? Color.WHITE : Color.argb(190, 255, 255, 255));
            p.setTypeface(glock ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            p.setTextSize(dp(10.5f));
            p.setTextAlign(Paint.Align.CENTER);
            String lab = labels[i];
            float ts = dp(10.5f);
            p.setTextSize(ts);
            while (p.measureText(lab) > cellW - dp(6) && ts > dp(7.5f)) {
                ts -= dp(0.5f);
                p.setTextSize(ts);
            }
            cv.drawText(lab, cx, Math.min(h - dp(4), cy + r + dp(16)), p);
        }
    }
}
