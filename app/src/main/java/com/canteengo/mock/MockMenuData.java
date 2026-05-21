package com.canteengo.mock;

import com.canteengo.model.MenuItem;
import java.util.ArrayList;
import java.util.List;

public class MockMenuData {
    public static List<MenuItem> getMenuItems() {
        List<MenuItem> items = new ArrayList<>();
        
        // Beverages - Counter 1
        items.add(new MenuItem("B1", "Cold Coffee", "Refreshing iced coffee with milk", 45.0, "Beverages", "https://images.unsplash.com/photo-1541658016709-82535e94bc69?w=500&q=80", true, 1));
        items.add(new MenuItem("B2", "Fruit Juice", "Freshly squeezed seasonal orange juice", 40.0, "Beverages", "https://images.unsplash.com/photo-1613478223719-2ab802602423?w=500&q=80", true, 1));
        items.add(new MenuItem("B3", "Masala Tea", "Aromatic Indian spiced chai in a traditional clay cup", 20.0, "Beverages", "https://images.unsplash.com/photo-1594631252845-29fc4586b517?w=500&q=80", true, 1));
        items.add(new MenuItem("B4", "Fresh Lime Soda", "Zesty lime with sparkling soda and mint", 30.0, "Beverages", "https://images.unsplash.com/photo-1513558161293-cdaf765ed2fd?w=500&q=80", true, 1));

        // Fast Food - Counter 2
        items.add(new MenuItem("F1", "Veg Burger", "Classic veg patty with lettuce, tomatoes, and cheese", 80.0, "Fast Food", "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=500&q=80", true, 2));
        items.add(new MenuItem("F2", "French Fries", "Crispy salted golden french fries", 60.0, "Fast Food", "https://images.unsplash.com/photo-1573080496219-bb080dd4f877?w=500&q=80", true, 2));
        items.add(new MenuItem("F3", "Veg Pizza", "7 inch hand-tossed pizza with fresh mozzarella and toppings", 150.0, "Fast Food", "https://images.unsplash.com/photo-1513104890138-7c749659a591?w=500&q=80", true, 2));
        items.add(new MenuItem("F4", "Vada Pav", "Mumbai's favorite spicy potato patty inside buttered buns", 25.0, "Fast Food", "https://images.unsplash.com/photo-1606491956689-2ea866880c84?w=500&q=80", true, 2));

        // North Indian - Counter 3
        items.add(new MenuItem("N1", "Paneer Tikka", "Glistening charcoal-grilled paneer cubes marinated in spices", 120.0, "North Indian", "https://images.unsplash.com/photo-1567188040759-fb8a883dc6d8?w=500&q=80", true, 3));
        items.add(new MenuItem("N2", "Chole Bhature", "Spicy dark chickpeas served with large puffy fried bread", 90.0, "North Indian", "https://images.unsplash.com/photo-1626132647523-66f5bf380027?w=500&q=80", true, 3));
        items.add(new MenuItem("N3", "Dal Makhani", "Slow-cooked creamy black lentils topped with a swirl of fresh cream", 140.0, "North Indian", "https://images.unsplash.com/photo-1626777552726-4a6b54c97e46?w=500&q=80", true, 3));
        items.add(new MenuItem("N4", "Pav Bhaji", "Spicy buttered vegetable mash served with soft toasted pav", 70.0, "North Indian", "https://images.unsplash.com/photo-1601050690597-df056fb4ce78?w=500&q=80", true, 3));

        // South Indian - Counter 4
        items.add(new MenuItem("S1", "Masala Dosa", "Crispy golden crepe with a flavorful spiced potato filling", 60.0, "South Indian", "https://images.unsplash.com/photo-1668236543090-82eba5ee5976?w=500&q=80", true, 4));
        items.add(new MenuItem("S2", "Idli Sambhar", "Steamed soft rice cakes served with aromatic lentil soup and chutney", 50.0, "South Indian", "https://images.unsplash.com/photo-1668224124338-23c4e4f40f5a?w=500&q=80", true, 4));
        items.add(new MenuItem("S3", "Vada", "Deep fried savory donuts with a crispy exterior and soft center", 40.0, "South Indian", "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?w=500&q=80", true, 4));

        // Chinese - Counter 5
        items.add(new MenuItem("C1", "Veg Noodles", "Stir-fried Hakka noodles with fresh seasonal veggies", 75.0, "Chinese", "https://images.unsplash.com/photo-1585032226651-759b368d7246?w=500&q=80", true, 5));
        items.add(new MenuItem("C2", "Gobi Manchurian", "Crispy cauliflower florets in a sweet, spicy, and tangy sauce", 85.0, "Chinese", "https://images.unsplash.com/photo-1512058564366-18510be2db19?w=500&q=80", true, 5));
        items.add(new MenuItem("C3", "Veg Fried Rice", "Fragrant wok-tossed rice with finely chopped vegetables", 80.0, "Chinese", "https://images.unsplash.com/photo-1603133872878-684f208fb84b?w=500&q=80", true, 5));

        // Snacks / Maggi - Counter 2
        items.add(new MenuItem("M1", "Maggi Classic", "The original comfort food, hot instant noodles in vegetable broth", 30.0, "Snacks", "https://images.unsplash.com/photo-1612927601601-6638404737ce?w=500&q=80", true, 2));
        items.add(new MenuItem("M2", "Maggi Masala", "Comforting spicy masala maggi topped with fresh veggies", 40.0, "Snacks", "https://images.unsplash.com/photo-1569718212165-3a8278d5f624?w=500&q=80", true, 2));
        items.add(new MenuItem("M3", "Maggi Cheese", "Creamy, cheesy, and highly satisfying hot maggi", 50.0, "Snacks", "https://images.unsplash.com/photo-1551183053-bf91a1d81141?w=500&q=80", true, 2));

        // Desserts - Counter 1
        items.add(new MenuItem("D1", "Gulab Jamun", "Warm sweet milk dumplings soaked in cardamom sugar syrup (2 pcs)", 40.0, "Desserts", "https://images.unsplash.com/photo-1589119908995-c6837fa14848?w=500&q=80", true, 1));
        items.add(new MenuItem("D2", "Vanilla Ice Cream", "Classic rich and creamy double scoop of vanilla ice cream", 35.0, "Desserts", "https://images.unsplash.com/photo-1570145820259-b5b80c5c8bd6?w=500&q=80", true, 1));

        return items;
    }
}
