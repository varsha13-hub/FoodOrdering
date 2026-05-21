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

import com.canteengo.admin.AdminDashboardActivity;
import com.canteengo.databinding.ActivityMainBinding;
import com.canteengo.db.AppDatabase;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import android.content.pm.PackageManager;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import android.Manifest;
import android.os.Build;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessaging;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivityDebug";
    private ActivityMainBinding binding;
    // Firebase URL for Europe region
    private static final String DB_URL = "https://foodordering-cf2bd-default-rtdb.europe-west1.firebasedatabase.app";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Prompt for notification permission on app launch (Android 13+)
        requestNotificationPermission();

        try {
            // Check login status first
            boolean isLoggedIn = getIntent().getBooleanExtra("IS_LOGGED_IN", false);
            
            com.canteengo.util.SessionManager sessionManager = new com.canteengo.util.SessionManager(this);
            String savedId = sessionManager.getStudentId();
            String role = sessionManager.getRole();
            
            if (!isLoggedIn && !savedId.equals("anonymous")) {
                isLoggedIn = true;
                getIntent().putExtra("STUDENT_ID", savedId);
            }

            if (isLoggedIn) {
                if ("admin".equals(role)) {
                    startActivity(new Intent(this, AdminDashboardActivity.class));
                    finish();
                    return;
                }

                // --- STATE: LOGGED IN (Show Menu) ---
                binding = ActivityMainBinding.inflate(getLayoutInflater());
                setContentView(binding.getRoot());

                setupNavigation();
                checkFirebaseConnection();
                requestNotificationPermission();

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
            
            // Handle notification intent
            String orderId = getIntent().getStringExtra("ORDER_ID");
            if (orderId != null) {
                Bundle args = new Bundle();
                args.putString("orderId", orderId);
                navController.navigate(R.id.orderStatusFragment, args);
            }
            
            // Handle specific tab open requests
            String openTab = getIntent().getStringExtra("OPEN_TAB");
            if ("orders".equals(openTab)) {
                binding.bottomNavigation.setSelectedItemId(R.id.navigation_orders);
            }
            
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
        EditText etPassword = findViewById(R.id.etPassword);
        EditText etMobile = findViewById(R.id.etMobile);
        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnRegister = findViewById(R.id.btnRegister);

        FirebaseAuth mAuth = FirebaseAuth.getInstance();

        if (btnLogin != null) {
            btnLogin.setOnClickListener(v -> {
                String id = etStudentId.getText().toString().trim();
                String password = etPassword.getText().toString().trim();
                
                if (id.isEmpty() || password.isEmpty()) {
                    Toast.makeText(this, "Please enter ID and Password", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                btnLogin.setEnabled(false);
                btnRegister.setEnabled(false);
                btnLogin.setText("LOGGING IN...");
                
                mAuth.signInWithEmailAndPassword(id + "@canteengo.com", password)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            checkRoleAndProceed(id);
                        } else {
                            Toast.makeText(MainActivity.this, "Login failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                            resetButtons(btnLogin, btnRegister);
                        }
                    });
            });
        }

        if (btnRegister != null) {
            btnRegister.setOnClickListener(v -> {
                String id = etStudentId.getText().toString().trim();
                String password = etPassword.getText().toString().trim();
                String mobile = etMobile != null ? etMobile.getText().toString().trim() : "";
                
                if (id.isEmpty() || password.isEmpty() || mobile.isEmpty()) {
                    Toast.makeText(this, "Please enter ID, Password, and Mobile Number", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                if (password.length() < 6) {
                    Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                btnLogin.setEnabled(false);
                btnRegister.setEnabled(false);
                btnRegister.setText("REGISTERING...");
                
                mAuth.createUserWithEmailAndPassword(id + "@canteengo.com", password)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            String role = id.toLowerCase().startsWith("admin") ? "admin" : "student";
                            Map<String, Object> userData = new HashMap<>();
                            userData.put("role", role);
                            userData.put("mobile", mobile);
                            
                            FirebaseFirestore.getInstance().collection("users").document(id)
                                .set(userData)
                                .addOnSuccessListener(aVoid -> checkRoleAndProceed(id))
                                .addOnFailureListener(e -> {
                                    Toast.makeText(MainActivity.this, "Failed to save user data", Toast.LENGTH_SHORT).show();
                                    resetButtons(btnLogin, btnRegister);
                                });
                        } else {
                            Toast.makeText(MainActivity.this, "Registration failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                            resetButtons(btnLogin, btnRegister);
                        }
                    });
            });
        }
    }
    
    private void checkRoleAndProceed(String id) {
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
            String token = task.isSuccessful() ? task.getResult() : null;
            if (token != null) {
                FirebaseFirestore.getInstance().collection("users").document(id)
                    .update("fcmToken", token);
            }
        });

        FirebaseFirestore.getInstance().collection("users").document(id).get()
            .addOnSuccessListener(documentSnapshot -> {
                String role = "student";
                if (id.toLowerCase().startsWith("admin")) {
                    role = "admin";
                } else if (documentSnapshot.exists() && documentSnapshot.contains("role")) {
                    role = documentSnapshot.getString("role");
                }
                proceedToMainApp(id, role);
            })
            .addOnFailureListener(e -> {
                String role = id.toLowerCase().startsWith("admin") ? "admin" : "student";
                proceedToMainApp(id, role);
            });
    }

    private void resetButtons(Button btnLogin, Button btnRegister) {
        btnLogin.setEnabled(true);
        btnLogin.setText("LOGIN");
        btnRegister.setEnabled(true);
        btnRegister.setText("REGISTER");
    }

    private void proceedToMainApp(String id, String role) {
        com.canteengo.util.SessionManager sessionManager = new com.canteengo.util.SessionManager(this);
        sessionManager.saveStudentId(id);
        sessionManager.saveRole(role);

        if ("admin".equals(role)) {
            startActivity(new Intent(this, AdminDashboardActivity.class));
            finish();
            return;
        }

        Intent intent = new Intent(MainActivity.this, MainActivity.class);
        intent.putExtra("IS_LOGGED_IN", true);
        intent.putExtra("STUDENT_ID", id);
        startActivity(intent);
        finish(); // Closes login version
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }
    }
}