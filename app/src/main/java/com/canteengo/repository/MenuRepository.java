package com.canteengo.repository;

import android.app.Application;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import com.canteengo.db.AppDatabase;
import com.canteengo.db.MenuItemEntity;
import com.canteengo.mock.MockMenuData;
import com.canteengo.model.MenuItem;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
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
        
        Log.d(TAG, "Connecting to RTDB at: menu");

        // Force an update of the database with the latest mock data
        seedDatabase();

        menuRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<MenuItemEntity> items = new ArrayList<>();
                if (snapshot.exists()) {
                    for (DataSnapshot doc : snapshot.getChildren()) {
                        MenuItemEntity item = doc.getValue(MenuItemEntity.class);
                        if (item != null) {
                            items.add(item);
                        }
                    }
                    Log.d(TAG, "Loaded " + items.size() + " items from RTDB");
                    allMenuItems.setValue(items);
                } else {
                    Log.d(TAG, "RTDB returned empty menu, loading mock data fallback...");
                    loadMockDataFallback();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "RTDB Read Error: " + error.getMessage());
                loadMockDataFallback();
            }
        });
    }

    private void loadMockDataFallback() {
        List<MenuItem> mockItems = MockMenuData.getMenuItems();
        List<MenuItemEntity> entities = new ArrayList<>();
        for (MenuItem item : mockItems) {
            entities.add(new MenuItemEntity(
                item.getId(), item.getName(), item.getDescription(),
                item.getPrice(), item.getCategory(), item.getImageUrl(),
                item.isAvailable(), item.getCounterNumber()
            ));
        }
        allMenuItems.setValue(entities);
    }

    private void seedDatabase() {
        List<MenuItem> mockItems = MockMenuData.getMenuItems();
        Log.d(TAG, "Syncing " + mockItems.size() + " items to RTDB...");

        for (MenuItem item : mockItems) {
            MenuItemEntity entity = new MenuItemEntity(
                item.getId(), item.getName(), item.getDescription(),
                item.getPrice(), item.getCategory(), item.getImageUrl(),
                item.isAvailable(), item.getCounterNumber()
            );

            menuRef.child(entity.id).get().addOnSuccessListener(dataSnapshot -> {
                if (dataSnapshot.exists()) {
                    Boolean fav = dataSnapshot.child("isFavorite").getValue(Boolean.class);
                    if (fav != null) {
                        entity.isFavorite = fav;
                    }
                }
                menuRef.child(entity.id).setValue(entity);
            });
        }
    }

    public LiveData<List<MenuItemEntity>> getAllMenuItems() {
        return allMenuItems;
    }

    public LiveData<List<MenuItemEntity>> getFavoriteMenuItems() {
        return Transformations.map(allMenuItems, items -> {
            List<MenuItemEntity> favorites = new ArrayList<>();
            for (MenuItemEntity item : items) {
                if (item.isFavorite) {
                    favorites.add(item);
                }
            }
            return favorites;
        });
    }

    public void updateFavoriteStatus(String id, boolean isFavorite) {
        menuRef.child(id).child("isFavorite").setValue(isFavorite)
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Favorite status updated"))
                .addOnFailureListener(e -> Log.e(TAG, "Error updating favorite status", e));
    }
}
