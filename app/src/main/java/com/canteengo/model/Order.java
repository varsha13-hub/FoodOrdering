package com.canteengo.model;

import java.io.Serializable;
import java.util.List;

public class Order implements Serializable {
    private String orderId;
    private String tokenNumber;
    private List<CartItem> items;
    private double totalPrice;
    private OrderStatus status;
    private long timestamp;

    public Order(String orderId, String tokenNumber, List<CartItem> items, double totalPrice, OrderStatus status, long timestamp) {
        this.orderId = orderId;
        this.tokenNumber = tokenNumber;
        this.items = items;
        this.totalPrice = totalPrice;
        this.status = status;
        this.timestamp = timestamp;
    }

    public String getOrderId() { return orderId; }
    public String getTokenNumber() { return tokenNumber; }
    public List<CartItem> getItems() { return items; }
    public double getTotalPrice() { return totalPrice; }
    public OrderStatus getStatus() { return status; }
    public long getTimestamp() { return timestamp; }
    public void setStatus(OrderStatus status) { this.status = status; }
}