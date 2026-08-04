package com.example.rose;

import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class LanguageActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_language);

        Button btnEnglish = findViewById(R.id.btnEnglish);
        Button btnTelugu = findViewById(R.id.btnTelugu);

        // This passes "en" or "te" to the setLocale method below
        btnEnglish.setOnClickListener(v -> setLocale("en"));
        btnTelugu.setOnClickListener(v -> setLocale("te"));
    }

    private void setLocale(String lang) {
        // 1. Update the Locale for the entire App Context
        Locale myLocale = new Locale(lang);
        Resources res = getResources();
        DisplayMetrics dm = res.getDisplayMetrics();
        Configuration conf = res.getConfiguration();
        conf.setLocale(myLocale);

        // This line ensures the language change persists across different screens
        res.updateConfiguration(conf, dm);
        getBaseContext().getResources().updateConfiguration(conf, dm);

        // 2. Feedback to the user
        String message = lang.equals("te") ? "తెలుగు ఎంచుకోబడింది" : "Language Selected";
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();

        // 3. Move to QuestionActivity
        Intent intent = new Intent(LanguageActivity.this, QuestionActivity.class);

        // 🚨 THE FIX: Pack the dynamic 'lang' variable, NOT the hardcoded "te"!
        intent.putExtra("USER_LANGUAGE", lang);

        startActivity(intent);

        // 4. Finish this activity
        finish();
    }
}