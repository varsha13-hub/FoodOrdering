package com.canteengo.repository;

import android.app.Application;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.canteengo.db.AppDatabase;
import com.canteengo.db.MenuItemEntity;
import com.canteengo.mock.MockMenuData;
import com.canteengo.model.MenuItem;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class MenuRepository {
    private static final String TAG = "MenuRepository";
    private final DatabaseReference menuRef;
    private final MutableLiveData<List<MenuItemEntity>> allMenuItems = new MutableLiveData<>();

    public MenuRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        menuRef = db.menuRef();
        
        Log.d(TAG, "Connecting to Firebase at: " + menuRef.toString());

        // Force an update of the database with the latest mock data (including fixes and new items)
        seedDatabase();

        menuRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<MenuItemEntity> items = new ArrayList<>();
                if (snapshot.exists()) {
                    for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                        MenuItemEntity item = postSnapshot.getValue(MenuItemEntity.class);
                        if (item != null) {
                            items.add(item);
                        }
                    }
                    Log.d(TAG, "Loaded " + items.size() + " items from Firebase");
                }
                allMenuItems.setValue(items);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Firebase Read Error: " + error.getMessage());
            }
        });
    }

    private void seedDatabase() {
        List<MenuItem> mockItems = MockMenuData.getMenuItems();
        Log.d(TAG, "Syncing " + mockItems.size() + " items to Firebase...");

        for (MenuItem item : mockItems) {
            MenuItemEntity entity = new MenuItemEntity(
                item.getId(), item.getName(), item.getDescription(),
                item.getPrice(), item.getCategory(), item.getImageUrl(),
                item.isAvailable(), item.getCounterNumber()
            );

            // Using .setValue() will overwrite existing items with the same ID, 
            // ensuring image URL fixes and new fields are applied.
            menuRef.child(entity.id).setValue(entity);
        }
    }

    public LiveData<List<MenuItemEntity>> getAllMenuItems() {
        return allMenuItems;
    }
}
