package com.canteengo.db;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "orders")
public class OrderEntity {
    @PrimaryKey
    @NonNull
    public String orderId;
    public String tokenNumber;
    public double totalPrice;
    public String status;
    public long timestamp;
    public String itemsJson; // Simplified for MVP: Store items as JSON string

    public OrderEntity(@NonNull String orderId, String tokenNumber, double totalPrice, String status, long timestamp, String itemsJson) {
        this.orderId = orderId;
        this.tokenNumber = tokenNumber;
        this.totalPrice = totalPrice;
        this.status = status;
        this.timestamp = timestamp;
        this.itemsJson = itemsJson;
    }
}