package com.canteengo.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.canteengo.db.AppDatabase;
import com.canteengo.db.CartDao;
import com.canteengo.db.CartItemEntity;
import com.canteengo.db.OrderDao;
import com.canteengo.db.OrderEntity;
import java.util.List;

public class OrderRepository {
    private final OrderDao orderDao;
    private final CartDao cartDao;
    private final LiveData<List<OrderEntity>> allOrders;
    private final LiveData<List<CartItemEntity>> cartItems;

    public OrderRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        orderDao = db.orderDao();
        cartDao = db.cartDao();
        allOrders = orderDao.getAllOrders();
        cartItems = cartDao.getCartItems();
    }

    public LiveData<List<OrderEntity>> getAllOrders() {
        return allOrders;
    }

    public LiveData<List<CartItemEntity>> getCartItems() {
        return cartItems;
    }

    public void addToCart(CartItemEntity item) {
        AppDatabase.databaseWriteExecutor.execute(() -> cartDao.insert(item));
    }

    public void updateCartItem(CartItemEntity item) {
        AppDatabase.databaseWriteExecutor.execute(() -> cartDao.update(item));
    }

    public void removeFromCart(CartItemEntity item) {
        AppDatabase.databaseWriteExecutor.execute(() -> cartDao.delete(item));
    }

    public void clearCart() {
        AppDatabase.databaseWriteExecutor.execute(cartDao::clearCart);
    }

    public void placeOrder(OrderEntity order) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            orderDao.insert(order);
            cartDao.clearCart();
        });
    }

    public LiveData<OrderEntity> getOrderById(String orderId) {
        return orderDao.getOrderById(orderId);
    }
}