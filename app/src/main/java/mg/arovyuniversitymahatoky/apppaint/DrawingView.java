package com.example.paintapp;

import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import java.util.ArrayList;

public class DrawingView extends View {

    private Path currentPath;
    private Paint drawPaint, canvasPaint;
    private Bitmap canvasBitmap;
    private Canvas drawingCanvas;

    // Historique pour Undo/Redo
    private ArrayList<PathInfo> paths = new ArrayList<>();
    private ArrayList<PathInfo> redoStack = new ArrayList<>();

    private int currentColor = Color.BLACK;
    private float currentBrushSize = 10f;
    private boolean isEraserMode = false;

    // Classe interne : un path + ses parametres de dessin
    static class PathInfo {
        Path path;
        Paint paint;
        PathInfo(Path p, Paint pt) {
            path = p;
            paint = new Paint(pt); // copie profonde
        }
    }

    public DrawingView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        drawPaint = new Paint();
        drawPaint.setColor(currentColor);
        drawPaint.setAntiAlias(true);       // Lissage des bords
        drawPaint.setStrokeWidth(currentBrushSize);
        drawPaint.setStyle(Paint.Style.STROKE);
        drawPaint.setStrokeJoin(Paint.Join.ROUND);
        drawPaint.setStrokeCap(Paint.Cap.ROUND); // Extremites rondes
        canvasPaint = new Paint(Paint.DITHER_FLAG);
        currentPath = new Path();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        super.onSizeChanged(w, h, oldW, oldH);
        // Cree le bitmap a la taille de la vue

        canvasBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        drawingCanvas = new Canvas(canvasBitmap);
        drawingCanvas.drawColor(Color.WHITE); // Fond blanc
    }

    @Override
    protected void onDraw(Canvas canvas) {
        // 1) Affiche le bitmap (contient tout ce qui a ete dessine)
        canvas.drawBitmap(canvasBitmap, 0, 0, canvasPaint);
        // 2) Affiche le chemin en cours (pas encore valide)
        canvas.drawPath(currentPath, drawPaint);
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
                // Valide le path : dessine-le sur le bitmap
                drawingCanvas.drawPath(currentPath, drawPaint);
                // Sauvegarde pour Undo
                paths.add(new PathInfo(currentPath, drawPaint));
                redoStack.clear(); // Redo invalide apres nouvelle action
                currentPath = new Path();
                break;
        }
        invalidate(); // Force le redessin de la vue
        return true;
    }

    public void setColor(int color) {
        currentColor = color;
        isEraserMode = false;
        drawPaint.setColor(color);
    }

    public void setBrushSize(float size) {
        currentBrushSize = size;
        drawPaint.setStrokeWidth(size);
    }

    public void setEraserMode(boolean eraser) {
        isEraserMode = eraser;
        if (eraser) {
            drawPaint.setColor(Color.WHITE);
            drawPaint.setStrokeWidth(currentBrushSize * 2);
        } else {
            drawPaint.setColor(currentColor);
            drawPaint.setStrokeWidth(currentBrushSize);
        }
    }

    public void undo() {
        if (!paths.isEmpty()) {
            redoStack.add(paths.remove(paths.size() - 1));
            redrawAll();
        }
    }

    public void redo() {
        if (!redoStack.isEmpty()) {
            PathInfo pi = redoStack.remove(redoStack.size() - 1);
            paths.add(pi);
            drawingCanvas.drawPath(pi.path, pi.paint);
            invalidate();
        }
    }
    public void clearCanvas() {
        paths.clear();
        redoStack.clear();
        drawingCanvas.drawColor(Color.WHITE);
        invalidate();
    }
    private void redrawAll() {
        drawingCanvas.drawColor(Color.WHITE);
        for (PathInfo pi : paths)
            drawingCanvas.drawPath(pi.path, pi.paint);
        invalidate();
    }
    public Bitmap getBitmap() { return canvasBitmap; }
}