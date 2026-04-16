package com.canteengo.mock;

import com.canteengo.model.MenuItem;
import java.util.ArrayList;
import java.util.List;

public class MockMenuData {
    public static List<MenuItem> getMenuItems() {
        List<MenuItem> items = new ArrayList<>();
        
        // Beverages - Counter 1
        items.add(new MenuItem("B1", "Cold Coffee", "Refreshing iced coffee with milk", 45.0, "Beverages", "https://images.unsplash.com/photo-1517701604599-bb29b565090c", true, 1));
        items.add(new MenuItem("B2", "Fruit Juice", "Freshly squeezed seasonal fruit juice", 40.0, "Beverages", "https://images.unsplash.com/photo-1563227812-0ea4c22e6cc8", true, 1));
        items.add(new MenuItem("B3", "Masala Tea", "Aromatic spiced tea", 20.0, "Beverages", "https://images.unsplash.com/photo-1594631252845-29fc458695d7", true, 1));

        // Fast Food - Counter 2
        items.add(new MenuItem("F1", "Veg Burger", "Classic veg patty with lettuce and cheese", 80.0, "Fast Food", "https://images.unsplash.com/photo-1550547660-d9450f859349", true, 2));
        items.add(new MenuItem("F2", "French Fries", "Crispy salted golden fries", 60.0, "Fast Food", "https://images.unsplash.com/photo-1573080496219-bb080dd4f877", true, 2));
        items.add(new MenuItem("F3", "Veg Pizza", "7 inch pizza with fresh toppings", 150.0, "Fast Food", "https://images.unsplash.com/photo-1513104890138-7c749659a591", true, 2));

        // North Indian - Counter 3
        items.add(new MenuItem("N1", "Paneer Tikka", "Grilled paneer cubes with spices", 120.0, "North Indian", "https://images.unsplash.com/photo-1567184109411-b28062ee716e", true, 3));
        items.add(new MenuItem("N2", "Chole Bhature", "Spicy chickpeas with fried bread", 90.0, "North Indian", "https://images.unsplash.com/photo-1626132646545-9345c6130193", true, 3));
        items.add(new MenuItem("N3", "Dal Makhani", "Creamy black lentils with butter", 140.0, "North Indian", "https://images.unsplash.com/photo-1546833999-b9f581a1996d", true, 3));

        // South Indian - Counter 4
        items.add(new MenuItem("S1", "Masala Dosa", "Crispy crepe with spiced potato filling", 60.0, "South Indian", "https://images.unsplash.com/photo-1630383249896-424e482df921", true, 4));
        items.add(new MenuItem("S2", "Idli Sambhar", "Steamed rice cakes with lentil soup", 50.0, "South Indian", "https://images.unsplash.com/photo-1589301760014-d929f3979dbc", true, 4));
        items.add(new MenuItem("S3", "Vada", "Deep fried savory donuts", 40.0, "South Indian", "https://images.unsplash.com/photo-1599487488170-d11ec9c172f0", true, 4));

        return items;
    }
}