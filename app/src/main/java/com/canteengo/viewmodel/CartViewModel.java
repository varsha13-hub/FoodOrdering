package com.canteengo.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.canteengo.db.CartItemEntity;
import com.canteengo.db.OrderEntity;
import com.canteengo.repository.OrderRepository;
import java.util.List;

public class CartViewModel extends AndroidViewModel {
    private final OrderRepository repository;
    private final LiveData<List<CartItemEntity>> cartItems;

    public CartViewModel(@NonNull Application application) {
        super(application);
        repository = new OrderRepository(application);
        cartItems = repository.getCartItems();
    }

    public LiveData<List<CartItemEntity>> getCartItems() {
        return cartItems;
    }

    public void addToCart(CartItemEntity item) {
        repository.addToCart(item);
    }

    public void updateCartItem(CartItemEntity item) {
        repository.updateCartItem(item);
    }

    public void removeFromCart(CartItemEntity item) {
        repository.removeFromCart(item);
    }

    public void clearCart() {
        repository.clearCart();
    }

    public void placeOrder(OrderEntity order) {
        repository.placeOrder(order);
    }
}