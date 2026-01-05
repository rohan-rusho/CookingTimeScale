package com.pocket.income;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText editTextOriginalTime, editTextPortionSize;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textCookingTimeResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextOriginalTime = findViewById(R.id.editTextOriginalTime);
        editTextPortionSize = findViewById(R.id.editTextPortionSize);
        btnCalculate = findViewById(R.id.btnCalculateCookingTime);
        btnCopy = findViewById(R.id.btnCopyCookingTime);
        btnShare = findViewById(R.id.btnShareCookingTime);
        btnReset = findViewById(R.id.btnResetCookingTime);
        resultCard = findViewById(R.id.resultCardCookingTimeScale);
        textCookingTimeResult = findViewById(R.id.textCookingTimeResult);

        resultCard.setVisibility(View.VISIBLE);
        textCookingTimeResult.setText("Adjusted cooking time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateCookingTime();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateCookingTime() {
        String originalTimeStr = editTextOriginalTime.getText().toString().trim();
        String portionSizeStr = editTextPortionSize.getText().toString().trim();

        if (originalTimeStr.isEmpty() || portionSizeStr.isEmpty()) {
            Toast.makeText(this, "Enter both original time and portion size factor.", Toast.LENGTH_SHORT).show();
            return;
        }

        double originalTime, portionSize;
        try {
            originalTime = Double.parseDouble(originalTimeStr.replaceAll("[^0-9.\\-]", ""));
            portionSize = Double.parseDouble(portionSizeStr.replaceAll("[^0-9.\\-]", ""));
            if (originalTime <= 0 || portionSize <= 0) throw new Exception();
        } catch (Exception e) {
            Toast.makeText(this, "Enter valid numbers (greater than zero).", Toast.LENGTH_SHORT).show();
            return;
        }

        // For scaling, square root adjustment is typically recommended.
        double adjustedTime = originalTime * Math.sqrt(portionSize);

        DecimalFormat df = new DecimalFormat("#.##");
        resultText = "Adjusted cooking time: " + df.format(adjustedTime) + " min";

        textCookingTimeResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("CookingTimeScale Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextOriginalTime.setText("");
        editTextPortionSize.setText("");
        resultText = "";
        textCookingTimeResult.setText("Adjusted cooking time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}