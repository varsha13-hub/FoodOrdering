package com.canteengo.admin;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.canteengo.R;
import com.canteengo.db.AppDatabase;
import com.canteengo.db.MenuItemEntity;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class AdminMenuActivity extends AppCompatActivity {

    private RecyclerView rvAdminMenu;
    private AdminMenuAdapter adapter;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_menu);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        rvAdminMenu = findViewById(R.id.rvAdminMenu);
        progressBar = findViewById(R.id.progressBar);
        FloatingActionButton fabAddMenuItem = findViewById(R.id.fabAddMenuItem);

        rvAdminMenu.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminMenuAdapter(this, new ArrayList<>());
        rvAdminMenu.setAdapter(adapter);

        fabAddMenuItem.setOnClickListener(v -> {
            startActivity(new Intent(this, AddEditMenuItemActivity.class));
        });

        fetchMenu();
    }

    private void fetchMenu() {
        AppDatabase.getDatabase(this).menuRef()
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        progressBar.setVisibility(View.GONE);
                        if (!snapshot.exists()) {
                            Log.e("AdminMenu", "Listen failed or empty, loading local fallback.");
                            loadLocalFallback();
                            return;
                        }

                        List<MenuItemEntity> items = new ArrayList<>();
                        for (DataSnapshot doc : snapshot.getChildren()) {
                            MenuItemEntity item = doc.getValue(MenuItemEntity.class);
                            if (item != null) {
                                items.add(item);
                            }
                        }
                        adapter.setMenuItems(items);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        progressBar.setVisibility(View.GONE);
                        Log.e("AdminMenu", "Database error: " + error.getMessage());
                        loadLocalFallback();
                    }
                });
    }

    private void loadLocalFallback() {
        List<com.canteengo.model.MenuItem> mockItems = com.canteengo.mock.MockMenuData.getMenuItems();
        List<MenuItemEntity> items = new ArrayList<>();
        for (com.canteengo.model.MenuItem item : mockItems) {
            items.add(new MenuItemEntity(
                item.getId(), item.getName(), item.getDescription(),
                item.getPrice(), item.getCategory(), item.getImageUrl(),
                item.isAvailable(), item.getCounterNumber()
            ));
        }
        adapter.setMenuItems(items);
    }

}
