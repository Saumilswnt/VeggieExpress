package com.example.veggieexpress.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.room.Room;
import com.example.veggieexpress.AppDatabase;
import com.example.veggieexpress.dao.CategoryDao;
import com.example.veggieexpress.model.Category;

import java.util.List;

public class CategoryRepository {
    private CategoryDao categoryDao;
    private static CategoryRepository instance;

    private CategoryRepository(Context context) {
        AppDatabase db = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, "veggieexpress_db").build();
        categoryDao = db.categoryDao();
    }

    public static synchronized CategoryRepository getInstance(Context context) {
        if (instance == null) {
            instance = new CategoryRepository(context);
        }
        return instance;
    }

    public void insert(Category category) {
        new Thread(() -> categoryDao.insert(category)).start();
    }

    public LiveData<List<Category>> getAllCategories() {
        MutableLiveData<List<Category>> data = new MutableLiveData<>();
        new Thread(() -> data.postValue(categoryDao.getAllCategories())).start();
        return data;
    }

    public void delete(Category category) {
    }
}
