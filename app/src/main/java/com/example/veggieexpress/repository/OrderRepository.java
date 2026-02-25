package com.example.veggieexpress.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.room.Room;
import com.example.veggieexpress.AppDatabase;
import com.example.veggieexpress.dao.OrderDao;
import com.example.veggieexpress.model.Order;
import java.util.List;

public class OrderRepository {
    private OrderDao orderDao;
    private static OrderRepository instance;

    private OrderRepository(Context context) {
        AppDatabase db = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, "veggieexpress_db").build();
        orderDao = db.orderDao();
    }

    public static synchronized OrderRepository getInstance(Context context) {
        if (instance == null) {
            instance = new OrderRepository(context);
        }
        return instance;
    }

    public void insert(Order order) {
        new Thread(() -> orderDao.insert(order)).start();
    }

    public void update(Order order) {
        new Thread(() -> orderDao.update(order)).start();
    }

    public LiveData<List<Order>> getOrdersByUsername(String username) {
        MutableLiveData<List<Order>> data = new MutableLiveData<>();
        new Thread(() -> data.postValue(orderDao.getOrdersByUsername(username))).start();
        return data;
    }

    public LiveData<List<Order>> getAllOrders() {
        MutableLiveData<List<Order>> data = new MutableLiveData<>();
        new Thread(() -> data.postValue(orderDao.getAllOrders())).start();
        return data;
    }

    public LiveData<Order> getOrderById(int orderId) {
        MutableLiveData<Order> data = new MutableLiveData<>();
        new Thread(() -> data.postValue(orderDao.getOrderById(orderId))).start();
        return data;
    }
}