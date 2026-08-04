package com.example.rose;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class QuestionActivity extends AppCompatActivity {

    private RadioGroup rgSoil;
    private String selectedSoil = "";
    private String passedLanguage = "en"; // Default safety backup

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_question);

        // 🚨 STEP A: Catch the language from LanguageActivity the moment this screen opens
        if (getIntent().hasExtra("USER_LANGUAGE")) {
            passedLanguage = getIntent().getStringExtra("USER_LANGUAGE");
        }

        // Linking XML components
        rgSoil = findViewById(R.id.rgSoilType);
        Button btnNext = findViewById(R.id.btnNextToCamera);

        btnNext.setOnClickListener(v -> {
            // Get the ID of the selected Radio Button
            int selectedId = rgSoil.getCheckedRadioButtonId();

            if (selectedId == -1) {
                // If nothing is selected, show a warning
                Toast.makeText(this, "Please select a soil type", Toast.LENGTH_SHORT).show();
            } else {
                // Get the text of the selected button (Sandy, Clay, Loamy, or Other)
                RadioButton rb = findViewById(selectedId);
                selectedSoil = rb.getText().toString();

                // 🚨 STEP B: Prepare to move to Camera Screen
                Intent intent = new Intent(QuestionActivity.this, CameraActivity.class);

                // PACK BOTH SUITCASES!
                intent.putExtra("USER_LANGUAGE", passedLanguage); // Pass the language forward again
                intent.putExtra("SOIL_TYPE", selectedSoil);       // Pass the EXACT soil they clicked

                // Start the Camera Activity (Only called ONCE!)
                startActivity(intent);
            }
        });
    }
}