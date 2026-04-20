package com.example.mscalculator;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;

public class MainActivity extends AppCompatActivity {

    private TextView tvDisplay;
    private String input = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvDisplay = findViewById(R.id.tvDisplay);
        GridLayout grid = findViewById(R.id.calculatorGrid);

        // ✍ DRAW BUTTON
        findViewById(R.id.btnDraw).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, DrawActivity.class)));

        // 🖼 HISTORY BUTTON
        findViewById(R.id.btnHistory).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, HistoryActivity.class)));

        for (int i = 0; i < grid.getChildCount(); i++) {
            Button b = (Button) grid.getChildAt(i);

            b.setOnClickListener(v -> {
                animateButton(v);

                String text = b.getText().toString();

                if (text.equals("=")) {
                    calculate();
                }
                else if (text.equals("C")) {
                    input = "";
                    tvDisplay.setText("0");
                }
                else if (text.equals("⌫")) {
                    if (!input.isEmpty()) {
                        input = input.substring(0, input.length() - 1);
                        tvDisplay.setText(input.isEmpty() ? "0" : input);
                    }
                }
                else if (text.equals("✍")) {
                    startActivity(new Intent(MainActivity.this, DrawActivity.class));
                }
                else {
                    input += text;
                    tvDisplay.setText(input);
                }
            });
        }
    }

    private void calculate() {
        try {
            String expr = input.replace("×", "*").replace("÷", "/");
            Expression expression = new ExpressionBuilder(expr).build();
            double result = expression.evaluate();
            input = String.valueOf(result);
            tvDisplay.setText(input);
        } catch (Exception e) {
            tvDisplay.setText("Error");
        }
    }

    private void animateButton(View v) {
        v.animate().scaleX(0.9f).scaleY(0.9f).setDuration(50)
                .withEndAction(() -> v.animate().scaleX(1f).scaleY(1f));
    }
}
