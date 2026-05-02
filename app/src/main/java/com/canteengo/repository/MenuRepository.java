package com.canteengo.repository;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.canteengo.db.AppDatabase;
import com.canteengo.db.MenuItemEntity;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class MenuRepository {
    private final DatabaseReference menuRef;
    private final MutableLiveData<List<MenuItemEntity>> allMenuItems = new MutableLiveData<>();

    public MenuRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        menuRef = db.menuRef();
        
        // Listen for changes in Firebase
        menuRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<MenuItemEntity> items = new ArrayList<>();
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    MenuItemEntity item = postSnapshot.getValue(MenuItemEntity.class);
                    if (item != null) {
                        items.add(item);
                    }
                }
                allMenuItems.setValue(items);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle possible errors
            }
        });
    }

    public LiveData<List<MenuItemEntity>> getAllMenuItems() {
        return allMenuItems;
    }
}
