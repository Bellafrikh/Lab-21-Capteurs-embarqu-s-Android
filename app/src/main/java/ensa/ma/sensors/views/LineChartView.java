package ensa.ma.sensors.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/**
 * A sleek and modern real-time data chart.
 * Draws smooth transitions and gradients to make data observation pleasant.
 */
public class LineChartView extends View {

    private final List<Float> values = new ArrayList<>();
    private final int maxPoints = 80;

    private final Paint axisPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public LineChartView(Context context) {
        super(context);

        axisPaint.setColor(Color.parseColor("#BDBDBD"));
        axisPaint.setStrokeWidth(2);

        linePaint.setColor(Color.parseColor("#1976D2")); // Deep Blue
        linePaint.setStrokeWidth(6);
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeCap(Paint.Cap.ROUND);
        linePaint.setStrokeJoin(Paint.Join.ROUND);

        fillPaint.setStyle(Paint.Style.FILL);

        textPaint.setColor(Color.GRAY);
        textPaint.setTextSize(28);
        textPaint.setTypeface(android.graphics.Typeface.create("sans-serif-light", android.graphics.Typeface.NORMAL));
    }

    public void addValue(float value) {
        if (values.size() >= maxPoints) {
            values.remove(0);
        }
        values.add(value);
        postInvalidateOnAnimation();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();
        float padding = 60f;

        // Draw basic axes
        canvas.drawLine(padding, height - padding, width - 20, height - padding, axisPaint);
        canvas.drawLine(padding, 20, padding, height - padding, axisPaint);

        if (values.size() < 2) {
            canvas.drawText("📡 En attente du flux de données...", width / 4f, height / 2f, textPaint);
            return;
        }

        float min = Float.MAX_VALUE;
        float max = -Float.MAX_VALUE;

        for (float value : values) {
            min = Math.min(min, value);
            max = Math.max(max, value);
        }

        // Add some breathing room to the scale
        float range = max - min;
        if (range == 0) range = 1;
        max += range * 0.1f;
        min -= range * 0.1f;

        Path linePath = new Path();
        Path fillPath = new Path();

        float xStep = (width - padding - 20) / (maxPoints - 1);

        for (int i = 0; i < values.size(); i++) {
            float x = padding + i * xStep;
            float normalizedValue = (values.get(i) - min) / (max - min);
            float y = height - padding - normalizedValue * (height - padding - 40);

            if (i == 0) {
                linePath.moveTo(x, y);
                fillPath.moveTo(x, height - padding);
                fillPath.lineTo(x, y);
            } else {
                linePath.lineTo(x, y);
                fillPath.lineTo(x, y);
            }
            
            if (i == values.size() - 1) {
                fillPath.lineTo(x, height - padding);
                fillPath.close();
            }
        }

        // Draw gradient fill
        fillPaint.setShader(new LinearGradient(0, 0, 0, height, 
                Color.argb(80, 25, 118, 210), Color.TRANSPARENT, Shader.TileMode.CLAMP));
        canvas.drawPath(fillPath, fillPaint);

        // Draw the main line
        canvas.drawPath(linePath, linePaint);

        // Draw labels
        canvas.drawText(String.format("MAX: %.1f", max), padding + 10, 40, textPaint);
        canvas.drawText(String.format("MIN: %.1f", min), padding + 10, height - 10, textPaint);
    }
}
