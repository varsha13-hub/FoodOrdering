package com.canteengo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Check if user is logged in
        boolean isLoggedIn = getIntent().getBooleanExtra("IS_LOGGED_IN", false);

        if (isLoggedIn) {
            // This shows the layout with the Bottom Nav and the Menu
            setContentView(R.layout.activity_main);

            // With Navigation Components, you don't need to manually call
            // getSupportFragmentManager().beginTransaction() anymore!
            // The NavHostFragment handles it automatically based on your nav_graph.
        } else {
            // Show the login screen
            setContentView(R.layout.activity_login);
            setupLoginLogic();
        }
    }
    private void setupLoginLogic() {
        EditText etStudentId = findViewById(R.id.etStudentId);
        Button btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> {
            String id = etStudentId.getText().toString();
            if (!id.isEmpty()) {
                Intent intent = new Intent(MainActivity.this, MainActivity.class);
                intent.putExtra("IS_LOGGED_IN", true);
                intent.putExtra("STUDENT_ID", id);
                startActivity(intent);
                finish(); // This kills the "Login version" of the activity
            }
        });

    }
}