package com.canteengo.mock;

import com.canteengo.model.MenuItem;
import java.util.ArrayList;
import java.util.List;

public class MockMenuData {
    public static List<MenuItem> getMenuItems() {
        List<MenuItem> items = new ArrayList<>();
        
        // Beverages
        items.add(new MenuItem("B1", "Cold Coffee", "Refreshing iced coffee with milk", 45.0, "Beverages", com.canteengo.R.drawable.img_cold_coffee, true, 1));
        items.add(new MenuItem("B2", "Fruit Juice", "Freshly squeezed seasonal fruit juice", 40.0, "Beverages", com.canteengo.R.drawable.img_fruit_juice, true, 1));
        items.add(new MenuItem("B3", "Masala Tea", "Aromatic spiced tea", 20.0, "Beverages", com.canteengo.R.drawable.img_masala_tea, true, 1));

        // Fast Food
        items.add(new MenuItem("F1", "Veg Burger", "Classic veg patty with lettuce and cheese", 80.0, "Fast Food", com.canteengo.R.drawable.img_veg_burger, true, 2));
        items.add(new MenuItem("F2", "French Fries", "Crispy salted golden fries", 60.0, "Fast Food", com.canteengo.R.drawable.img_french_fries, true, 2));
        items.add(new MenuItem("F3", "Veg Pizza", "7 inch pizza with fresh toppings", 150.0, "Fast Food", com.canteengo.R.drawable.img_veg_pizza, true, 2));

        // North Indian
        items.add(new MenuItem("N1", "Paneer Tikka", "Grilled paneer cubes with spices", 120.0, "North Indian", com.canteengo.R.drawable.img_paneer_tikka, true, 3));
        items.add(new MenuItem("N2", "Chole Bhature", "Spicy chickpeas with fried bread", 90.0, "North Indian", com.canteengo.R.drawable.img_chole_bhature, true, 3));
        items.add(new MenuItem("N3", "Dal Makhani", "Creamy black lentils with butter", 140.0, "North Indian", com.canteengo.R.drawable.img_dal_makhani, true, 3));
        
        // South Indian
        items.add(new MenuItem("S1", "Masala Dosa", "Crispy crepe with spiced potato filling", 60.0, "South Indian", com.canteengo.R.drawable.img_masala_dosa, true, 4));
        items.add(new MenuItem("S2", "Idli Sambhar", "Steamed rice cakes with lentil soup", 50.0, "South Indian", com.canteengo.R.drawable.img_idli_sambhar, true, 4));
        items.add(new MenuItem("S3", "Vada", "Deep fried savory donuts", 40.0, "South Indian", com.canteengo.R.drawable.img_vada, true, 4));

        // Snacks
        items.add(new MenuItem("SN1", "Samosa", "Crispy potato-filled pastry", 15.0, "Snacks", com.canteengo.R.drawable.img_samosa, true, 5));
        items.add(new MenuItem("SN2", "Bhel Puri", "Savory puffed rice snack", 35.0, "Snacks", com.canteengo.R.drawable.img_bhel_puri, true, 5));
        items.add(new MenuItem("SN3", "Pani Puri", "Crispy hollow spheres with spicy water", 40.0, "Snacks", com.canteengo.R.drawable.img_pani_puri, true, 5));

        return items;
    }
}