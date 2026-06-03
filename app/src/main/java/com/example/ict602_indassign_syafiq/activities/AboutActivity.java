package com.example.ict602_indassign_syafiq.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.ict602_indassign_syafiq.R;

public class AboutActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        TextView tvGithubLinkClickable = findViewById(R.id.tvGithubLinkClickable);

        // Deploy Implicit Web routing intent engine
        tvGithubLinkClickable.setOnClickListener(v -> {
            String trackingUrl = "https://github.com/2025180827-stud/ICT602_IndAssign_Syafiq.git";

            try {
                Intent webBrowserIntent = new Intent(Intent.ACTION_VIEW);
                webBrowserIntent.setData(Uri.parse(trackingUrl));
                startActivity(webBrowserIntent);
            } catch (Exception e) {
                Toast.makeText(this, "Unable to find an operational browser application.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
