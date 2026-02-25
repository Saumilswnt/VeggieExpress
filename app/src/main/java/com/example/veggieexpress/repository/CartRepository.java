package com.example.veggieexpress.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.room.Room;
import com.example.veggieexpress.AppDatabase;
import com.example.veggieexpress.dao.CartDao;
import com.example.veggieexpress.model.CartEntity;
import java.util.List;

public class CartRepository {
    private CartDao cartDao;
    private static CartRepository instance;

    private CartRepository(Context context) {
        AppDatabase db = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, "veggieexpress_db").build();
        cartDao = db.cartDao();
    }

    public static synchronized CartRepository getInstance(Context context) {
        if (instance == null) {
            instance = new CartRepository(context);
        }
        return instance;
    }

    public void insert(CartEntity cartItem) {
        new Thread(() -> cartDao.insert(cartItem)).start();
    }

    public void update(CartEntity cartItem) {
        new Thread(() -> cartDao.update(cartItem)).start();
    }

    public void deleteCartItem(int id) {
        new Thread(() -> cartDao.deleteCartItem(id)).start();
    }

    public void clearCartByUsername(String username) {
        new Thread(() -> cartDao.clearCartByUsername(username)).start();
    }

    public LiveData<List<CartEntity>> getCartByUsername(String username) {
        MutableLiveData<List<CartEntity>> data = new MutableLiveData<>();
        new Thread(() -> data.postValue(cartDao.getCartByUsername(username))).start();
        return data;
    }
}