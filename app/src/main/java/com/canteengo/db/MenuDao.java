package com.canteengo.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import java.util.List;

@Dao
public interface MenuDao {
    @Query("SELECT * FROM menu_items")
    LiveData<List<MenuItemEntity>> getAllMenuItems();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<MenuItemEntity> items);

    @Query("DELETE FROM menu_items")
    void deleteAll();

    @Query("SELECT * FROM menu_items WHERE isFavorite = 1")
    LiveData<List<MenuItemEntity>> getFavoriteMenuItems();

    @Query("UPDATE menu_items SET isFavorite = :isFavorite WHERE id = :id")
    void updateFavoriteStatus(String id, boolean isFavorite);
}