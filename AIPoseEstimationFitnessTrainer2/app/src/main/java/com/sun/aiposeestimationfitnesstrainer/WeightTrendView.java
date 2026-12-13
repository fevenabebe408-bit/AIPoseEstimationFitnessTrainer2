package com.sun.aiposeestimationfitnesstrainer;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import com.sun.aiposeestimationfitnesstrainer.utils.BodyMetricsRepository.WeightRecord;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class WeightTrendView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private List<WeightRecord> records = new ArrayList<>();
    private float goalWeight = Float.NaN;

    public WeightTrendView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void setData(List<WeightRecord> records, float goalWeight) {
        this.records = new ArrayList<>(records);
        this.goalWeight = goalWeight;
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

        float left = dp(38);
        float right = width - dp(14);
        float top = dp(16);
        float bottom = height - dp(30);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(1));
        paint.setColor(Color.rgb(235, 239, 235));
        for (int line = 0; line < 4; line++) {
            float y = top + (bottom - top) * line / 3f;
            canvas.drawLine(left, y, right, y, paint);
        }

        if (records.isEmpty()) {
            paint.setStyle(Paint.Style.FILL);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTextSize(sp(14));
            paint.setColor(Color.rgb(113, 128, 120));
            canvas.drawText(
                    getContext().getString(R.string.body_weight_chart_empty),
                    width / 2f,
                    height / 2f,
                    paint);
            return;
        }

        float minimum = Float.POSITIVE_INFINITY;
        float maximum = Float.NEGATIVE_INFINITY;
        for (WeightRecord record : records) {
            minimum = Math.min(minimum, record.getWeightPounds());
            maximum = Math.max(maximum, record.getWeightPounds());
        }
        if (Float.isFinite(goalWeight)) {
            minimum = Math.min(minimum, goalWeight);
            maximum = Math.max(maximum, goalWeight);
        }
        float range = Math.max(4f, maximum - minimum);
        minimum -= range * 0.15f;
        maximum += range * 0.15f;

        if (Float.isFinite(goalWeight)) {
            float goalY = mapY(goalWeight, minimum, maximum, top, bottom);
            paint.setColor(Color.rgb(41, 171, 97));
            paint.setStrokeWidth(dp(1.5f));
            paint.setPathEffect(new DashPathEffect(new float[]{dp(5), dp(4)}, 0));
            canvas.drawLine(left, goalY, right, goalY, paint);
            paint.setPathEffect(null);
            paint.setStyle(Paint.Style.FILL);
            paint.setTextAlign(Paint.Align.RIGHT);
            paint.setTextSize(sp(11));
            canvas.drawText(
                    getContext().getString(R.string.body_weight_goal_label, goalWeight),
                    right,
                    Math.max(top + dp(12), goalY - dp(4)),
                    paint);
        }

        Path trend = new Path();
        float xRange = Math.max(1, records.size() - 1);
        for (int index = 0; index < records.size(); index++) {
            float x = left + (right - left) * index / xRange;
            float y = mapY(records.get(index).getWeightPounds(), minimum, maximum, top, bottom);
            if (index == 0) {
                trend.moveTo(x, y);
            } else {
                trend.lineTo(x, y);
            }
        }
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(3));
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setColor(Color.rgb(37, 171, 90));
        canvas.drawPath(trend, paint);

        paint.setStyle(Paint.Style.FILL);
        for (int index = 0; index < records.size(); index++) {
            float x = left + (right - left) * index / xRange;
            float y = mapY(records.get(index).getWeightPounds(), minimum, maximum, top, bottom);
            paint.setColor(Color.WHITE);
            canvas.drawCircle(x, y, dp(7), paint);
            paint.setColor(Color.rgb(37, 171, 90));
            canvas.drawCircle(x, y, dp(4.5f), paint);
        }

        paint.setColor(Color.rgb(142, 152, 148));
        paint.setTextSize(sp(11));
        paint.setTextAlign(Paint.Align.LEFT);
        canvas.drawText(String.format(Locale.getDefault(), "%.1f", maximum), 0, top + dp(4), paint);
        canvas.drawText(String.format(Locale.getDefault(), "%.1f", minimum), 0, bottom, paint);
    }

    private float mapY(float value, float minimum, float maximum, float top, float bottom) {
        return bottom - (value - minimum) / (maximum - minimum) * (bottom - top);
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }

    private float sp(float value) {
        return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP,
                value,
                getResources().getDisplayMetrics());
    }
}
