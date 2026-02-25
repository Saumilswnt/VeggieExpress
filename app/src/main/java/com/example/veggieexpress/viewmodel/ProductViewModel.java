package com.example.veggieexpress.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.veggieexpress.model.Product;
import com.example.veggieexpress.repository.ProductRepository;
import java.util.List;

public class ProductViewModel extends AndroidViewModel {
    private ProductRepository productRepository;

    public ProductViewModel(@NonNull Application application) {
        super(application);
        productRepository = ProductRepository.getInstance(application);
    }

    public void insert(Product product) {
        productRepository.insert(product);
    }

    public void update(Product product) {
        productRepository.update(product);
    }

    public void delete(Product product) {
        productRepository.delete(product);
    }

    public LiveData<Product> getProductById(int productId) {
        return productRepository.getProductById(productId);
    }

    public LiveData<List<Product>> getProductsByCategory(String category) {
        return productRepository.getProductsByCategory(category);
    }

    public LiveData<List<Product>> searchProducts(String searchQuery) {
        return productRepository.searchProducts(searchQuery);
    }

    public LiveData<List<Product>> getAllProducts() {
        return productRepository.getAllProducts();
    }

    public LiveData<List<String>> getAllCategories() {
        return productRepository.getAllCategories();
    }
}