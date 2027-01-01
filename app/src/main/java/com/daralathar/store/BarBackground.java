package com.daralathar.store;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

/** خلفية الشريط السفلي: أخضر ملكي بحافة ذهبية ومنحنى حول زر البحث */
final class BarBackground extends Drawable {
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float dp;

    BarBackground(float density, int green, int gold) {
        dp = density;
        fill.setColor(green);
        edge.setColor(gold);
        edge.setStyle(Paint.Style.STROKE);
        edge.setStrokeWidth(2 * density);
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        float w = b.width(), h = b.height(), mid = w / 2, top = 15 * dp, r = 16 * dp, peak = dp;
        Path p = new Path();
        p.moveTo(0, top + r);
        p.quadTo(0, top, r, top);
        p.lineTo(mid - 64 * dp, top);
        p.cubicTo(mid - 36 * dp, top, mid - 38 * dp, peak, mid, peak);
        p.cubicTo(mid + 38 * dp, peak, mid + 36 * dp, top, mid + 64 * dp, top);
        p.lineTo(w - r, top);
        p.quadTo(w, top, w, top + r);
        Path area = new Path(p);
        area.lineTo(w, h);
        area.lineTo(0, h);
        area.close();
        canvas.drawColor(0xFFFFFFFF);
        canvas.drawPath(area, fill);
        canvas.drawPath(p, edge);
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
