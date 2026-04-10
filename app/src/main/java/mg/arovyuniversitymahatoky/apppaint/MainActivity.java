package mg.arovyuniversitymahatoky.apppaint;

import android.graphics.*;
import android.os.*;
import android.provider.MediaStore;
import android.content.ContentValues;
import android.net.Uri;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import android.content.*;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.*;

import mg.arovyuniversitymahatoky.apppaint.R;

public class MainActivity extends AppCompatActivity {

    private com.example.paintapp.DrawingView drawingView;

    private final int[] COLORS = {
            Color.BLACK, Color.RED, Color.GREEN, Color.BLUE,
            Color.YELLOW, Color.CYAN, Color.MAGENTA,
            Color.parseColor("#FF6600"), Color.WHITE
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        drawingView = findViewById(R.id.drawingView);
        setupPalette();
        setupButtons();
    }

    private void setupPalette() {
        LinearLayout palette = findViewById(R.id.colorPalette);
        int size = Math.round(36 *
                getResources().getDisplayMetrics().density);
        for (int color : COLORS) {
            View v = new View(this);
            LinearLayout.LayoutParams p =
                    new LinearLayout.LayoutParams(size, size);
            p.setMargins(6, 0, 6, 0);
            v.setLayoutParams(p);
            v.setBackgroundColor(color);
            final int c = color;
            v.setOnClickListener(x -> drawingView.setColor(c));
            palette.addView(v);
        }
    }

    private void setupButtons() {
        findViewById(R.id.btnBrush).setOnClickListener(v ->
                drawingView.setEraserMode(false));

        findViewById(R.id.btnEraser).setOnClickListener(v ->
                drawingView.setEraserMode(true));

        SeekBar seek = findViewById(R.id.seekBrushSize);
        seek.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    public void onProgressChanged(
                            SeekBar s, int p, boolean u) {
                        drawingView.setBrushSize(Math.max(2f, p));
                    }

                    public void onStartTrackingTouch(SeekBar s) {}
                    public void onStopTrackingTouch(SeekBar s) {}
                });

        findViewById(R.id.btnUndo).setOnClickListener(v ->
                drawingView.undo());
        findViewById(R.id.btnRedo).setOnClickListener(v ->
                drawingView.redo());

        findViewById(R.id.btnClear).setOnClickListener(v ->
                new androidx.appcompat.app.AlertDialog.Builder(this)
                        .setMessage("Effacer tout ?")
                        .setPositiveButton("Oui",
                                (d, w) -> drawingView.clearCanvas())
                        .setNegativeButton("Non", null).show());

        findViewById(R.id.btnSave).setOnClickListener(v ->
                saveImage());
    }

    private void saveImage() {
        Bitmap bmp = drawingView.getBitmap();
        String name = "Paint_" + new SimpleDateFormat(
                "yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // Android 10+ : MediaStore (pas besoin de permission)
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.Images.Media.DISPLAY_NAME,
                        name + ".png");
                cv.put(MediaStore.Images.Media.MIME_TYPE,
                        "image/png");
                cv.put(MediaStore.Images.Media.RELATIVE_PATH,
                        Environment.DIRECTORY_PICTURES + "/PaintApp");
                Uri uri = getContentResolver().insert(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
                if (uri != null) {
                    try (OutputStream out =
                                 getContentResolver().openOutputStream(uri)) {
                        bmp.compress(
                                Bitmap.CompressFormat.PNG, 100, out);
                    }
                }
            } else {
                // Android 9 et moins
                MediaStore.Images.Media.insertImage(
                        getContentResolver(), bmp, name, "PaintApp");
            }
            Toast.makeText(this, "Image sauvegardee",
                    Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Erreur : " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }
}