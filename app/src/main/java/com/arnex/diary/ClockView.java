package com.arnex.diary;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

import java.util.Calendar;

public class ClockView extends View {

    private static final int GREEN = 0xFFC6FF6F;
    private static final int RED = 0xFFFF7A6F;

    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint face = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tickMajor = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tickMinor = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hourHand = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint minHand = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint secHand = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint center = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint centerDot = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint number = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF arcRect = new RectF();

    private boolean running = false;

    public ClockView(Context c) {
        super(c);
        face.setStyle(Paint.Style.FILL);
        ring.setStyle(Paint.Style.STROKE);
        ring.setStrokeWidth(dp(1.6f));
        ring.setColor(0x40FFFFFF);
        tickMajor.setStrokeWidth(dp(2.4f));
        tickMajor.setStrokeCap(Paint.Cap.ROUND);
        tickMajor.setColor(0x73FFFFFF);
        tickMinor.setStrokeWidth(dp(1.1f));
        tickMinor.setStrokeCap(Paint.Cap.ROUND);
        tickMinor.setColor(0x2EFFFFFF);
        hourHand.setStrokeWidth(dp(5f));
        hourHand.setStrokeCap(Paint.Cap.ROUND);
        hourHand.setColor(Color.WHITE);
        minHand.setStrokeWidth(dp(3.4f));
        minHand.setStrokeCap(Paint.Cap.ROUND);
        minHand.setColor(Color.WHITE);
        secHand.setStrokeWidth(dp(1.7f));
        secHand.setStrokeCap(Paint.Cap.ROUND);
        secHand.setColor(GREEN);
        center.setStyle(Paint.Style.FILL);
        centerDot.setStyle(Paint.Style.FILL);
        centerDot.setColor(GREEN);
        number.setColor(0x8CFFFFFF);
        number.setTextSize(dp(13));
        number.setTextAlign(Paint.Align.CENTER);
    }

    private float dp(float v) {
        return v * getResources().getDisplayMetrics().density;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        float cx = w / 2f;
        float cy = h / 2f;
        float r = Math.min(w, h) / 2f - dp(4);

        arcRect.set(cx - r, cy - r, cx + r, cy + r);
        face.setShader(new RadialGradient(cx, cy - r * 0.3f, r * 1.35f,
                new int[]{0x1FFFFFFF, 0x0AFFFFFF, 0x05000000},
                new float[]{0f, 0.6f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(cx, cy, r, face);
        canvas.drawCircle(cx, cy, r, ring);

        float tickOuter = r - dp(10);
        float tickInnerMaj = r - dp(19);
        float tickInnerMin = r - dp(15);
        for (int i = 0; i < 60; i++) {
            double ang = Math.toRadians(i * 6 - 90);
            float sx = cx + (float) Math.cos(ang) * (i % 5 == 0 ? tickInnerMaj : tickInnerMin);
            float sy = cy + (float) Math.sin(ang) * (i % 5 == 0 ? tickInnerMaj : tickInnerMin);
            float ex = cx + (float) Math.cos(ang) * tickOuter;
            float ey = cy + (float) Math.sin(ang) * tickOuter;
            canvas.drawLine(sx, sy, ex, ey, i % 5 == 0 ? tickMajor : tickMinor);
        }

        number.setTextSize(dp(13));
        Paint.FontMetrics fm = number.getFontMetrics();
        float numOff = (fm.ascent + fm.descent) / 2f;
        float numR = r - dp(34);
        String[] labels = {"12", "3", "6", "9"};
        for (int i = 0; i < 4; i++) {
            double ang = Math.toRadians(i * 90 - 90);
            float x = cx + (float) Math.cos(ang) * numR;
            float y = cy + (float) Math.sin(ang) * numR - numOff;
            canvas.drawText(labels[i], x, y, number);
        }

        Calendar cal = Calendar.getInstance();
        float sec = cal.get(Calendar.SECOND) + cal.get(Calendar.MILLISECOND) / 1000f;
        float min = cal.get(Calendar.MINUTE) + sec / 60f;
        float hour = (cal.get(Calendar.HOUR) % 12) + min / 60f;

        drawHand(canvas, cx, cy, hour * 30 - 90, r * 0.48f, hourHand, 0);
        drawHand(canvas, cx, cy, min * 6 - 90, r * 0.68f, minHand, 0);
        drawHand(canvas, cx, cy, sec * 6 - 90, r * 0.78f, secHand, dp(14));

        center.setShader(new RadialGradient(cx, cy, dp(11),
                new int[]{GREEN, 0xFF9FE83F}, new float[]{0f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(cx, cy, dp(8.5f), center);
        canvas.drawCircle(cx, cy, dp(3.2f), centerDot);

        if (running) postInvalidateOnAnimation();
    }

    private void drawHand(Canvas canvas, float cx, float cy, float angleDeg,
                          float len, Paint p, float tail) {
        double ang = Math.toRadians(angleDeg);
        float x1 = cx - (float) Math.cos(ang) * tail;
        float y1 = cy - (float) Math.sin(ang) * tail;
        float x2 = cx + (float) Math.cos(ang) * len;
        float y2 = cy + (float) Math.sin(ang) * len;
        canvas.drawLine(x1, y1, x2, y2, p);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        running = true;
        postInvalidateOnAnimation();
    }

    @Override
    protected void onDetachedFromWindow() {
        running = false;
        super.onDetachedFromWindow();
    }
}
