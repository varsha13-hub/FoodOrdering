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
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class MenuRepository {
    private static final String TAG = "MenuRepository";
    private final CollectionReference menuRef;
    private final MutableLiveData<List<MenuItemEntity>> allMenuItems = new MutableLiveData<>();

    public MenuRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        menuRef = db.menuRef();
        
        Log.d(TAG, "Connecting to Firestore at: " + menuRef.getPath());

        // Force an update of the database with the latest mock data (including fixes and new items)
        seedDatabase();

        menuRef.addSnapshotListener(new EventListener<QuerySnapshot>() {
            @Override
            public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                if (error != null) {
                    Log.e(TAG, "Firestore Read Error: " + error.getMessage());
                    loadMockDataFallback();
                    return;
                }

                List<MenuItemEntity> items = new ArrayList<>();
                if (value != null && !value.isEmpty()) {
                    for (DocumentSnapshot doc : value.getDocuments()) {
                        MenuItemEntity item = doc.toObject(MenuItemEntity.class);
                        if (item != null) {
                            items.add(item);
                        }
                    }
                    Log.d(TAG, "Loaded " + items.size() + " items from Firestore");
                    allMenuItems.setValue(items);
                } else {
                    Log.d(TAG, "Firestore returned empty menu, loading mock data fallback...");
                    loadMockDataFallback();
                }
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
        Log.d(TAG, "Syncing " + mockItems.size() + " items to Firestore...");

        for (MenuItem item : mockItems) {
            MenuItemEntity entity = new MenuItemEntity(
                item.getId(), item.getName(), item.getDescription(),
                item.getPrice(), item.getCategory(), item.getImageUrl(),
                item.isAvailable(), item.getCounterNumber()
            );

            // Using .set() will overwrite existing items with the same ID, 
            // ensuring image URL fixes and new fields are applied.
            // Note: This seeding might overwrite user favorites if isFavorite is not preserved.
            // In a real app, you'd check if it exists first or use update().
            menuRef.document(entity.id).get().addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    Boolean fav = documentSnapshot.getBoolean("isFavorite");
                    if (fav != null) {
                        entity.isFavorite = fav;
                    }
                }
                menuRef.document(entity.id).set(entity);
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
        menuRef.document(id).update("isFavorite", isFavorite)
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Favorite status updated"))
                .addOnFailureListener(e -> Log.e(TAG, "Error updating favorite status", e));
    }
}
