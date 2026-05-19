package com.canteengo.db;

/**
 * Order Entity refactored for Firebase.
 */
public class OrderEntity {
    public String orderId;
    public String tokenNumber;
    public double totalPrice;
    public String status;
    public long timestamp;
    public String itemsJson;

    public OrderEntity() {
        // Required for Firebase
    }

    public OrderEntity(String orderId, String tokenNumber, double totalPrice, String status, long timestamp, String itemsJson) {
        this.orderId = orderId;
        this.tokenNumber = tokenNumber;
        this.totalPrice = totalPrice;
        this.status = status;
        this.timestamp = timestamp;
        this.itemsJson = itemsJson;
    }
}
