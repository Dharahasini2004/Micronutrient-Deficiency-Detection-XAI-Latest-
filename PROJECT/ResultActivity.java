package com.example.rose;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ResultActivity extends AppCompatActivity {

    private static final String TAG = "ResultActivity_DEBUG"; // Added for debugging

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        // Dynamic Text Views (Data from Server)
        TextView tvCondition = findViewById(R.id.tvCondition);
        TextView tvSeverity = findViewById(R.id.tvSeverity);
        TextView tvSoil = findViewById(R.id.tvSoil);
        TextView tvReason = findViewById(R.id.tvReason);
        TextView tvAction = findViewById(R.id.tvAction);
        Button btnHome = findViewById(R.id.btnHome);

        // Static Label Text Views (To translate them)
        TextView titleMain = findViewById(R.id.titleMain);
        TextView labelCondition = findViewById(R.id.labelCondition);
        TextView labelSeverity = findViewById(R.id.labelSeverity);
        TextView labelSoil = findViewById(R.id.labelSoil);
        TextView labelReason = findViewById(R.id.labelReason);
        TextView labelAction = findViewById(R.id.labelAction);

        // 1. Get ALL data from Intent
        String condition = getIntent().getStringExtra("CONDITION");
        String severity = getIntent().getStringExtra("SEVERITY");
        String reason = getIntent().getStringExtra("REASON");
        String action = getIntent().getStringExtra("ACTION");
        String soil = getIntent().getStringExtra("SOIL_TYPE");

        // 🟢 Get the Language Choice
        // 🚨 FIXED: The key must be "USER_LANGUAGE" to match what CameraActivity sent!
        String language = getIntent().getStringExtra("USER_LANGUAGE");
        if (language == null) {
            language = "en"; // Safety fallback
        }

        // --- DEBUG LOGS (View these in Android Studio Logcat) ---
        Log.d(TAG, "onCreate: Received Language = " + language);
        Log.d(TAG, "onCreate: Received Condition = " + condition);
        Log.d(TAG, "onCreate: Received Reason = " + reason);

        // 2. Display the Server Data
        tvCondition.setText(condition != null ? condition : "Analyzing...");
        tvSeverity.setText(severity != null ? severity : "check server");
        tvSoil.setText(soil != null ? soil : "Unknown Soil");
        tvReason.setText(reason != null ? reason : "No details available.");
        tvAction.setText(action != null ? action : "Contact an expert.");

        // 3. 🟢 TRANSLATE TITLES IF TELUGU IS SELECTED
        if ("te".equals(language) || "telugu".equalsIgnoreCase(language)) {
            Log.d(TAG, "onCreate: Language is Telugu. Translating static UI labels.");

            if (titleMain != null) titleMain.setText("అగ్రోనమీ రిపోర్ట్ కార్డ్");
            if (labelCondition != null) labelCondition.setText("సమస్య (Condition):");
            if (labelSeverity != null) labelSeverity.setText("తీవ్రత స్థాయి (Severity Level):");
            if (labelSoil != null) labelSoil.setText("నేల రకం (Soil Context):");
            if (labelReason != null) labelReason.setText("కారణాలు (Why this happens):");
            if (labelAction != null) labelAction.setText("సిఫార్సు చేయబడిన చర్య (Recommended Action):");
            if (btnHome != null) btnHome.setText("పూర్తయింది (Finish Diagnosis)");

            // Also translate the local soil type string based on your Radio Buttons
            if (soil != null) {
                if (soil.contains("Sandy")) tvSoil.setText("ఇసుక నేల (Sandy Soil)");
                else if (soil.contains("Clay")) tvSoil.setText("బంకమట్టి నేల (Clay Soil)");
                else if (soil.contains("Loamy")) tvSoil.setText("లోమీ నేల (Loamy Soil)");
                else tvSoil.setText("ఇతర నేల (Other Soil)");
            }
        } else {
            Log.d(TAG, "onCreate: Language is English. Displaying default UI.");
        }

        // Return Home
        btnHome.setOnClickListener(v -> {
            // Note: Make sure "MainActivity.class" is actually your first screen!
            // If LanguageActivity is your first screen, change MainActivity.class to LanguageActivity.class here.
            Intent intent = new Intent(ResultActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }
}