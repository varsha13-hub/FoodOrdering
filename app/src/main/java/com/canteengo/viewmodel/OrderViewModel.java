package com.canteengo.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.canteengo.db.OrderEntity;
import com.canteengo.repository.OrderRepository;
import java.util.List;

public class OrderViewModel extends AndroidViewModel {
    private final OrderRepository repository;
    private final LiveData<List<OrderEntity>> allOrders;

    public OrderViewModel(@NonNull Application application) {
        super(application);
        repository = new OrderRepository(application);
        allOrders = repository.getAllOrders();
    }

    public LiveData<List<OrderEntity>> getAllOrders() {
        return allOrders;
    }

    public LiveData<OrderEntity> getOrderById(String orderId) {
        return repository.getOrderById(orderId);
    }
}