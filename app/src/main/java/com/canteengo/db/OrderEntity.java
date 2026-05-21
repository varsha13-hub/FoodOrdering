package com.canteengo.db;

import java.util.List;

/**
 * Order Entity refactored for Firebase Firestore.
 */
public class OrderEntity {
    public String orderId;
    public String tokenNumber;
    public double totalAmount;
    public String status;
    public long timestamp;
    public String studentId;
    public List<CartItemEntity> items;

    public OrderEntity() {
        // Required for Firestore
    }

    public OrderEntity(String orderId, String tokenNumber, double totalAmount, String status, long timestamp, String studentId, List<CartItemEntity> items) {
        this.orderId = orderId;
        this.tokenNumber = tokenNumber;
        this.totalAmount = totalAmount;
        this.status = status;
        this.timestamp = timestamp;
        this.studentId = studentId;
        this.items = items;
    }
}
