package com.canteengo.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.canteengo.db.MenuItemEntity;
import com.canteengo.repository.MenuRepository;
import java.util.List;

public class MenuViewModel extends AndroidViewModel {
    private final MenuRepository repository;
    private final LiveData<List<MenuItemEntity>> allMenuItems;

    public MenuViewModel(@NonNull Application application) {
        super(application);
        repository = new MenuRepository(application);
        allMenuItems = repository.getAllMenuItems();
    }

    public LiveData<List<MenuItemEntity>> getAllMenuItems() {
        return allMenuItems;
    }

    public LiveData<List<MenuItemEntity>> getFavoriteMenuItems() {
        return repository.getFavoriteMenuItems();
    }

    public void toggleFavorite(MenuItemEntity item) {
        repository.updateFavoriteStatus(item.id, !item.isFavorite);
    }
}