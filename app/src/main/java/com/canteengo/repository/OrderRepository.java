package com.canteengo.repository;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.canteengo.db.AppDatabase;
import com.canteengo.db.CartItemEntity;
import com.canteengo.db.OrderEntity;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

import com.canteengo.util.SessionManager;

public class OrderRepository {
    private final DatabaseReference orderRef;
    private final DatabaseReference cartRef;
    private final MutableLiveData<List<OrderEntity>> allOrders = new MutableLiveData<>();
    private final MutableLiveData<List<CartItemEntity>> cartItems = new MutableLiveData<>();

    public OrderRepository(Application application) {
        SessionManager sessionManager = new SessionManager(application.getApplicationContext());
        String studentId = sessionManager.getStudentId();
        
        AppDatabase db = AppDatabase.getDatabase(application);
        orderRef = db.orderRef(studentId);
        cartRef = db.cartRef(studentId);

        // Listen for all orders
        orderRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<OrderEntity> orders = new ArrayList<>();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    OrderEntity order = ds.getValue(OrderEntity.class);
                    if (order != null) orders.add(order);
                }
                allOrders.setValue(orders);
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        // Listen for cart items
        cartRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<CartItemEntity> items = new ArrayList<>();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    CartItemEntity item = ds.getValue(CartItemEntity.class);
                    if (item != null) items.add(item);
                }
                cartItems.setValue(items);
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    public LiveData<List<OrderEntity>> getAllOrders() {
        return allOrders;
    }

    public LiveData<List<CartItemEntity>> getCartItems() {
        return cartItems;
    }

    public void addToCart(CartItemEntity item) {
        // Using menuItemId as key to manage quantities easily
        cartRef.child(item.menuItemId).setValue(item);
    }

    public void updateCartItem(CartItemEntity item) {
        cartRef.child(item.menuItemId).setValue(item);
    }

    public void removeFromCart(CartItemEntity item) {
        cartRef.child(item.menuItemId).removeValue();
    }

    public void clearCart() {
        cartRef.removeValue();
    }

    public void placeOrder(OrderEntity order) {
        orderRef.child(order.orderId).setValue(order)
                .addOnSuccessListener(aVoid -> clearCart());
    }

    public LiveData<OrderEntity> getOrderById(String orderId) {
        MutableLiveData<OrderEntity> orderData = new MutableLiveData<>();
        orderRef.child(orderId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                orderData.setValue(snapshot.getValue(OrderEntity.class));
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
        return orderData;
    }
}
