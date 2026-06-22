package mg.arovyuniversitymahatoky.applicationpaint;


import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import java.util.ArrayList;

public class DrawingView extends View {

    // Objets graphiques
    private Path   currentPath;   // Trace en cours
    private Paint  drawPaint;     // Pinceau actif
    private Paint  canvasPaint;   // Affichage du bitmap
    private Bitmap canvasBitmap;  // Surface persistante
    private Canvas drawingCanvas; // Canvas lie au bitmap

    // Historique Undo / Redo
    private ArrayList<PathInfo> paths     = new ArrayList<>();
    private ArrayList<PathInfo> redoStack = new ArrayList<>();

    // Etat courant
    private int     currentColor     = Color.BLACK;
    private float   currentBrushSize = 10f;
    private boolean isEraserMode     = false;

    // Snapshot d'un trace pour l'historique
    static class PathInfo {
        Path path;
        Paint paint;
        PathInfo(Path p, Paint pt) {
            path  = p;
            paint = new Paint(pt); // copie profonde — INDISPENSABLE
        }
    }

    public DrawingView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        drawPaint = new Paint();
        drawPaint.setColor(currentColor);
        drawPaint.setAntiAlias(true);
        drawPaint.setStrokeWidth(currentBrushSize);
        drawPaint.setStyle(Paint.Style.STROKE);
        drawPaint.setStrokeJoin(Paint.Join.ROUND);
        drawPaint.setStrokeCap(Paint.Cap.ROUND);
        canvasPaint = new Paint(Paint.DITHER_FLAG);
        currentPath = new Path();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        super.onSizeChanged(w, h, oldW, oldH);
        canvasBitmap  = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        drawingCanvas = new Canvas(canvasBitmap);
        drawingCanvas.drawColor(Color.WHITE);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.drawBitmap(canvasBitmap, 0, 0, canvasPaint);
        canvas.drawPath(currentPath, drawPaint);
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
        drawPaint.setColor(eraser ? Color.WHITE : currentColor);
        drawPaint.setStrokeWidth(
                eraser ? currentBrushSize * 2 : currentBrushSize);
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
    // Ajouter dans DrawingView.java :
    public enum DrawMode { FREEHAND, LINE, RECTANGLE, CIRCLE, ERASER }
    private DrawMode currentMode = DrawMode.FREEHAND;
    private float startX, startY;

    public void setDrawMode(DrawMode mode) {
        currentMode  = mode;
        isEraserMode = (mode == DrawMode.ERASER);
        if (isEraserMode) {
            drawPaint.setColor(Color.WHITE);
            drawPaint.setStrokeWidth(currentBrushSize * 2);
        } else {
            drawPaint.setColor(currentColor);
            drawPaint.setStrokeWidth(currentBrushSize);
        }
    }
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                startX = x; startY = y;
                if (currentMode == DrawMode.FREEHAND ||
                        currentMode == DrawMode.ERASER) {
                    currentPath = new Path();
                    currentPath.moveTo(x, y);
                }
                break;
            case MotionEvent.ACTION_MOVE:
                if (currentMode == DrawMode.FREEHAND ||
                        currentMode == DrawMode.ERASER)
                    currentPath.lineTo(x, y);
                break;
            case MotionEvent.ACTION_UP:
                switch (currentMode) {
                    case FREEHAND: case ERASER:
                        drawingCanvas.drawPath(currentPath, drawPaint);
                        paths.add(new PathInfo(currentPath, drawPaint));
                        currentPath = new Path();
                        break;
                    case LINE:
                        drawingCanvas.drawLine(
                                startX, startY, x, y, drawPaint);
                        break;
                    case RECTANGLE:
                        RectF r = new RectF(
                                Math.min(startX,x), Math.min(startY,y),
                                Math.max(startX,x), Math.max(startY,y));
                        drawingCanvas.drawRect(r, drawPaint);
                        break;
                    case CIRCLE:
                        float rad = (float) Math.hypot(
                                x - startX, y - startY);
                        drawingCanvas.drawCircle(
                                startX, startY, rad, drawPaint);
                        break;
                }
                redoStack.clear();
                break;
        }
        invalidate();
        return true;
    }
}
