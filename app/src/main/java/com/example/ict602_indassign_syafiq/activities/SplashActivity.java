package com.example.ict602_indassign_syafiq.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;

import com.example.ict602_indassign_syafiq.R;

public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        // Core Delay Implementation: Capped exactly at 3000ms
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent mainDashboardIntent = new Intent(SplashActivity.this,
                    MainActivity.class);
            startActivity(mainDashboardIntent);
            finish(); // Destroys entry stack loop permanently
        }, 3000);
    }
}
