package com.daralathar.store;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;

/** خلفية الافتتاح "القبة": أعلى أخضر بزخرفة، وأسفل كريمي بحافة مقوسة وميدالية */
final class SplashBackground extends Drawable {
    private static final int GREEN = 0xFF0A4A33, CREAM = 0xFFF8F3E4, GOLD = 0xFFD29F49;
    /** موضع مركز الميدالية من ارتفاع الشاشة، ويطابق أوزان splash.xml */
    private static final float MIDDLE = 0.535f;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    @Override
    public void draw(Canvas canvas) {
        float w = getBounds().width(), h = getBounds().height();
        float s = w / 300f, mid = h * MIDDLE;
        canvas.drawColor(GREEN);
        stroke(0x33E0AE58, 0.9f * s);
        for (float y = 0; y < mid + 60 * s; y += 60 * s) {
            for (float x = 0; x <= w + 1; x += 60 * s) {
                canvas.drawPath(star(x, y, 26 * s, 19.9f * s), paint);
                canvas.drawLine(x + 26 * s, y, x + 34 * s, y, paint);
                canvas.drawLine(x, y + 26 * s, x, y + 34 * s, paint);
            }
        }
        Path dome = curve(w, mid, s);
        dome.lineTo(w, h);
        dome.lineTo(0, h);
        dome.close();
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(CREAM);
        canvas.drawPath(dome, paint);
        stroke(GOLD, 3 * s);
        canvas.drawPath(curve(w, mid - 6 * s, s), paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(GREEN);
        canvas.drawCircle(w / 2, mid, 24 * s, paint);
        stroke(GOLD, 2.5f * s);
        canvas.drawCircle(w / 2, mid, 24 * s, paint);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawPath(star(w / 2, mid, 13 * s, 8 * s), paint);
    }

    private void stroke(int color, float width) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(color);
        paint.setStrokeWidth(width);
    }

    private static Path curve(float w, float mid, float s) {
        float edge = mid + 40 * s, top = mid + 4 * s;
        Path p = new Path();
        p.moveTo(0, edge);
        p.cubicTo(50 * s, edge, 62 * s, top, w / 2, top);
        p.cubicTo(w - 62 * s, top, w - 50 * s, edge, w, edge);
        return p;
    }

    private static Path star(float x, float y, float outer, float inner) {
        Path p = new Path();
        for (int i = 0; i < 16; i++) {
            double a = i * Math.PI / 8;
            float r = i % 2 == 0 ? outer : inner;
            float px = x + (float) (r * Math.cos(a)), py = y + (float) (r * Math.sin(a));
            if (i == 0) p.moveTo(px, py);
            else p.lineTo(px, py);
        }
        p.close();
        return p;
    }

    @Override
    public void setAlpha(int alpha) {
    }

    @Override
    public void setColorFilter(ColorFilter filter) {
    }

    @Override
    public int getOpacity() {
        return PixelFormat.OPAQUE;
    }
}
