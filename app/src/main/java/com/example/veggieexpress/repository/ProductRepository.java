package com.example.veggieexpress.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.room.Room;
import com.example.veggieexpress.AppDatabase;
import com.example.veggieexpress.dao.ProductDao;
import com.example.veggieexpress.model.Product;
import java.util.List;

public class ProductRepository {
    private ProductDao productDao;
    private static ProductRepository instance;

    private ProductRepository(Context context) {
        AppDatabase db = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, "veggieexpress_db").build();
        productDao = db.productDao();
    }

    public static synchronized ProductRepository getInstance(Context context) {
        if (instance == null) {
            instance = new ProductRepository(context);
        }
        return instance;
    }

    public void insert(Product product) {
        new Thread(() -> productDao.insert(product)).start();
    }

    public void update(Product product) {
        new Thread(() -> productDao.update(product)).start();
    }

    public void delete(Product product) {
        new Thread(() -> productDao.delete(product)).start();
    }

    public LiveData<Product> getProductById(int productId) {
        MutableLiveData<Product> data = new MutableLiveData<>();
        new Thread(() -> data.postValue(productDao.getProductById(productId))).start();
        return data;
    }

    public LiveData<List<Product>> getProductsByCategory(String category) {
        MutableLiveData<List<Product>> data = new MutableLiveData<>();
        new Thread(() -> data.postValue(productDao.getProductsByCategory(category))).start();
        return data;
    }

    public LiveData<List<Product>> searchProducts(String searchQuery) {
        MutableLiveData<List<Product>> data = new MutableLiveData<>();
        new Thread(() -> data.postValue(productDao.searchProducts(searchQuery))).start();
        return data;
    }

    public LiveData<List<Product>> getAllProducts() {
        return productDao.observeAllProducts();
    }

    public LiveData<List<String>> getAllCategories() {
        return productDao.observeAllCategories();
    }
}