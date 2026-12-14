package com.christian.glock67;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

import java.io.File;

/** Desenha a mira em código: 32 estilos vetoriais ou PNG próprio. */
public class CrosshairView extends View {
    public static final int STYLES = 32;
    public static final String[] NAMES = {
        "Cruz", "Ponto", "Círculo", "Cruz + ponto", "Círculo + ponto", "Chevron",
        "Cruz vazada", "X", "Losango", "Quadrado", "Cruz grossa", "Cruz fina",
        "Quatro pontos", "Arco aberto", "Círculo duplo", "Cruz + círculo",
        "Triângulo", "Setas", "Cruz longa", "Ponto grande", "Anel grosso",
        "Cruz quebrada", "Mira clássica", "Cruz + losango", "Hexágono",
        "Cruz nos cantos", "Linha vertical", "Linha horizontal", "Estrela",
        "Cruz dupla", "Alvo", "Minimalista"
    };

    private int style = 3;
    private int color = Color.GREEN;
    private float sizePx = 120f;
    private float thickPx = 6f;
    private float rotation = 0f;
    private int opacity = 255;
    private Bitmap custom;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);

    public CrosshairView(Context c) { super(c); }

    public void configure(int style, int color, float sizePx, float thickPx,
                          float rotation, int opacity, String pngPath) {
        this.style = style; this.color = color; this.sizePx = sizePx;
        this.thickPx = thickPx; this.rotation = rotation; this.opacity = opacity;
        if (pngPath != null && pngPath.length() > 0) {
            File f = new File(pngPath);
            custom = f.exists() ? BitmapFactory.decodeFile(pngPath) : null;
        } else custom = null;
        invalidate();
    }

    @Override protected void onDraw(Canvas cv) {
        super.onDraw(cv);
        float cx = getWidth() / 2f, cy = getHeight() / 2f;
        float r = sizePx / 2f;
        cv.save();
        cv.rotate(rotation, cx, cy);
        if (custom != null) {
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            p.setAlpha(opacity);
            cv.drawBitmap(custom, null, new RectF(cx - r, cy - r, cx + r, cy + r), p);
            cv.restore();
            return;
        }
        paint.setColor(color); paint.setAlpha(opacity);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(thickPx);
        paint.setStrokeCap(Paint.Cap.ROUND);
        fill.setColor(color); fill.setAlpha(opacity);
        fill.setStyle(Paint.Style.FILL);
        float g = r * 0.28f; // vão central
        switch (style % STYLES) {
            case 0: cross(cv, cx, cy, r, 0); break;
            case 1: cv.drawCircle(cx, cy, thickPx * 1.2f, fill); break;
            case 2: cv.drawCircle(cx, cy, r, paint); break;
            case 3: cross(cv, cx, cy, r, g); cv.drawCircle(cx, cy, thickPx, fill); break;
            case 4: cv.drawCircle(cx, cy, r, paint); cv.drawCircle(cx, cy, thickPx, fill); break;
            case 5: { Path p = new Path(); p.moveTo(cx - r, cy + r * .5f); p.lineTo(cx, cy - r * .5f);
                      p.lineTo(cx + r, cy + r * .5f); cv.drawPath(p, paint); break; }
            case 6: cross(cv, cx, cy, r, g); break;
            case 7: cv.drawLine(cx - r, cy - r, cx + r, cy + r, paint);
                    cv.drawLine(cx - r, cy + r, cx + r, cy - r, paint); break;
            case 8: { Path p = diamond(cx, cy, r); cv.drawPath(p, paint); break; }
            case 9: cv.drawRect(cx - r, cy - r, cx + r, cy + r, paint); break;
            case 10: paint.setStrokeWidth(thickPx * 2.4f); cross(cv, cx, cy, r, g); break;
            case 11: paint.setStrokeWidth(Math.max(1.5f, thickPx * .45f)); cross(cv, cx, cy, r, 0); break;
            case 12: for (int i = 0; i < 4; i++) { double a = i * Math.PI / 2;
                        cv.drawCircle(cx + (float) Math.cos(a) * r, cy + (float) Math.sin(a) * r, thickPx * 1.1f, fill); } break;
            case 13: cv.drawArc(new RectF(cx - r, cy - r, cx + r, cy + r), 30, 300, false, paint);
                     cv.drawCircle(cx, cy, thickPx, fill); break;
            case 14: cv.drawCircle(cx, cy, r, paint); cv.drawCircle(cx, cy, r * .62f, paint); break;
            case 15: cv.drawCircle(cx, cy, r, paint); cross(cv, cx, cy, r * .7f, g * .7f); break;
            case 16: { Path p = new Path(); p.moveTo(cx, cy - r); p.lineTo(cx + r, cy + r * .8f);
                       p.lineTo(cx - r, cy + r * .8f); p.close(); cv.drawPath(p, paint); break; }
            case 17: for (int i = 0; i < 4; i++) { cv.save(); cv.rotate(i * 90, cx, cy);
                        Path p = new Path(); p.moveTo(cx - r * .3f, cy - r); p.lineTo(cx, cy - r * .55f);
                        p.lineTo(cx + r * .3f, cy - r); cv.drawPath(p, paint); cv.restore(); }
                     cv.drawCircle(cx, cy, thickPx, fill); break;
            case 18: cv.drawLine(cx - r * 1.5f, cy, cx + r * 1.5f, cy, paint);
                     cv.drawLine(cx, cy - r * 1.5f, cx, cy + r * 1.5f, paint); break;
            case 19: cv.drawCircle(cx, cy, r * .45f, fill); break;
            case 20: paint.setStrokeWidth(thickPx * 2.6f); cv.drawCircle(cx, cy, r * .8f, paint); break;
            case 21: cross(cv, cx, cy, r, g); cross(cv, cx, cy, r * .45f, g * .4f); break;
            case 22: cv.drawCircle(cx, cy, r, paint); cross(cv, cx, cy, r * 1.25f, r * 1.02f);
                     cv.drawCircle(cx, cy, thickPx, fill); break;
            case 23: cross(cv, cx, cy, r, g); cv.drawPath(diamond(cx, cy, r * .5f), paint); break;
            case 24: { Path p = new Path(); for (int i = 0; i < 6; i++) { double a = i * Math.PI / 3;
                        float x = cx + (float) Math.cos(a) * r, y = cy + (float) Math.sin(a) * r;
                        if (i == 0) p.moveTo(x, y); else p.lineTo(x, y); } p.close();
                        cv.drawPath(p, paint); cv.drawCircle(cx, cy, thickPx, fill); break; }
            case 25: for (int i = 0; i < 4; i++) { cv.save(); cv.rotate(i * 90, cx, cy);
                        cv.drawLine(cx - r, cy - r, cx - r * .45f, cy - r, paint);
                        cv.drawLine(cx - r, cy - r, cx - r, cy - r * .45f, paint); cv.restore(); } break;
            case 26: cv.drawLine(cx, cy - r, cx, cy + r, paint); break;
            case 27: cv.drawLine(cx - r, cy, cx + r, cy, paint); break;
            case 28: for (int i = 0; i < 4; i++) { cv.save(); cv.rotate(i * 45, cx, cy);
                        cv.drawLine(cx, cy - r, cx, cy - g, paint); cv.restore(); }
                     cv.drawCircle(cx, cy, thickPx * 1.2f, fill); break;
            case 29: cross(cv, cx, cy, r, g); paint.setStrokeWidth(thickPx * .6f);
                     cross(cv, cx, cy, r * .68f, g * .68f); break;
            case 30: cv.drawCircle(cx, cy, r, paint); cv.drawCircle(cx, cy, r * .66f, paint);
                     cv.drawCircle(cx, cy, r * .33f, paint); cv.drawCircle(cx, cy, thickPx, fill); break;
            default: cross(cv, cx, cy, r * .55f, g * .8f); cv.drawCircle(cx, cy, thickPx * .8f, fill); break;
        }
        cv.restore();
    }

    private void cross(Canvas cv, float cx, float cy, float r, float gap) {
        cv.drawLine(cx - r, cy, cx - gap, cy, paint);
        cv.drawLine(cx + gap, cy, cx + r, cy, paint);
        cv.drawLine(cx, cy - r, cx, cy - gap, paint);
        cv.drawLine(cx, cy + gap, cx, cy + r, paint);
    }

    private Path diamond(float cx, float cy, float r) {
        Path p = new Path();
        p.moveTo(cx, cy - r); p.lineTo(cx + r, cy); p.lineTo(cx, cy + r); p.lineTo(cx - r, cy);
        p.close();
        return p;
    }
}
