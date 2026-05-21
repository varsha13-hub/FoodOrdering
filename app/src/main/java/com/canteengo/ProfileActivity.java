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

        TextView tvProfileTitle = findViewById(R.id.tvProfileTitle);
        TextView tvProfileId = findViewById(R.id.tvProfileId);
        TextView tvProfileStatus = findViewById(R.id.tvProfileStatus);
        TextView tvProfilePhone = findViewById(R.id.tvProfilePhone);
        Button btnLogout = findViewById(R.id.btnLogout);
        Button btnTrackOrders = findViewById(R.id.btnTrackOrders);

        // Get info from session
        com.canteengo.util.SessionManager sessionManager = new com.canteengo.util.SessionManager(this);
        String studentId = sessionManager.getStudentId();
        String role = sessionManager.getRole();

        if ("admin".equals(role)) {
            tvProfileTitle.setText("Admin Profile");
            tvProfileId.setText("Admin ID: " + studentId);
            tvProfileStatus.setText("Status: Active Administrator");
            tvProfilePhone.setText("Support: admin@canteengo.com");
            btnTrackOrders.setText("GO TO DASHBOARD");
            btnTrackOrders.setOnClickListener(v -> {
                Intent intent = new Intent(ProfileActivity.this, com.canteengo.admin.AdminDashboardActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            });
        } else {
            if (studentId != null) {
                tvProfileId.setText("Student ID: " + studentId);
            }
            btnTrackOrders.setText("TRACK MY ORDERS");
            btnTrackOrders.setOnClickListener(v -> {
                Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
                intent.putExtra("IS_LOGGED_IN", true);
                intent.putExtra("OPEN_TAB", "orders"); // We'll handle this in MainActivity
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            });
        }

        // Logout Button Logic
        btnLogout.setOnClickListener(v -> {
            sessionManager.logout();
            
            Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
            // This clears the navigation stack so they can't go back
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}