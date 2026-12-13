package com.sun.aiposeestimationfitnesstrainer;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

public final class BmiScaleView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float bmi = Float.NaN;

    public BmiScaleView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void setBmi(float bmi) {
        this.bmi = bmi;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float width = getWidth();
        float height = getHeight();
        if (width <= 0f || height <= 0f) {
            return;
        }

        float gap = dp(3);
        float segmentWidth = (width - gap * 3f) / 4f;
        int[] colors = {
                Color.rgb(38, 130, 224),
                Color.rgb(30, 190, 119),
                Color.rgb(255, 195, 69),
                Color.rgb(232, 104, 35)
        };
        paint.setStyle(Paint.Style.FILL);
        float top = dp(7);
        float bottom = Math.max(top + dp(8), height - dp(7));
        for (int index = 0; index < colors.length; index++) {
            float left = index * (segmentWidth + gap);
            paint.setColor(colors[index]);
            canvas.drawRoundRect(
                    new RectF(left, top, left + segmentWidth, bottom), dp(3), dp(3), paint);
        }
        if (Float.isFinite(bmi) && bmi > 0f) {
            float fraction = Math.max(0f, Math.min(1f, (bmi - 15f) / 25f));
            float markerX = Math.max(dp(2), Math.min(width - dp(2), fraction * width));
            paint.setColor(Color.rgb(29, 48, 40));
            canvas.drawRoundRect(
                    new RectF(markerX - dp(1.5f), dp(2), markerX + dp(1.5f), height - dp(2)),
                    dp(1.5f),
                    dp(1.5f),
                    paint);
        }
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }
}
