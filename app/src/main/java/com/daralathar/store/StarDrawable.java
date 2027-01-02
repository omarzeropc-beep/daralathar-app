package com.daralathar.store;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

/** نجمة ثمانية ذهبية: مربعان متقاطعان */
final class StarDrawable extends Drawable {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    @Override
    protected void onBoundsChange(Rect b) {
        paint.setShader(new LinearGradient(b.left, b.top, b.right, b.bottom,
            0xFFF2D08A, 0xFFD29F49, Shader.TileMode.CLAMP));
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        float half = b.width() * 0.35f, round = half * 0.25f, x = b.exactCenterX(), y = b.exactCenterY();
        RectF square = new RectF(x - half, y - half, x + half, y + half);
        canvas.drawRoundRect(square, round, round, paint);
        canvas.save();
        canvas.rotate(45, x, y);
        canvas.drawRoundRect(square, round, round, paint);
        canvas.restore();
    }

    @Override
    public void setAlpha(int alpha) {
    }

    @Override
    public void setColorFilter(ColorFilter filter) {
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
