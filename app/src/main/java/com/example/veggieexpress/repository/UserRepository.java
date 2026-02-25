package com.example.veggieexpress.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.room.Room;
import com.example.veggieexpress.AppDatabase;
import com.example.veggieexpress.dao.UserDao;
import com.example.veggieexpress.model.User;
import java.util.List;

public class UserRepository {
    private UserDao userDao;
    private static UserRepository instance;

    private UserRepository(Context context) {
        AppDatabase db = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, "veggieexpress_db").build();
        userDao = db.userDao();
    }

    public static synchronized UserRepository getInstance(Context context) {
        if (instance == null) {
            instance = new UserRepository(context);
        }
        return instance;
    }

    public void insert(User user) {
        new Thread(() -> userDao.insert(user)).start();
    }

    public void update(User user) {
        new Thread(() -> userDao.update(user)).start();
    }

    public LiveData<User> getUserByUsername(String username) {
        MutableLiveData<User> data = new MutableLiveData<>();
        new Thread(() -> data.postValue(userDao.getUserByUsername(username))).start();
        return data;
    }

    public LiveData<List<User>> getAllUsers() {
        MutableLiveData<List<User>> data = new MutableLiveData<>();
        new Thread(() -> data.postValue(userDao.getAllUsers())).start();
        return data;
    }
}
