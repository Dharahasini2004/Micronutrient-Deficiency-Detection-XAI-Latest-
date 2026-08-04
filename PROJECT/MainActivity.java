package com.example.rose;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    // Default language is English
    private String selectedLanguage = "en";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // --- 1. SETUP LANGUAGE BUTTONS ---
        Button btnEnglish = findViewById(R.id.btnEnglish);
        Button btnTelugu = findViewById(R.id.btnTelugu);

        // Set initial colors (English is active by default)
        btnEnglish.setBackgroundColor(Color.parseColor("#4CAF50")); // Green
        btnTelugu.setBackgroundColor(Color.GRAY);

        btnEnglish.setOnClickListener(v -> {
            selectedLanguage = "en";
            Toast.makeText(MainActivity.this, "Language: English", Toast.LENGTH_SHORT).show();
            // Visual feedback
            btnEnglish.setBackgroundColor(Color.parseColor("#4CAF50")); // Green
            btnTelugu.setBackgroundColor(Color.GRAY);
        });

        btnTelugu.setOnClickListener(v -> {
            selectedLanguage = "te";
            Toast.makeText(MainActivity.this, "Language: Telugu", Toast.LENGTH_SHORT).show();
            // Visual feedback
            btnTelugu.setBackgroundColor(Color.parseColor("#4CAF50")); // Green
            btnEnglish.setBackgroundColor(Color.GRAY);
        });

        // --- 2. SETUP SOIL BUTTONS ---
        Button btnRed = findViewById(R.id.btnRedSoil);
        Button btnBlack = findViewById(R.id.btnBlackSoil);
        Button btnLoamy = findViewById(R.id.btnLoamySoil);

        btnRed.setOnClickListener(v -> openCameraScreen("Red Soil"));
        btnBlack.setOnClickListener(v -> openCameraScreen("Black Soil"));
        btnLoamy.setOnClickListener(v -> openCameraScreen("Loamy Soil"));
    }

    private void openCameraScreen(String soilType) {
        Intent intent = new Intent(MainActivity.this, CameraActivity.class);

        // Pass the Soil Type
        intent.putExtra("SOIL_TYPE", soilType);

        // 🚨 CRITICAL: Pass the Selected Language forward!
        intent.putExtra("LANGUAGE", selectedLanguage);

        startActivity(intent);
    }
}