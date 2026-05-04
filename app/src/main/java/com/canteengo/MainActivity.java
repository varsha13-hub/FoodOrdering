package com.canteengo;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.canteengo.databinding.ActivityMainBinding;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivityDebug";
    private ActivityMainBinding binding;
    // Firebase URL for Europe region
    private static final String DB_URL = "https://foodordering-cf2bd-default-rtdb.europe-west1.firebasedatabase.app";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            // Check login status first
            boolean isLoggedIn = getIntent().getBooleanExtra("IS_LOGGED_IN", false);

            if (isLoggedIn) {
                // --- STATE: LOGGED IN (Show Menu) ---
                binding = ActivityMainBinding.inflate(getLayoutInflater());
                setContentView(binding.getRoot());

                setupNavigation();
                checkFirebaseConnection();

            } else {
                // --- STATE: NOT LOGGED IN (Show Login) ---
                setContentView(R.layout.activity_login);
                setupLoginLogic();
            }

        } catch (Exception e) {
            Log.e(TAG, "CRASH IN ONCREATE: " + e.getMessage());
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void setupNavigation() {
        // This only runs if the user IS logged in
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);

        if (navHostFragment != null) {
            NavController navController = navHostFragment.getNavController();
            NavigationUI.setupWithNavController(binding.bottomNavigation, navController);
            Log.d(TAG, "Navigation setup complete.");
        } else {
            Log.e(TAG, "CRITICAL ERROR: nav_host_fragment not found!");
        }
    }

    private void checkFirebaseConnection() {
        DatabaseReference connectedRef = FirebaseDatabase.getInstance(DB_URL).getReference(".info/connected");
        connectedRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                boolean connected = snapshot.getValue(Boolean.class) != null && snapshot.getValue(Boolean.class);
                Log.d(TAG, "Firebase Connection Status: " + (connected ? "ONLINE" : "OFFLINE"));
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Firebase Error: " + error.getMessage());
            }
        });
    }

    private void setupLoginLogic() {
        EditText etStudentId = findViewById(R.id.etStudentId);
        Button btnLogin = findViewById(R.id.btnLogin);

        if (btnLogin != null) {
            btnLogin.setOnClickListener(v -> {
                String id = etStudentId.getText().toString().trim();
                if (!id.isEmpty()) {
                    Intent intent = new Intent(MainActivity.this, MainActivity.class);
                    intent.putExtra("IS_LOGGED_IN", true);
                    intent.putExtra("STUDENT_ID", id);
                    startActivity(intent);
                    finish(); // Closes login version
                } else {
                    Toast.makeText(this, "Please enter your ID", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }
}