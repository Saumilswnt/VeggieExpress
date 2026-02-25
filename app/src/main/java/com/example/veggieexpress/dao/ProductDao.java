package com.example.veggieexpress.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;
import androidx.lifecycle.LiveData;
import com.example.veggieexpress.model.Product;
import java.util.List;

@Dao
public interface ProductDao {
    @Insert
    void insert(Product product);

    @Update
    void update(Product product);

    @Delete
    void delete(Product product);

    @Query("SELECT * FROM products WHERE productId = :productId")
    Product getProductById(int productId);

    @Query("SELECT * FROM products WHERE category = :category")
    List<Product> getProductsByCategory(String category);

    @Query("SELECT * FROM products WHERE name LIKE '%' || :search || '%'")
    List<Product> searchProducts(String search);

    @Query("SELECT * FROM products")
    List<Product> getAllProducts();

    @Query("SELECT DISTINCT category FROM products")
    List<String> getAllCategories();

    @Query("SELECT COUNT(*) FROM products")
    int countProducts();

    // LiveData observables for UI to auto-update on DB changes
    @Query("SELECT * FROM products")
    LiveData<List<Product>> observeAllProducts();

    @Query("SELECT DISTINCT category FROM products")
    LiveData<List<String>> observeAllCategories();
}
