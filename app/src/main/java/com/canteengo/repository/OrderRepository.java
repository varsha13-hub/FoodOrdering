package com.canteengo.repository;

import android.app.Application;
import android.os.Build;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.canteengo.db.AppDatabase;
import com.canteengo.db.CartItemEntity;
import com.canteengo.db.OrderEntity;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

import com.canteengo.util.SessionManager;

public class OrderRepository {
    private final DatabaseReference orderRef;
    private final DatabaseReference cartRef;
    private final MutableLiveData<List<OrderEntity>> allOrders = new MutableLiveData<>();
    private final MutableLiveData<List<CartItemEntity>> cartItems = new MutableLiveData<>();
    private final String studentId;
    private final android.app.Application application;

    private static final List<OrderEntity> localOrders = new ArrayList<>();
    private static final List<CartItemEntity> localCart = new ArrayList<>();

    static {
        // Initialize with 2-3 mock orders for a fantastic demo!
        List<CartItemEntity> items1 = new ArrayList<>();
        items1.add(new CartItemEntity("B1", "Cold Coffee", 45.0, 2, "https://images.unsplash.com/photo-1517701604599-bb29b565090c?w=400&q=80"));
        items1.add(new CartItemEntity("F1", "Veg Burger", 80.0, 1, "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=400&q=80"));
        OrderEntity order1 = new OrderEntity("order_mock_1", "101", 170.0, "Pending", System.currentTimeMillis() - 3600000, "student515", items1);
        localOrders.add(order1);

        List<CartItemEntity> items2 = new ArrayList<>();
        items2.add(new CartItemEntity("S1", "Masala Dosa", 60.0, 1, "https://images.unsplash.com/photo-1668236543090-82eba5ee5976?w=400&q=80"));
        OrderEntity order2 = new OrderEntity("order_mock_2", "102", 60.0, "Preparing", System.currentTimeMillis() - 1800000, "student515", items2);
        localOrders.add(order2);
    }

    public static List<OrderEntity> getLocalOrders() {
        return localOrders;
    }

