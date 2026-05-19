package com.canteengo.model;

import java.io.Serializable;

public class MenuItem implements Serializable {
    private String id;
    private String name;
    private String description;
    private double price;
    private String category;
    private int imageResId;
    private boolean isAvailable;
    private int counterNumber;

    public MenuItem(String id, String name, String description, double price, String category, int imageResId, boolean isAvailable, int counterNumber) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.imageResId = imageResId;
        this.isAvailable = isAvailable;
        this.counterNumber = counterNumber;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public double getPrice() { return price; }
    public String getCategory() { return category; }
    public int getImageResId() { return imageResId; }
    public boolean isAvailable() { return isAvailable; }
    public int getCounterNumber() { return counterNumber; }
}