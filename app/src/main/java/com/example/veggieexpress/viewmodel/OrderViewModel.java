package com.example.veggieexpress.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.veggieexpress.model.Order;
import com.example.veggieexpress.repository.OrderRepository;
import java.util.List;

public class OrderViewModel extends AndroidViewModel {
    private OrderRepository orderRepository;

    public OrderViewModel(@NonNull Application application) {
        super(application);
        orderRepository = OrderRepository.getInstance(application);
    }

    public void insert(Order order) {
        orderRepository.insert(order);
    }

    public void update(Order order) {
        orderRepository.update(order);
    }

    public LiveData<List<Order>> getOrdersByUsername(String username) {
        return orderRepository.getOrdersByUsername(username);
    }

    public LiveData<List<Order>> getAllOrders() {
        return orderRepository.getAllOrders();
    }

    public LiveData<Order> getOrderById(int orderId) {
        return orderRepository.getOrderById(orderId);
    }
}