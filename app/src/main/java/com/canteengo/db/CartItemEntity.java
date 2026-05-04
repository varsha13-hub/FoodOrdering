package com.canteengo.db;

/**
 * CartItem Entity refactored for Firebase.
 */
public class CartItemEntity {
    public int id;
    public String menuItemId;
    public String name;
    public double price;
    public int quantity;
    public String imageUrl;

    public CartItemEntity() {
        // Required for Firebase
    }

    public CartItemEntity(String menuItemId, String name, double price, int quantity, String imageUrl) {
        this.menuItemId = menuItemId;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.imageUrl = imageUrl;
    }
}
