package com.example.rose;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Wait for 3 seconds, then open LanguageActivity
        new Handler().postDelayed(() -> {
            Intent intent = new Intent(SplashActivity.this, LanguageActivity.class);
            startActivity(intent);
            finish(); // Close splash so user can't go back to it
        }, 3000);
    }
}