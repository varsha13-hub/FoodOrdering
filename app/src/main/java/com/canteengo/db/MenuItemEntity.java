package com.canteengo.db;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "menu_items")
public class MenuItemEntity {
    @PrimaryKey
    @NonNull
    public String id;
    public String name;
    public String description;
    public double price;
    public String category;
    public int imageResId;
    public boolean isAvailable;
    public int counterNumber;
    public boolean isFavorite = false;

    public MenuItemEntity(@NonNull String id, String name, String description, double price, String category, int imageResId, boolean isAvailable, int counterNumber, boolean isFavorite) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.imageResId = imageResId;
        this.isAvailable = isAvailable;
        this.counterNumber = counterNumber;
        this.isFavorite = isFavorite;
    }
}