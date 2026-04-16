package com.canteengo.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.canteengo.db.AppDatabase;
import com.canteengo.db.MenuDao;
import com.canteengo.db.MenuItemEntity;
import com.canteengo.mock.MockMenuData;
import com.canteengo.model.MenuItem;
import java.util.ArrayList;
import java.util.List;

public class MenuRepository {
    private final MenuDao menuDao;
    private final LiveData<List<MenuItemEntity>> allMenuItems;

    public MenuRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        menuDao = db.menuDao();
        allMenuItems = menuDao.getAllMenuItems();
        
        // Populate mock data if empty
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<MenuItem> mockItems = MockMenuData.getMenuItems();
            List<MenuItemEntity> entities = new ArrayList<>();
            for (MenuItem item : mockItems) {
                entities.add(new MenuItemEntity(
                    item.getId(), 
                    item.getName(), 
                    item.getDescription(), 
                    item.getPrice(), 
                    item.getCategory(), 
                    item.getImageUrl(), 
                    item.isAvailable(),
                    item.getCounterNumber()
                ));
            }
            menuDao.insertAll(entities);
        });
    }

    public LiveData<List<MenuItemEntity>> getAllMenuItems() {
        return allMenuItems;
    }
}