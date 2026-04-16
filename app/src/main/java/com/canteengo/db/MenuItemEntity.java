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
    public String imageUrl;
    public boolean isAvailable;
    public int counterNumber;

    public MenuItemEntity(@NonNull String id, String name, String description, double price, String category, String imageUrl, boolean isAvailable, int counterNumber) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.imageUrl = imageUrl;
        this.isAvailable = isAvailable;
        this.counterNumber = counterNumber;
    }
}