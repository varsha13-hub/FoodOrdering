package com.canteengo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        TextView tvProfileId = findViewById(R.id.tvProfileId);
        Button btnLogout = findViewById(R.id.btnLogout);

        // 1. Get the alphanumeric ID sent from MainActivity
        String studentId = getIntent().getStringExtra("STUDENT_ID");

        if (studentId != null) {
            tvProfileId.setText("Student ID: " + studentId);
        }

        // 2. Track Orders Button Logic
        Button btnTrackOrders = findViewById(R.id.btnTrackOrders);
        btnTrackOrders.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
            intent.putExtra("IS_LOGGED_IN", true);
            intent.putExtra("OPEN_TAB", "orders"); // We'll handle this in MainActivity
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        // 3. Logout Button Logic
        btnLogout.setOnClickListener(v -> {
            com.canteengo.util.SessionManager sessionManager = new com.canteengo.util.SessionManager(ProfileActivity.this);
            sessionManager.logout();
            
            Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
            // This clears the navigation stack so they can't go back
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}