    public OrderRepository(android.app.Application application) {
        this.application = application;
        SessionManager sessionManager = new SessionManager(application.getApplicationContext());
        studentId = sessionManager.getStudentId();
        
        AppDatabase db = AppDatabase.getDatabase(application);
        orderRef = db.orderRef();
        cartRef = db.cartRef(studentId);

        // Listen for all orders of this user
        Query query = orderRef.orderByChild("studentId").equalTo(studentId);
        query.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    List<OrderEntity> myOrders = new ArrayList<>();
                    for (OrderEntity order : localOrders) {
                        if (order.studentId.equals(studentId)) {
                            myOrders.add(order);
                        }
                    }
                    allOrders.setValue(myOrders);
                    return;
                }
                List<OrderEntity> orders = new ArrayList<>();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    OrderEntity order = ds.getValue(OrderEntity.class);
                    if (order != null) orders.add(order);
                }
                // Sync local
                for (OrderEntity onlineOrder : orders) {
                    boolean found = false;
                    for (int i = 0; i < localOrders.size(); i++) {
                        if (localOrders.get(i).orderId.equals(onlineOrder.orderId)) {
                            localOrders.set(i, onlineOrder);
                            found = true;
                            break;
                        }
                    }
                    if (!found) {
                        localOrders.add(onlineOrder);
                    }
                }

                // Check for order status changes using SharedPreferences
                android.content.SharedPreferences prefs = application.getSharedPreferences("order_status_prefs", android.content.Context.MODE_PRIVATE);
                android.content.SharedPreferences.Editor editor = prefs.edit();
                for (OrderEntity onlineOrder : orders) {
                    String savedStatusKey = "status_" + onlineOrder.orderId;
                    String lastSavedStatus = prefs.getString(savedStatusKey, null);
                    if (lastSavedStatus != null && !lastSavedStatus.equalsIgnoreCase(onlineOrder.status)) {
                        String cleanId = onlineOrder.orderId.length() > 5 
                            ? onlineOrder.orderId.substring(onlineOrder.orderId.length() - 5).toUpperCase() 
                            : onlineOrder.orderId;
                        com.canteengo.util.NotificationHelper.showOrderNotification(
                            application.getApplicationContext(),
                            "Order Status Updated 🍔",
                            "Your order #" + cleanId + " is now: " + onlineOrder.status.toUpperCase(),
                            onlineOrder.orderId
                        );
                    }
                    editor.putString(savedStatusKey, onlineOrder.status);
                }
                editor.apply();

                allOrders.setValue(orders);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                List<OrderEntity> myOrders = new ArrayList<>();
                for (OrderEntity order : localOrders) {
                    if (order.studentId.equals(studentId)) {
                        myOrders.add(order);
                    }
                }
                allOrders.setValue(myOrders);
            }
        });

        // Listen for cart items
        cartRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    cartItems.setValue(localCart);
                    return;
                }
                List<CartItemEntity> items = new ArrayList<>();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    CartItemEntity item = ds.getValue(CartItemEntity.class);
                    if (item != null) items.add(item);
                }
                localCart.clear();
                localCart.addAll(items);
                cartItems.setValue(items);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                cartItems.setValue(localCart);
            }
        });
    }

    public LiveData<List<OrderEntity>> getAllOrders() {
        return allOrders;
    }

    public LiveData<List<CartItemEntity>> getCartItems() {
        return cartItems;
    }

    public void addToCart(CartItemEntity item) {
        cartRef.child(item.menuItemId).setValue(item);
        
        boolean found = false;
        for (int i = 0; i < localCart.size(); i++) {
            if (localCart.get(i).menuItemId.equals(item.menuItemId)) {
                localCart.set(i, item);
                found = true;
                break;
            }
        }
        if (!found) {
            localCart.add(item);
        }
        cartItems.setValue(localCart);
    }

    public void updateCartItem(CartItemEntity item) {
        cartRef.child(item.menuItemId).setValue(item);
        
        for (int i = 0; i < localCart.size(); i++) {
            if (localCart.get(i).menuItemId.equals(item.menuItemId)) {
                localCart.set(i, item);
                break;
            }
        }
        cartItems.setValue(localCart);
    }

    public void removeFromCart(CartItemEntity item) {
        cartRef.child(item.menuItemId).removeValue();
        
        for (int i = 0; i < localCart.size(); i++) {
            if (localCart.get(i).menuItemId.equals(item.menuItemId)) {
                localCart.remove(i);
                break;
            }
        }
        cartItems.setValue(localCart);
    }

    public void clearCart() {
        cartRef.removeValue();
        localCart.clear();
        cartItems.setValue(localCart);
    }

    public void placeOrder(OrderEntity order) {
        order.studentId = studentId;
        orderRef.child(order.orderId).setValue(order)
                .addOnSuccessListener(aVoid -> clearCart());
                
        // Initialize status in SharedPreferences immediately to avoid first-load notification spam
        android.content.SharedPreferences prefs = application.getSharedPreferences("order_status_prefs", android.content.Context.MODE_PRIVATE);
        prefs.edit().putString("status_" + order.orderId, "Pending").apply();

        localOrders.add(order);
        clearCart();
        
        List<OrderEntity> myOrders = new ArrayList<>();
        for (OrderEntity o : localOrders) {
            if (o.studentId.equals(studentId)) {
                myOrders.add(o);
            }
        }
        allOrders.setValue(myOrders);
    }

    private static final List<LocalDetailObserver> localObservers = new ArrayList<>();

    private static class LocalDetailObserver {
        String orderId;
        MutableLiveData<OrderEntity> liveData;

        LocalDetailObserver(String orderId, MutableLiveData<OrderEntity> liveData) {
            this.orderId = orderId;
            this.liveData = liveData;
        }
    }

    private static synchronized void registerLocalDetailObserver(String orderId, MutableLiveData<OrderEntity> liveData) {
        // Remove existing to avoid duplicate observer leaks
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            localObservers.removeIf(obs -> obs.orderId.equals(orderId));
        } else {
            for (int i = localObservers.size() - 1; i >= 0; i--) {
                if (localObservers.get(i).orderId.equals(orderId)) {
                    localObservers.remove(i);
                }
            }
        }
        localObservers.add(new LocalDetailObserver(orderId, liveData));
    }

    public static synchronized void notifyLocalOrderUpdated(OrderEntity updatedOrder) {
        // First update local cache list
        for (int i = 0; i < localOrders.size(); i++) {
            if (localOrders.get(i).orderId.equals(updatedOrder.orderId)) {
                localOrders.set(i, updatedOrder);
                break;
            }
        }
        // Dispatch to any active order status LiveData details
        for (LocalDetailObserver obs : localObservers) {
            if (obs.orderId.equals(updatedOrder.orderId)) {
                obs.liveData.postValue(updatedOrder);
            }
        }
    }

    public LiveData<OrderEntity> getOrderById(String orderId) {
        MutableLiveData<OrderEntity> orderData = new MutableLiveData<>();
        
        // Listen for real-time updates
        orderRef.child(orderId).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    OrderEntity onlineOrder = snapshot.getValue(OrderEntity.class);
                    if (onlineOrder != null) {
                        orderData.setValue(onlineOrder);
                        // Sync online updates back to static cache
                        for (int i = 0; i < localOrders.size(); i++) {
                            if (localOrders.get(i).orderId.equals(onlineOrder.orderId)) {
                                localOrders.set(i, onlineOrder);
                                break;
                            }
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });

        // Search initial/fallback value in static cache
        for (OrderEntity order : localOrders) {
            if (order.orderId.equals(orderId)) {
                orderData.setValue(order);
                break;
            }
        }

        // Register for immediate in-memory updates
        registerLocalDetailObserver(orderId, orderData);

        return orderData;
    }
}
