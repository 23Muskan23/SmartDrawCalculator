package com.example.mscalculator;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupWindow;
import android.widget.SeekBar;
import androidx.appcompat.app.AppCompatActivity;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

public class DrawActivity extends AppCompatActivity {

    DrawingView drawingView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_draw);

        drawingView = findViewById(R.id.drawingView);

        findViewById(R.id.btnSave).setOnClickListener(v -> saveDrawing());


        // 🔙 Back
        findViewById(R.id.btnBackToCalc).setOnClickListener(v -> finish());

        // ✍ Pen
        findViewById(R.id.btnPen).setOnClickListener(v -> drawingView.setEraser(false));

        // 🧽 Eraser
        findViewById(R.id.btnEraser).setOnClickListener(v -> drawingView.setEraser(true));

        // 🧼 Clear
        findViewById(R.id.btnClear).setOnClickListener(v -> drawingView.clear());

        // ↩ Undo
        findViewById(R.id.btnUndo).setOnClickListener(v -> drawingView.undo());

        // ↪ Redo
        findViewById(R.id.btnRedo).setOnClickListener(v -> drawingView.redo());

        // 🧠 READ
        findViewById(R.id.btnRecognize).setOnClickListener(v -> recognizeText());

        // ===============================
        // ⭐ PEN LONG PRESS → COLOR + SIZE
        // ===============================
        findViewById(R.id.btnPen).setOnLongClickListener(v -> {
            View popupView = getLayoutInflater().inflate(R.layout.pen_popup, null);
            PopupWindow popupWindow = new PopupWindow(
                    popupView,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    true
            );
            popupWindow.setElevation(10);
            popupWindow.showAsDropDown(v, -50, -250);

            popupView.findViewById(R.id.cRed).setOnClickListener(c -> drawingView.setPenColor(Color.RED));
            popupView.findViewById(R.id.cGreen).setOnClickListener(c -> drawingView.setPenColor(Color.GREEN));
            popupView.findViewById(R.id.cBlue).setOnClickListener(c -> drawingView.setPenColor(Color.BLUE));
            popupView.findViewById(R.id.cYellow).setOnClickListener(c -> drawingView.setPenColor(Color.YELLOW));
            popupView.findViewById(R.id.cWhite).setOnClickListener(c -> drawingView.setPenColor(Color.WHITE));

            SeekBar seek = popupView.findViewById(R.id.sizeSeek);
            seek.setProgress((int) drawingView.getPenSize());
            seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar s, int progress, boolean fromUser) {
                    drawingView.setPenSize(progress);
                }

                @Override
                public void onStartTrackingTouch(SeekBar s) {}

                @Override
                public void onStopTrackingTouch(SeekBar s) {}
            });
            return true;
        });
    }

    private void saveDrawing() {

        android.widget.Toast.makeText(this, "Saving...", android.widget.Toast.LENGTH_SHORT).show();

        try {
            Bitmap bmp = drawingView.getBitmap();

            if (bmp == null) {
                android.widget.Toast.makeText(this, "Bitmap NULL ❌", android.widget.Toast.LENGTH_LONG).show();
                return;
            }

            java.io.File folder = new java.io.File(getExternalFilesDir(null), "drawings");
            if (!folder.exists()) folder.mkdirs();

            String fileName = "drawing_" + System.currentTimeMillis() + ".png";
            java.io.File file = new java.io.File(folder, fileName);

            java.io.FileOutputStream out = new java.io.FileOutputStream(file);
            bmp.compress(Bitmap.CompressFormat.PNG, 100, out);
            out.flush();
            out.close();

            android.widget.Toast.makeText(this, "Saved Successfully ✅", android.widget.Toast.LENGTH_LONG).show();

        } catch (Exception e) {
            e.printStackTrace();
            android.widget.Toast.makeText(this, "Save Failed ❌ " + e.getMessage(), android.widget.Toast.LENGTH_LONG).show();
        }
    }


    // ===============================
    // 🎯 IMAGE PREP FOR AI
    // ANY COLOR → BLACK
    // ===============================
    private Bitmap prepareImage(Bitmap src) {
        Bitmap bmp = Bitmap.createBitmap(
                src.getWidth(),
                src.getHeight(),
                Bitmap.Config.ARGB_8888
        );
        Canvas canvas = new Canvas(bmp);
        canvas.drawColor(Color.WHITE);
        Paint p = new Paint();
        p.setColor(Color.BLACK);
        canvas.drawBitmap(src, 0, 0, p);
        return bmp;
    }

    // ===============================
    // 🧠 ML RECOGNITION
    // ===============================
    // ===============================
    // 🧠 ML → SOLVE → DRAW ANSWER
    // ===============================
    private void recognizeText() {
        Bitmap bitmap = drawingView.getBitmap();
        InputImage image = InputImage.fromBitmap(bitmap, 0);
        com.google.mlkit.vision.text.TextRecognizer recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

        recognizer.process(image)
                .addOnSuccessListener(result -> {
                    String detectedText = result.getText();

                    // ⭐ SHOW WHAT AI READ
                    android.widget.Toast.makeText(
                            this,
                            "AI read: " + detectedText,
                            android.widget.Toast.LENGTH_SHORT
                    ).show();

                    // remove spaces & =
                    detectedText = detectedText.replace("=", "");
                    detectedText = detectedText.replaceAll("\\s+", "");

                    // 🔥 if only two digits → assume +
                    if (detectedText.matches("\\d{2}")) {
                        detectedText = detectedText.charAt(0) + "+" + detectedText.charAt(1);
                    }

                    try {
                        String expr = detectedText.replace("×", "*").replace("÷", "/");
                        net.objecthunter.exp4j.Expression expression = new net.objecthunter.exp4j.ExpressionBuilder(expr).build();
                        double resultValue = expression.evaluate();

                        // ⭐ draw result on board
                        drawingView.drawAnswer(String.valueOf(resultValue));
                    } catch (Exception e) {
                        android.widget.Toast.makeText(
                                this,
                                "Can't solve ❌",
                                android.widget.Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .addOnFailureListener(e -> android.widget.Toast.makeText(this, "Failed ❌", android.widget.Toast.LENGTH_SHORT).show());
    }
}