package com.example.mscalculator;

import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

public class DrawingView extends View {

    private Paint drawPaint, erasePaint;
    private Path currentPath;

    private Bitmap bitmap;
    private Canvas bitmapCanvas;

    private boolean eraserMode = false;

    // ⭐ answer position
    private float answerY = -1;

    // ===============================
    // ⭐ PROFESSIONAL STROKE SYSTEM
    // ===============================
    private static class Stroke {
        Path path;
        Paint paint;

        Stroke(Path p, Paint pt) {
            path = p;
            paint = pt;
        }
    }

    private List<Stroke> strokes = new ArrayList<>();
    private List<Stroke> redoStrokes = new ArrayList<>();

    public DrawingView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {

        currentPath = new Path();

        // ✍ Pen
        drawPaint = new Paint();
        drawPaint.setColor(Color.WHITE);
        drawPaint.setStyle(Paint.Style.STROKE);
        drawPaint.setStrokeWidth(15f);
        drawPaint.setAntiAlias(true);
        drawPaint.setStrokeCap(Paint.Cap.ROUND);
        drawPaint.setStrokeJoin(Paint.Join.ROUND);

        // 🧽 Eraser
        erasePaint = new Paint();
        erasePaint.setStyle(Paint.Style.STROKE);
        erasePaint.setStrokeWidth(40f);
        erasePaint.setAntiAlias(true);
        erasePaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
        erasePaint.setStrokeCap(Paint.Cap.ROUND);
        erasePaint.setStrokeJoin(Paint.Join.ROUND);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        bitmapCanvas = new Canvas(bitmap);
    }

    @Override
    protected void onDraw(Canvas canvas) {

        canvas.drawBitmap(bitmap, 0, 0, null);

        // live preview
        if (!currentPath.isEmpty()) {
            canvas.drawPath(currentPath, eraserMode ? erasePaint : drawPaint);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {

        float x = event.getX();
        float y = event.getY();

        switch (event.getAction()) {

            case MotionEvent.ACTION_DOWN:
                currentPath = new Path();
                currentPath.moveTo(x, y);
                break;

            case MotionEvent.ACTION_MOVE:
                currentPath.lineTo(x, y);
                break;

            case MotionEvent.ACTION_UP:

                // copy paint & path
                Paint newPaint = new Paint(eraserMode ? erasePaint : drawPaint);
                Path newPath = new Path(currentPath);

                strokes.add(new Stroke(newPath, newPaint));
                redoStrokes.clear();

                redraw();
                currentPath.reset();
                break;
        }

        invalidate();
        return true;
    }

    private void redraw() {
        bitmap.eraseColor(Color.TRANSPARENT);

        for (Stroke s : strokes) {
            bitmapCanvas.drawPath(s.path, s.paint);
        }

        invalidate();
    }

    // ===============================
    // ⭐ CLEAR
    // ===============================
    public void clear() {
        strokes.clear();
        redoStrokes.clear();
        bitmap.eraseColor(Color.TRANSPARENT);

        answerY = -1;   // ⭐ RESET answer position

        invalidate();
    }

    // ===============================
    // ⭐ MODE
    // ===============================
    public void setEraser(boolean eraser) {
        eraserMode = eraser;
    }

    // ===============================
    // ⭐ UNDO / REDO
    // ===============================
    public void undo() {
        if (!strokes.isEmpty()) {
            redoStrokes.add(strokes.remove(strokes.size() - 1));
            redraw();
        }
    }

    public void redo() {
        if (!redoStrokes.isEmpty()) {
            strokes.add(redoStrokes.remove(redoStrokes.size() - 1));
            redraw();
        }
    }

    // ===============================
    // ⭐ PEN CONTROL
    // ===============================
    public void setPenColor(int color) {
        drawPaint.setColor(color);
    }

    public void setPenSize(float size) {
        if (size < 5) size = 5;
        drawPaint.setStrokeWidth(size);
    }

    public float getPenSize() {
        return drawPaint.getStrokeWidth();
    }

    // ===============================
    // ⭐ ERASER CONTROL
    // ===============================
    public void setEraserSize(float size) {
        if (size < 20) size = 20;
        erasePaint.setStrokeWidth(size);
    }

    public float getEraserSize() {
        return erasePaint.getStrokeWidth();
    }

    public void increaseEraserSize() {
        erasePaint.setStrokeWidth(erasePaint.getStrokeWidth() + 10);
    }

    public void decreaseEraserSize() {
        float size = erasePaint.getStrokeWidth() - 10;
        if (size < 20) size = 20;
        erasePaint.setStrokeWidth(size);
    }

    // ===============================
    // ⭐ ML IMAGE
    // ===============================
    public Bitmap getBitmap() {
        return bitmap;
    }

    // ===============================
    // ⭐ DRAW ANSWER (NO OVERLAP)
    // ===============================
    public void drawAnswer(String answer) {

        Paint textPaint = new Paint();
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(80f);
        textPaint.setAntiAlias(true);

        float x = 50;

        // first answer
        if (answerY == -1) {
            answerY = getHeight() - 150;
        } else {
            answerY += 100;  // next line
        }

        bitmapCanvas.drawText(answer, x, answerY, textPaint);

        invalidate();
    }
}
