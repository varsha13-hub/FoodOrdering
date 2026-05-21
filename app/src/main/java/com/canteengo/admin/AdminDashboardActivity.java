package com.canteengo.admin;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.canteengo.MainActivity;
import com.canteengo.R;
import com.canteengo.db.MenuItemEntity;
import com.canteengo.mock.MockMenuData;
import com.canteengo.util.SessionManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class AdminDashboardActivity extends AppCompatActivity {

    private RecyclerView rvDashboardMenu;
    private AdminMenuAdapter menuAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        // Prompt for notification permission on admin launch (Android 13+)
        requestNotificationPermission();

        // Initialize dashboard navigation cards
        findViewById(R.id.cardManageOrders).setOnClickListener(v -> {
            startActivity(new Intent(this, AdminOrdersActivity.class));
        });

        findViewById(R.id.cardManageMenu).setOnClickListener(v -> {
            startActivity(new Intent(this, AdminMenuActivity.class));
        });

        findViewById(R.id.cardAnalytics).setOnClickListener(v -> {
            startActivity(new Intent(this, AdminAnalyticsActivity.class));
        });

        findViewById(R.id.cardProfile).setOnClickListener(v -> {
            startActivity(new Intent(this, com.canteengo.ProfileActivity.class));
        });

        findViewById(R.id.cardLogout).setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            new SessionManager(this).logout();
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // Setup RecyclerView for active menu items in the dashboard
        rvDashboardMenu = findViewById(R.id.rvDashboardMenu);
        rvDashboardMenu.setLayoutManager(new LinearLayoutManager(this));
        menuAdapter = new AdminMenuAdapter(this, new ArrayList<>());
        rvDashboardMenu.setAdapter(menuAdapter);

        fetchMenu();
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }
    }

    private void fetchMenu() {
        FirebaseFirestore.getInstance().collection("menu")
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                        if (error != null || value == null || value.isEmpty()) {
                            Log.e("AdminDashboard", "Listen failed or empty, loading local fallback.");
                            loadLocalFallback();
                            return;
                        }

                        List<MenuItemEntity> items = new ArrayList<>();
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            MenuItemEntity item = doc.toObject(MenuItemEntity.class);
                            if (item != null) {
                                items.add(item);
                            }
                        }
                        menuAdapter.setMenuItems(items);
                    }
                });
    }

    private void loadLocalFallback() {
        List<com.canteengo.model.MenuItem> mockItems = MockMenuData.getMenuItems();
        List<MenuItemEntity> items = new ArrayList<>();
        for (com.canteengo.model.MenuItem item : mockItems) {
            items.add(new MenuItemEntity(
                item.getId(), item.getName(), item.getDescription(),
                item.getPrice(), item.getCategory(), item.getImageUrl(),
                item.isAvailable(), item.getCounterNumber()
            ));
        }
        menuAdapter.setMenuItems(items);
    }
}
