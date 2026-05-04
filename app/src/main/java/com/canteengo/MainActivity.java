package com.canteengo;

import android.os.Bundle;
import android.util.Log;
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
    // Updated to the correct Europe region URL
    private static final String DB_URL = "https://foodordering-cf2bd-default-rtdb.europe-west1.firebasedatabase.app";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            binding = ActivityMainBinding.inflate(getLayoutInflater());
            setContentView(binding.getRoot());

            Log.d(TAG, "Binding successful, setting up navigation...");

            // Navigation Setup
            NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                    .findFragmentById(R.id.nav_host_fragment);

            if (navHostFragment != null) {
                NavController navController = navHostFragment.getNavController();
                NavigationUI.setupWithNavController(binding.bottomNavigation, navController);
                Log.d(TAG, "Navigation setup complete.");
            } else {
                Log.e(TAG, "CRITICAL ERROR: nav_host_fragment not found in layout!");
            }

            // --- FIREBASE CONNECTION CHECK ---
            DatabaseReference connectedRef = FirebaseDatabase.getInstance(DB_URL).getReference(".info/connected");
            connectedRef.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    boolean connected = snapshot.getValue(Boolean.class) != null && snapshot.getValue(Boolean.class);
                    Log.d(TAG, "Firebase Connection Status: " + (connected ? "ONLINE" : "OFFLINE"));
                }
                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e(TAG, "Firebase Cancelled: " + error.getMessage());
                }
            });

        } catch (Exception e) {
            Log.e(TAG, "CRASH IN ONCREATE: " + e.getMessage());
            e.printStackTrace();
            Toast.makeText(this, "App crashed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}
