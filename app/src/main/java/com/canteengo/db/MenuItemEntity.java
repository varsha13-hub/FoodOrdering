package com.canteengo.db;

/**
 * MenuItem Entity refactored for Firebase.
 * Room annotations removed. Added a no-arg constructor for Firebase.
 */
public class MenuItemEntity {
    public String id;
    public String name;
    public String description;
    public double price;
    public String category;
    public String imageUrl;
    public boolean isAvailable;
    public int counterNumber;
    public boolean isFavorite;

    public MenuItemEntity() {
        // Required for Firebase
    }

    public MenuItemEntity(String id, String name, String description, double price, String category, String imageUrl, boolean isAvailable, int counterNumber) {
        this(id, name, description, price, category, imageUrl, isAvailable, counterNumber, false);
    }

    public MenuItemEntity(String id, String name, String description, double price, String category, String imageUrl, boolean isAvailable, int counterNumber, boolean isFavorite) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.imageUrl = imageUrl;
        this.isAvailable = isAvailable;
        this.counterNumber = counterNumber;
        this.isFavorite = isFavorite;
    }
}
