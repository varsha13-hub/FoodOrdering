package com.canteengo.mock;

import com.canteengo.model.MenuItem;
import java.util.ArrayList;
import java.util.List;

public class MockMenuData {
    public static List<MenuItem> getMenuItems() {
        List<MenuItem> items = new ArrayList<>();
        
        // Beverages - Counter 1
        items.add(new MenuItem("B1", "Cold Coffee", "Refreshing iced coffee with milk", 45.0, "Beverages", "https://images.pexels.com/photos/312418/pexels-photo-312418.jpeg?auto=compress&cs=tinysrgb&w=400", true, 1));
        items.add(new MenuItem("B2", "Fruit Juice", "Freshly squeezed seasonal fruit juice", 40.0, "Beverages", "https://images.pexels.com/photos/1337825/pexels-photo-1337825.jpeg?auto=compress&cs=tinysrgb&w=400", true, 1));
        items.add(new MenuItem("B3", "Masala Tea", "Aromatic spiced tea", 20.0, "Beverages", "https://images.pexels.com/photos/1417945/pexels-photo-1417945.jpeg?auto=compress&cs=tinysrgb&w=400", true, 1));
        items.add(new MenuItem("B4", "Fresh Lime Soda", "Zesty lime with sparkling soda", 30.0, "Beverages", "https://images.pexels.com/photos/2109099/pexels-photo-2109099.jpeg?auto=compress&cs=tinysrgb&w=400", true, 1));

        // Fast Food - Counter 2
        items.add(new MenuItem("F1", "Veg Burger", "Classic veg patty with lettuce and cheese", 80.0, "Fast Food", "https://images.pexels.com/photos/1639557/pexels-photo-1639557.jpeg?auto=compress&cs=tinysrgb&w=400", true, 2));
        items.add(new MenuItem("F2", "French Fries", "Crispy salted golden fries", 60.0, "Fast Food", "https://images.pexels.com/photos/1893556/pexels-photo-1893556.jpeg?auto=compress&cs=tinysrgb&w=400", true, 2));
        items.add(new MenuItem("F3", "Veg Pizza", "7 inch pizza with fresh toppings", 150.0, "Fast Food", "https://images.pexels.com/photos/825661/pexels-photo-825661.jpeg?auto=compress&cs=tinysrgb&w=400", true, 2));
        items.add(new MenuItem("F4", "Vada Pav", "Mumbai's favorite spicy potato burger", 25.0, "Fast Food", "https://images.unsplash.com/photo-1626132646545-9345c6130193?w=400", true, 2));

        // North Indian - Counter 3
        items.add(new MenuItem("N1", "Paneer Tikka", "Grilled paneer cubes with spices", 120.0, "North Indian", "https://images.unsplash.com/photo-1599487488170-d11ec9c172f0?w=400", true, 3));
        items.add(new MenuItem("N2", "Chole Bhature", "Spicy chickpeas with fried bread", 90.0, "North Indian", "https://images.unsplash.com/photo-1596797038530-2c395c01f1e1?w=400", true, 3));
        items.add(new MenuItem("N3", "Dal Makhani", "Creamy black lentils with butter", 140.0, "North Indian", "https://images.unsplash.com/photo-1546833999-b9f581a1996d?w=400", true, 3));
        items.add(new MenuItem("N4", "Pav Bhaji", "Spicy vegetable mash with buttered buns", 70.0, "North Indian", "https://images.unsplash.com/photo-1626132646545-9345c6130193?w=400", true, 3));

        // South Indian - Counter 4
        items.add(new MenuItem("S1", "Masala Dosa", "Crispy crepe with spiced potato filling", 60.0, "South Indian", "https://images.unsplash.com/photo-1630383249896-424e482df921?w=400", true, 4));
        items.add(new MenuItem("S2", "Idli Sambhar", "Steamed rice cakes with lentil soup", 50.0, "South Indian", "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?w=400", true, 4));
        items.add(new MenuItem("S3", "Vada", "Deep fried savory donuts", 40.0, "South Indian", "https://images.unsplash.com/photo-1599487488170-d11ec9c172f0?w=400", true, 4));

        // Chinese - Counter 5
        items.add(new MenuItem("C1", "Veg Noodles", "Stir-fried noodles with fresh veggies", 75.0, "Chinese", "https://images.pexels.com/photos/2347311/pexels-photo-2347311.jpeg?auto=compress&cs=tinysrgb&w=400", true, 5));
        items.add(new MenuItem("C2", "Gobi Manchurian", "Crispy cauliflower in spicy sauce", 85.0, "Chinese", "https://images.pexels.com/photos/2673353/pexels-photo-2673353.jpeg?auto=compress&cs=tinysrgb&w=400", true, 5));
        items.add(new MenuItem("C3", "Veg Fried Rice", "Wok-tossed rice with vegetables", 80.0, "Chinese", "https://images.pexels.com/photos/3926124/pexels-photo-3926124.jpeg?auto=compress&cs=tinysrgb&w=400", true, 5));

        // Snacks / Maggi - Counter 2
        items.add(new MenuItem("M1", "Maggi Classic", "The original comfort food", 30.0, "Snacks", "https://images.pexels.com/photos/2664216/pexels-photo-2664216.jpeg?auto=compress&cs=tinysrgb&w=400", true, 2));
        items.add(new MenuItem("M2", "Maggi Masala", "Spicy masala maggi with veggies", 40.0, "Snacks", "https://images.pexels.com/photos/2092906/pexels-photo-2092906.jpeg?auto=compress&cs=tinysrgb&w=400", true, 2));
        items.add(new MenuItem("M3", "Maggi Cheese", "Creamy cheesy maggi", 50.0, "Snacks", "https://images.pexels.com/photos/1435896/pexels-photo-1435896.jpeg?auto=compress&cs=tinysrgb&w=400", true, 2));

        // Desserts - Counter 1
        items.add(new MenuItem("D1", "Gulab Jamun", "Warm sweet milk dumplings (2 pcs)", 40.0, "Desserts", "https://images.unsplash.com/photo-1589119908995-c6837fa14848?w=400", true, 1));
        items.add(new MenuItem("D2", "Vanilla Ice Cream", "Classic creamy vanilla scoop", 35.0, "Desserts", "https://images.pexels.com/photos/1352245/pexels-photo-1352245.jpeg?auto=compress&cs=tinysrgb&w=400", true, 1));

        return items;
    }
}
